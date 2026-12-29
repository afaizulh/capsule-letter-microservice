
package com.ccit.service;

import com.ccit.model.Letter;
import com.ccit.model.LetterRequest;
import com.ccit.model.User;
import com.ccit.repository.LetterRepository;
import com.ccit.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LetterService {

    private final LetterRepository letterRepository;
    private final UserRepository userRepository;
    private final ForbiddenWordFilterService forbiddenWordFilter;

    public LetterService(LetterRepository letterRepository, UserRepository userRepository,
            ForbiddenWordFilterService forbiddenWordFilter) {
        this.letterRepository = letterRepository;
        this.userRepository = userRepository;
        this.forbiddenWordFilter = forbiddenWordFilter;
    }

    // Helper: Ambil object User yang sedang login dari token JWT
    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User tidak ditemukan"));
    }

    public List<Letter> getMyLetters() {
        User currentUser = getCurrentUser();
        List<Letter> letters = letterRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());
        letters.forEach(this::maskIfLocked);
        return letters;
    }

    public Letter getLetterById(Long id) {
        User currentUser = getCurrentUser();
        Letter letter = letterRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Surat tidak ditemukan"));

        // Pastikan hanya pemilik surat yang bisa membuka
        if (!letter.getUserId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Kamu tidak memiliki akses ke surat ini");
        }

        // Jika sudah waktunya terbuka & belum pernah dibuka sebelumnya, catat openedAt
        if (!LocalDateTime.now().isBefore(letter.getUnlockDate()) && letter.getOpenedAt() == null) {
            letter.setOpenedAt(LocalDateTime.now());
            letterRepository.save(letter);
        }

        maskIfLocked(letter);
        return letter;
    }

    public Letter createLetter(LetterRequest req) {
        if (req.getTitle() == null || req.getTitle().isBlank() ||
                req.getContent() == null || req.getContent().isBlank() ||
                req.getUnlockDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title, content, dan unlockDate wajib diisi");
        }

        forbiddenWordFilter.check(req.getTitle(), req.getContent());

        User currentUser = getCurrentUser();

        Letter letter = new Letter();
        letter.setUserId(currentUser.getId());
        letter.setCategoryId(req.getCategoryId());
        letter.setTitle(req.getTitle());
        letter.setContent(req.getContent());
        letter.setAttachment(req.getAttachment());
        letter.setUnlockDate(req.getUnlockDate());

        return letterRepository.save(letter);
    }

    public void deleteLetter(Long id) {
        User currentUser = getCurrentUser();
        Letter letter = letterRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Surat tidak ditemukan"));

        if (!letter.getUserId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tidak bisa menghapus surat milik orang lain");
        }

        letterRepository.delete(letter);
    }

    // Sensor isi surat jika waktu sekarang masih sebelum unlockDate
    private void maskIfLocked(Letter letter) {
        if (LocalDateTime.now().isBefore(letter.getUnlockDate())) {
            letter.setContent("[TERKUNCI] Kapsul surat ini baru dapat dibuka pada " + letter.getUnlockDate());
            letter.setAttachment(null);
        }
    }
}