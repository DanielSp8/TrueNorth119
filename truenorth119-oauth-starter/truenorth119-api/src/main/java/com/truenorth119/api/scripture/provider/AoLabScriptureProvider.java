package com.truenorth119.api.scripture.provider;

import com.truenorth119.api.scripture.dto.AoLabChapterResponse;
import com.truenorth119.api.scripture.dto.ScriptureResponse;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AoLabScriptureProvider implements ScriptureProvider {

    private final RestClient restClient;

    public AoLabScriptureProvider(
            @Qualifier("scriptureRestClient") RestClient restClient) {

        this.restClient = restClient;
    }

    @Override
    public ScriptureResponse getVerse(
            String translation,
            String book,
            int chapter,
            int verse) {

        AoLabChapterResponse response;

        try {
            response = restClient.get()
                    .uri(
                            "/api/{translation}/{book}/{chapter}.simple.json",
                            translation,
                            book,
                            chapter
                    )
                    .retrieve()
                    .body(AoLabChapterResponse.class);

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Scripture chapter or translation not found",
                    ex
            );

        } catch (RestClientException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to retrieve Scripture from AO Lab",
                    ex
            );
        }

        if (response == null ||
                response.chapter() == null ||
                response.chapter().content() == null ||
                response.translation() == null ||
                response.book() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid response received from AO Lab"
            );
        }

        AoLabChapterResponse.Content verseContent =
                response.chapter()
                        .content()
                        .stream()
                        .filter(content ->
                                "verse".equals(content.type()))
                        .filter(content ->
                                content.number() != null &&
                                        content.number() == verse)
                        .findFirst()
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Requested verse not found"
                                )
                        );

        if (verseContent.text() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Scripture text missing from AO Lab response"
            );
        }

        String reference = response.book().name()
                + " " + chapter + ":" + verse;

        return new ScriptureResponse(
                response.translation().id(),
                response.book().id(),
                response.book().name(),
                chapter,
                verse,
                reference,
                verseContent.text()
        );
    }
}