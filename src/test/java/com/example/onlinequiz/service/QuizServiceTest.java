package com.example.onlinequiz.service;

import com.example.onlinequiz.entity.Quiz;
import com.example.onlinequiz.repository.QuizRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    QuizRepository quizRepository;

    @InjectMocks
    QuizService quizService;

    @Test
    void findAll_returnsList() {
        Quiz q = new Quiz();
        q.setTitle("Title1");
        when(quizRepository.findAll()).thenReturn(List.of(q));

        var result = quizService.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Title1", result.get(0).getTitle());
        verify(quizRepository).findAll();
    }

    @Test
    void findById_returnsOptional() {
        Quiz q = new Quiz();
        q.setId(10L);
        when(quizRepository.findById(10L)).thenReturn(Optional.of(q));

        var opt = quizService.findById(10L);
        assertTrue(opt.isPresent());
        assertEquals(10L, opt.get().getId());
        verify(quizRepository).findById(10L);
    }

    @Test
    void save_and_delete_delegate() {
        Quiz q = new Quiz();
        when(quizRepository.save(q)).thenReturn(q);

        var saved = quizService.save(q);
        assertSame(q, saved);
        verify(quizRepository).save(q);

        quizService.delete(5L);
        verify(quizRepository).deleteById(5L);
    }
}
