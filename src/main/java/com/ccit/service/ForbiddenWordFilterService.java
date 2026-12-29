package com.ccit.service;

import com.ccit.model.ForbiddenWord;
import com.ccit.repository.ForbiddenWordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ForbiddenWordFilterService {

    private final ForbiddenWordRepository repository;

    public ForbiddenWordFilterService(ForbiddenWordRepository repository) {
        this.repository = repository;
    }

    public void check(String title, String content) {
        // Gabungkan judul dan isi, lalu jadikan huruf kecil
        String text = (title + " " + content).toLowerCase();

        // Ambil daftar kata dari database, lalu periksa satu per satu
        for (ForbiddenWord forbiddenWord : repository.findAll()) {
            if (text.contains(forbiddenWord.getWord())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Surat mengandung kata terlarang");
            }
        }
    }
}