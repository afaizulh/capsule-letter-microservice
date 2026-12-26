package com.ccit.repository;

import com.ccit.model.Letter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LetterRepository extends JpaRepository<Letter, Long> {
    List<Letter> findByUserIdOrderByCreatedAtDesc(Long userId);
}
