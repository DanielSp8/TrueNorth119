package com.truenorth119.api.scripture.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AoLabChapterResponse(
        Translation translation,
        Book book,
        Chapter chapter
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Translation(
            String id,
            String name
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Book(
            String id,
            String name
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Chapter(
            int number,
            List<Content> content
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Content(
            String type,
            Integer number,
            String text
    ) {}
}