package com.truenorth119.api.scripture.service;

import com.truenorth119.api.scripture.dto.ScriptureResponse;
import com.truenorth119.api.scripture.provider.ScriptureProvider;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ScriptureServiceTest {

    private ScriptureProvider provider;
    private ScriptureService service;

    @BeforeEach
    void setUp() {

        provider = mock(ScriptureProvider.class);

        service = new ScriptureService(
                provider,
                "BSB"
        );
    }

    @Test
    void shouldReturnRequestedScripture() {

        ScriptureResponse expected =
                new ScriptureResponse(
                        "BSB",
                        "JHN",
                        "John",
                        3,
                        16,
                        "John 3:16",
                        "Sample Scripture text"
                );

        when(provider.getVerse("BSB", "JHN", 3, 16))
                .thenReturn(expected);

        ScriptureResponse actual =
                service.getVerse("BSB", "JHN", 3, 16);

        assertEquals(expected, actual);

        verify(provider)
                .getVerse("BSB", "JHN", 3, 16);
    }

    @Test
    void shouldUseDefaultTranslation() {

        service.getVerse(null, "JHN", 3, 16);

        verify(provider)
                .getVerse("BSB", "JHN", 3, 16);
    }

    @Test
    void shouldNormalizeBookCode() {

        service.getVerse("BSB", "jhn", 3, 16);

        verify(provider)
                .getVerse("BSB", "JHN", 3, 16);
    }

    @Test
    void shouldRejectInvalidChapter() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.getVerse(
                                "BSB", "JHN", 0, 16)
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verifyNoInteractions(provider);
    }

    @Test
    void shouldRejectInvalidVerse() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.getVerse(
                                "BSB", "JHN", 3, 0)
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verifyNoInteractions(provider);
    }

    @Test
    void shouldRejectEmptyBookCode() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.getVerse(
                                "BSB", "", 3, 16)
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verifyNoInteractions(provider);
    }

    @Test
    void shouldRejectInvalidTranslation() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.getVerse(
                                "../BSB", "JHN", 3, 16)
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verifyNoInteractions(provider);
    }
}