package com.ccit.repository;

import com.ccit.model.ForbiddenWord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ForbiddenWordRepository extends JpaRepository<ForbiddenWord, Long> {

    boolean existsByWord(String word);
}

