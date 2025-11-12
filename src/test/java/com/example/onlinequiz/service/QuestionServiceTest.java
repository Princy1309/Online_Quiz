package com.example.onlinequiz.service;

import com.example.onlinequiz.entity.Question;
import com.example.onlinequiz.repository.QuestionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class QuestionServiceTest {

    @Mock
    private QuestionRepository questionRepository;

    @InjectMocks
    private QuestionService questionService;

    private Question question;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        question = new Question();
        question.setId(1L);
        question.setText("Sample question?");
    }

    @Test
    void findByQuizId_returnsListOfQuestions() {
        List<Question> questions = List.of(question);
        when(questionRepository.findByQuizId(10L)).thenReturn(questions);

        List<Question> result = questionService.findByQuizId(10L);

        assertEquals(1, result.size());
        assertEquals("Sample question?", result.get(0).getText());
        verify(questionRepository).findByQuizId(10L);
    }

    @Test
    void findById_existingId_returnsOptionalQuestion() {
        when(questionRepository.findById(1L)).thenReturn(Optional.of(question));

        Optional<Question> result = questionService.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("Sample question?", result.get().getText());
        verify(questionRepository).findById(1L);
    }

    @Test
    void findById_nonExistingId_returnsEmptyOptional() {
        when(questionRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Question> result = questionService.findById(99L);

        assertTrue(result.isEmpty());
        verify(questionRepository).findById(99L);
    }

    @Test
    void save_callsRepositorySave_andReturnsSavedQuestion() {
        when(questionRepository.save(question)).thenReturn(question);

        Question saved = questionService.save(question);

        assertEquals(question, saved);
        verify(questionRepository).save(question);
    }

    @Test
    void deleteById_callsRepositoryDeleteById() {
        doNothing().when(questionRepository).deleteById(1L);

        questionService.deleteById(1L);

        verify(questionRepository).deleteById(1L);
    }
}
