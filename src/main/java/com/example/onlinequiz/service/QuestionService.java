package com.example.onlinequiz.service;

import com.example.onlinequiz.entity.Question;
import com.example.onlinequiz.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class QuestionService {
    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public List<Question> findByQuizId(Long quizId) {
        return questionRepository.findByQuizId(quizId);
    }

    public Optional<Question> findById(Long id) {
        return questionRepository.findById(id);
    }

    public Question save(Question q) {
        return questionRepository.save(q);
    }

    public void deleteById(Long id) {
        questionRepository.deleteById(id);
    }
}

// package com.example.onlinequiz.service;

// import org.springframework.stereotype.Service;
// import org.springframework.beans.factory.annotation.Autowired;
// import com.example.onlinequiz.entity.*;
// import com.example.onlinequiz.repository.*;

// import java.util.*;

// @Service
// public class QuestionService {
// @Autowired
// private QuestionRepository questionRepository;

// public Question save(Question question) {
// return questionRepository.save(question);
// }

// public void delete(Long id) {
// questionRepository.deleteById(id);
// }

// public List<Question> findAll() {
// return questionRepository.findAll();
// }
// }
