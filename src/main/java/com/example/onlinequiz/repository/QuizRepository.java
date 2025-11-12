package com.example.onlinequiz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.onlinequiz.entity.Quiz;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
}
