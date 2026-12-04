package com.truenorth119.api.scripture.controller;

import com.truenorth119.api.scripture.dto.ScriptureResponse;
import com.truenorth119.api.scripture.service.ScriptureService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/scriptures")
public class ScriptureController {

    private final ScriptureService scriptureService;

    public ScriptureController(
            ScriptureService scriptureService) {

        this.scriptureService = scriptureService;
    }

    @GetMapping
    public ScriptureResponse getVerse(
            @RequestParam(name = "translation", required = false)
            String translation,

            @RequestParam(name = "book")
            String book,

            @RequestParam(name = "chapter")
            int chapter,

            @RequestParam(name = "verse")
            int verse) {

        return scriptureService.getVerse(
                translation,
                book,
                chapter,
                verse
        );
    }
}