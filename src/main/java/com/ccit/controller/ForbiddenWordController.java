package com.ccit.controller;

import com.ccit.model.ForbiddenWord;
import com.ccit.repository.ForbiddenWordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/forbidden-words")
public class ForbiddenWordController {

    private final ForbiddenWordRepository repository;

    public ForbiddenWordController(ForbiddenWordRepository repository) {
        this.repository = repository;
    }

    // Lihat semua kata terlarang
    @GetMapping
    public List<ForbiddenWord> getAll() {
        return repository.findAll();
    }

    // Tambah kata terlarang
    @PostMapping
    public ForbiddenWord add(@RequestBody Map<String, String> body) {
        String word = body.get("word");

        if (word == null || word.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kata tidak boleh kosong");
        }

        word = word.trim().toLowerCase();

        if (repository.existsByWord(word)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Kata sudah ada");
        }

        ForbiddenWord forbiddenWord = new ForbiddenWord();
        forbiddenWord.setWord(word);
        return repository.save(forbiddenWord);
    }

    // Hapus kata terlarang
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repository.deleteById(id);
    }
}
