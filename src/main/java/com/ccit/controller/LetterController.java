package com.ccit.controller;

import com.ccit.model.Letter;
import com.ccit.model.LetterRequest;
import com.ccit.service.LetterService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/letters")
public class LetterController {

    private final LetterService letterService;

    public LetterController(LetterService letterService) {
        this.letterService = letterService;
    }

    @GetMapping
    public List<Letter> getMyLetters() {
        return letterService.getMyLetters();
    }

    @GetMapping("/{id}")
    public Letter getLetterById(@PathVariable Long id) {
        return letterService.getLetterById(id);
    }

    @PostMapping
    public Letter createLetter(@RequestBody LetterRequest req) {
        return letterService.createLetter(req);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteLetter(@PathVariable Long id) {
        letterService.deleteLetter(id);
        return Map.of("message", "Surat berhasil dihapus");
    }
}