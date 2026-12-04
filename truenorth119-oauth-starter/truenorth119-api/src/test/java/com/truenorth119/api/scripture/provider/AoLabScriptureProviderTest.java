package com.truenorth119.api.scripture.provider;

import com.truenorth119.api.scripture.dto.ScriptureResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class AoLabScriptureProviderTest {

    private MockRestServiceServer server;
    private AoLabScriptureProvider provider;

    private static final String URL =
            "https://bible.helloao.org/api/BSB/JHN/3.simple.json";

    private static final String CHAPTER_JSON = """
        {
            "translation": {
                "id": "BSB",
                "name": "Berean Standard Bible"
            },
            "book": {
                "id": "JHN",
                "name": "John"
            },
            "chapter": {
                "number": 3,
                "content": [
                    {
                        "type": "heading",
                        "text": "Example heading"
                    },
                    {
                        "type": "verse",
                        "number": 15,
                        "text": "Sample verse 15"
                    },
                    {
                        "type": "verse",
                        "number": 16,
                        "text": "Sample verse 16"
                    }
                ]
            }
        }
        """;

    @BeforeEach
    void setUp() {

        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://bible.helloao.org");

        server = MockRestServiceServer
                .bindTo(builder)
                .build();

        provider = new AoLabScriptureProvider(
                builder.build()
        );
    }

    @Test
    void shouldReturnRequestedVerse() {

        server.expect(requestTo(URL))
                .andRespond(withSuccess(
                        CHAPTER_JSON,
                        MediaType.APPLICATION_JSON
                ));

        ScriptureResponse response =
                provider.getVerse("BSB", "JHN", 3, 16);

        assertEquals("BSB", response.translation());
        assertEquals("JHN", response.bookCode());
        assertEquals("John", response.bookName());
        assertEquals(3, response.chapter());
        assertEquals(16, response.verse());
        assertEquals("John 3:16", response.reference());
        assertEquals("Sample verse 16", response.text());

        server.verify();
    }

    @Test
    void shouldReturnNotFoundForMissingVerse() {

        server.expect(requestTo(URL))
                .andRespond(withSuccess(
                        CHAPTER_JSON,
                        MediaType.APPLICATION_JSON
                ));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> provider.getVerse(
                                "BSB", "JHN", 3, 999)
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        server.verify();
    }

    @Test
    void shouldHandleMissingChapter() {

        server.expect(requestTo(URL))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> provider.getVerse(
                                "BSB", "JHN", 3, 16)
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        server.verify();
    }

    @Test
    void shouldHandleExternalApiFailure() {

        server.expect(requestTo(URL))
                .andRespond(withServerError());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> provider.getVerse(
                                "BSB", "JHN", 3, 16)
                );

        assertEquals(
                HttpStatus.BAD_GATEWAY,
                exception.getStatusCode()
        );

        server.verify();
    }
}