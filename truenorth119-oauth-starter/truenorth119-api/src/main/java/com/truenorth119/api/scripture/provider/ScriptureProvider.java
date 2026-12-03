package com.truenorth119.api.scripture.provider;

import com.truenorth119.api.scripture.dto.ScriptureResponse;

public interface ScriptureProvider {

    ScriptureResponse getVerse(
            String translation,
            String book,
            int chapter,
            int verse
    );
}