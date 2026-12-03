package com.truenorth119.api.scripture.dto;

public record ScriptureResponse(
        String translation,
        String bookCode,
        String bookName,
        int chapter,
        int verse,
        String reference,
        String text
) {}