package com.truenorth119.api.scripture.service;

import com.truenorth119.api.scripture.dto.ScriptureResponse;
import com.truenorth119.api.scripture.provider.ScriptureProvider;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ScriptureService {

    private final ScriptureProvider scriptureProvider;
    private final String defaultTranslation;

    public ScriptureService(
            ScriptureProvider scriptureProvider,
            @Value("${scripture.api.default-translation}")
            String defaultTranslation) {

        this.scriptureProvider = scriptureProvider;
        this.defaultTranslation = defaultTranslation;
    }

    public ScriptureResponse getVerse(
            String translation,
            String book,
            int chapter,
            int verse) {

        if (translation == null || translation.isBlank()) {
            translation = defaultTranslation;
        }

        translation = translation.trim();

        if (!translation.matches("[A-Za-z0-9_-]+")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid translation identifier"
            );
        }

        if (book == null ||
                !book.trim().matches("[A-Za-z0-9]{3}")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A valid Bible book code is required"
            );
        }

        if (chapter < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Chapter must be greater than zero"
            );
        }

        if (verse < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Verse must be greater than zero"
            );
        }

        book = book.trim().toUpperCase(Locale.ROOT);

        return scriptureProvider.getVerse(
                translation,
                book,
                chapter,
                verse
        );
    }
}