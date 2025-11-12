package com.example.onlinequiz.service;

import com.example.onlinequiz.entity.*;
import com.example.onlinequiz.repository.AttemptRepository;
import com.example.onlinequiz.repository.OptionRepository;
import com.example.onlinequiz.repository.QuizRepository;
import com.example.onlinequiz.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.*;

import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronization;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttemptServiceUnitTest {

    @Mock
    AttemptRepository attemptRepository;
    @Mock
    QuizRepository quizRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    OptionRepository optionRepository;
    @Mock
    MailService mailService;

    @InjectMocks
    AttemptService attemptService;

    @BeforeEach
    void setUp() {
        // no-op, MockitoExtension handles mocks
    }

    @Test
    void startAttempt_createsAttempt() {
        Quiz quiz = new Quiz();
        quiz.setId(2L);
        quiz.setQuestions(List.of());

        User user = new User();
        user.setId(7L);

        when(quizRepository.findById(2L)).thenReturn(Optional.of(quiz));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(attemptRepository.save(any())).thenAnswer(inv -> {
            Attempt a = inv.getArgument(0);
            a.setId(123L);
            return a;
        });

        var attempt = attemptService.startAttempt(2L, 7L);
        assertNotNull(attempt);
        assertEquals(123L, attempt.getId());
        assertEquals(user, attempt.getUser());
        verify(attemptRepository).save(any());
    }

    @Test
    void submitAttempt_gradesCorrectly_and_handlesTransactionSync() {
        // Setup a quiz with one question, one correct option
        Quiz quiz = new Quiz();
        quiz.setId(1L);

        Question q = new Question();
        q.setId(11L);

        Option correct = new Option();
        correct.setId(100L);
        correct.setCorrect(true);
        Option wrong = new Option();
        wrong.setId(101L);
        wrong.setCorrect(false);

        q.setOptions(List.of(correct, wrong));
        quiz.setQuestions(List.of(q));

        Attempt attempt = new Attempt();
        attempt.setId(55L);
        attempt.setQuiz(quiz);

        when(attemptRepository.findById(55L)).thenReturn(Optional.of(attempt));
        when(optionRepository.findAllById(List.of(100L))).thenReturn(List.of(correct));
        when(attemptRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Ensure TransactionSynchronization is active for this test to avoid
        // IllegalStateException
        TransactionSynchronizationManager.initSynchronization();
        try {
            var result = attemptService.submitAttempt(55L, Map.of("q_11", new String[] { "100" }));
            assertNotNull(result);
            assertEquals(1, result.getScore());
            assertNotNull(result.getFinishedAt());
            verify(attemptRepository, atLeastOnce()).save(any());
            // Because we are not running real transaction commit in this unit test,
            // mailService may be invoked asynchronously (AttemptService uses async
            // fallback).
            // Wait briefly if async logic used (CompletableFuture) to ensure it runs in
            // test environment.
            // Since mailService is mocked, we just verify no exception occurred.
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void returnsImmediately_whenAttemptAlreadyFinished() {
        // arrange
        Attempt att = new Attempt();
        att.setId(1L);
        att.setFinishedAt(LocalDateTime.now().minusMinutes(5)); // already finished
        when(attemptRepository.findById(1L)).thenReturn(Optional.of(att));

        // act
        Attempt out = attemptService.submitAttempt(1L, Map.of("q_1", new String[] { "1" }));

        // assert - should return the same attempt and not call save again
        assertThat(out).isSameAs(att);
        verify(attemptRepository, never()).save(any());
    }

    @Test
    void handlesNullAnswersMap_and_noSelections() {
        // arrange: quiz with one question but answersMap == null -> should treat as
        // empty map
        Quiz quiz = new Quiz();
        quiz.setId(2L);
        Question q = new Question();
        q.setId(21L);
        Option o = new Option();
        o.setId(201L);
        o.setCorrect(false);
        q.setOptions(List.of(o));
        quiz.setQuestions(List.of(q));

        Attempt attempt = new Attempt();
        attempt.setId(2L);
        attempt.setQuiz(quiz);

        when(attemptRepository.findById(2L)).thenReturn(Optional.of(attempt));
        when(attemptRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // Activate transaction synchronization so registerSynchronization doesn't throw
        TransactionSynchronizationManager.initSynchronization();
        try {
            // act - pass null answersMap
            Attempt out = attemptService.submitAttempt(2L, null);

            // assert - no exceptions, score should be 0 (no selection)
            assertThat(out).isNotNull();
            assertThat(out.getScore()).isEqualTo(0);
            verify(attemptRepository, atLeastOnce()).save(any());
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void processesSelectedOptions_whenSelectedNotNull_and_selectedOptionIdsNotEmpty() {
        // arrange: quiz with one question with two options, one correct.
        Quiz quiz = new Quiz();
        quiz.setId(3L);
        Question q = new Question();
        q.setId(31L);
        Option correct = new Option();
        correct.setId(301L);
        correct.setCorrect(true);
        Option other = new Option();
        other.setId(302L);
        other.setCorrect(false);
        q.setOptions(List.of(correct, other));
        quiz.setQuestions(List.of(q));

        Attempt attempt = new Attempt();
        attempt.setId(3L);
        attempt.setQuiz(quiz);

        when(attemptRepository.findById(3L)).thenReturn(Optional.of(attempt));
        when(optionRepository.findAllById(List.of(301L))).thenReturn(List.of(correct));
        when(attemptRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // ensure synchronization active so registration succeeds and we can invoke
        // afterCommit
        TransactionSynchronizationManager.initSynchronization();
        try {
            // act: user selected option 301
            Map<String, String[]> answers = Map.of("q_31", new String[] { "301" });
            Attempt out = attemptService.submitAttempt(3L, answers);

            // assert: scoring should mark as correct (since correctOptionIds ==
            // selectedSet)
            assertThat(out.getScore()).isEqualTo(1);
            assertThat(out.getFinishedAt()).isNotNull();

            // The TransactionSynchronization was registered; run afterCommit on registered
            // synchronizations
            List<TransactionSynchronization> syncs = TransactionSynchronizationManager.getSynchronizations();
            // ensure at least one registered
            assertThat(syncs).isNotEmpty();
            // invoke afterCommit to execute mail sending code path
            syncs.forEach(TransactionSynchronization::afterCommit);

            // verify mailService.sendResultEmail was called when afterCommit invoked
            verify(mailService, atLeastOnce()).sendResultEmail(out);
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void doesNotCountWhenCorrectOptionIdsEmpty() {
        // arrange: question with no correct options (edge case)
        Quiz quiz = new Quiz();
        quiz.setId(4L);
        Question q = new Question();
        q.setId(41L);
        Option a = new Option();
        a.setId(401L);
        a.setCorrect(false);
        q.setOptions(List.of(a));
        quiz.setQuestions(List.of(q));

        Attempt attempt = new Attempt();
        attempt.setId(4L);
        attempt.setQuiz(quiz);

        when(attemptRepository.findById(4L)).thenReturn(Optional.of(attempt));
        when(optionRepository.findAllById(List.of(401L))).thenReturn(List.of(a));
        when(attemptRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        TransactionSynchronizationManager.initSynchronization();
        try {
            Map<String, String[]> answers = Map.of("q_41", new String[] { "401" });
            Attempt out = attemptService.submitAttempt(4L, answers);

            // correctOptionIds is empty => should not increment score (score remains 0)
            assertThat(out.getScore()).isEqualTo(0);

            // call afterCommit to cover mail path
            List<TransactionSynchronization> syncs = TransactionSynchronizationManager.getSynchronizations();
            syncs.forEach(TransactionSynchronization::afterCommit);
            verify(mailService, atLeastOnce()).sendResultEmail(out);
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void mailService_null_path_usesNoRegistration_and_noException() {
        // arrange a simple quiz
        Quiz quiz = new Quiz();
        quiz.setId(5L);
        Question q = new Question();
        q.setId(51L);
        Option opt = new Option();
        opt.setId(501L);
        opt.setCorrect(true);
        q.setOptions(List.of(opt));
        quiz.setQuestions(List.of(q));

        Attempt attempt = new Attempt();
        attempt.setId(5L);
        attempt.setQuiz(quiz);

        when(attemptRepository.findById(5L)).thenReturn(Optional.of(attempt));
        when(optionRepository.findAllById(List.of(501L))).thenReturn(List.of(opt));
        when(attemptRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // Create an AttemptService with mailService == null to exercise that branch
        AttemptService serviceWithoutMail = new AttemptService(attemptRepository, quizRepository, userRepository,
                optionRepository, null);

        // No need to init synchronization here; submitAttempt should still work and not
        // throw
        Attempt out = serviceWithoutMail.submitAttempt(5L, Map.of("q_51", new String[] { "501" }));
        assertThat(out.getScore()).isEqualTo(1);
        // verify mailService mock not used (it belongs to the other service)
        verify(mailService, never()).sendResultEmail(any());
    }
}
