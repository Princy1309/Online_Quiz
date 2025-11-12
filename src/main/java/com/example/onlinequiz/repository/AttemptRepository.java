package com.example.onlinequiz.repository;

import com.example.onlinequiz.entity.Attempt;
import com.example.onlinequiz.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {
    List<Attempt> findByUser(User user);

    long countByUserId(Long userId);

    long countByUserIdAndQuizId(Long userId, Long quizId);
}
