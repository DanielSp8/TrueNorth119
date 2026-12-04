package com.truenorth119.api.scripture.controller;

import com.truenorth119.api.scripture.dto.ScriptureResponse;
import com.truenorth119.api.scripture.service.ScriptureService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ScriptureControllerTest {

    private MockMvc mockMvc;
    private ScriptureService scriptureService;

    @BeforeEach
    void setUp() {

        scriptureService = mock(ScriptureService.class);

        ScriptureController controller =
                new ScriptureController(scriptureService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    @Test
    void shouldReturnScripture() throws Exception {

        ScriptureResponse response =
                new ScriptureResponse(
                        "BSB",
                        "JHN",
                        "John",
                        3,
                        16,
                        "John 3:16",
                        "Sample Scripture text"
                );

        when(scriptureService.getVerse(
                "BSB", "JHN", 3, 16))
                .thenReturn(response);

        mockMvc.perform(get("/api/scriptures")
                        .param("translation", "BSB")
                        .param("book", "JHN")
                        .param("chapter", "3")
                        .param("verse", "16"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.translation").value("BSB"))
                .andExpect(jsonPath("$.reference").value("John 3:16"))
                .andExpect(jsonPath("$.chapter").value(3))
                .andExpect(jsonPath("$.verse").value(16))
                .andExpect(jsonPath("$.text")
                        .value("Sample Scripture text"));
    }

    @Test
    void shouldRejectMissingBook() throws Exception {

        mockMvc.perform(get("/api/scriptures")
                        .param("chapter", "3")
                        .param("verse", "16"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(scriptureService);
    }

    @Test
    void shouldRejectNonNumericChapter() throws Exception {

        mockMvc.perform(get("/api/scriptures")
                        .param("book", "JHN")
                        .param("chapter", "abc")
                        .param("verse", "16"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(scriptureService);
    }

    @Test
    void shouldReturnNotFoundForMissingVerse() throws Exception {

        when(scriptureService.getVerse(
                "BSB", "JHN", 3, 999))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Requested verse not found"
                ));

        mockMvc.perform(get("/api/scriptures")
                        .param("translation", "BSB")
                        .param("book", "JHN")
                        .param("chapter", "3")
                        .param("verse", "999"))
                .andExpect(status().isNotFound());
    }
}