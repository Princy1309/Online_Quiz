package com.example.onlinequiz.service;

import com.example.onlinequiz.entity.*;
import com.example.onlinequiz.repository.AttemptRepository;
import com.example.onlinequiz.repository.OptionRepository;
import com.example.onlinequiz.repository.QuizRepository;
import com.example.onlinequiz.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AttemptService {

    private final AttemptRepository attemptRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final OptionRepository optionRepository;
    private final MailService mailService; // optional; if not present, you can remove sending line

    public AttemptService(AttemptRepository attemptRepository,
            QuizRepository quizRepository,
            UserRepository userRepository,
            OptionRepository optionRepository,
            MailService mailService) {
        this.attemptRepository = attemptRepository;
        this.quizRepository = quizRepository;
        this.userRepository = userRepository;
        this.optionRepository = optionRepository;
        this.mailService = mailService;
    }

    @Transactional
    public Attempt startAttempt(Long quizId, Long userId) {
        Quiz quiz = quizRepository.findById(quizId).orElseThrow(() -> new NoSuchElementException("Quiz not found"));
        User user = userRepository.findById(userId).orElseThrow(() -> new NoSuchElementException("User not found"));

        Attempt attempt = new Attempt();
        attempt.setQuiz(quiz);
        attempt.setUser(user);
        attempt.setStartedAt(LocalDateTime.now());
        attempt.setMaxScore(quiz.getQuestions().size());
        attempt = attemptRepository.save(attempt);
        return attempt;
    }

    @Transactional
    public Attempt submitAttempt(Long attemptId, Map<String, String[]> answersMap) {
        Attempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new NoSuchElementException("Attempt not found"));
        if (attempt.getFinishedAt() != null)
            return attempt;

        Quiz quiz = attempt.getQuiz();

        if (answersMap == null)
            answersMap = Map.of();

        int correctCount = 0;
        for (Question q : quiz.getQuestions()) {
            String key = "q_" + q.getId();
            String[] selected = answersMap.get(key);
            List<Long> selectedOptionIds = new ArrayList<>();
            if (selected != null) {
                for (String s : selected) {
                    try {
                        selectedOptionIds.add(Long.parseLong(s));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            Answer answer = new Answer();
            answer.setQuestion(q);

            if (!selectedOptionIds.isEmpty()) {
                List<Option> opts = optionRepository.findAllById(selectedOptionIds);
                answer.setSelectedOptions(opts);
            }

            attempt.addAnswer(answer);

            Set<Long> correctOptionIds = q.getOptions().stream()
                    .filter(Option::isCorrect)
                    .map(Option::getId)
                    .collect(Collectors.toSet());

            Set<Long> selectedSet = new HashSet<>(selectedOptionIds);

            if (!correctOptionIds.isEmpty() && Objects.equals(correctOptionIds, selectedSet)) {
                correctCount++;
            }
        }

        attempt.setScore(correctCount);
        attempt.setFinishedAt(LocalDateTime.now());
        attemptRepository.save(attempt);

        // send email after the transaction commits to avoid holding DB locks while
        // sending mail
        if (mailService != null) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void suspend() {
                }

                @Override
                public void resume() {
                }

                @Override
                public void flush() {
                }

                @Override
                public void beforeCommit(boolean readOnly) {
                }

                @Override
                public void beforeCompletion() {
                }

                @Override
                public void afterCommit() {
                    try {
                        mailService.sendResultEmail(attempt);
                    } catch (Exception e) {
                        // log but do not rethrow, email failure shouldn't break the flow
                        System.err.println("Failed to send result email after commit: " + e.getMessage());
                    }
                }

                @Override
                public void afterCompletion(int status) {
                }
            });
        }

        return attempt;
    }

    public Optional<Attempt> findById(Long id) {
        return attemptRepository.findById(id);
    }

    public List<Attempt> getAttemptsByUser(User user) {
        return attemptRepository.findByUser(user);
    }

    public long countAttemptsByUser(Long userId) {
        return attemptRepository.countByUserId(userId);
    }

    public long countAttemptsByUserAndQuiz(Long userId, Long quizId) {
        return attemptRepository.countByUserIdAndQuizId(userId, quizId);
    }
}

// package com.example.onlinequiz.service;

// import com.example.onlinequiz.entity.*;
// import com.example.onlinequiz.repository.AttemptRepository;
// import com.example.onlinequiz.repository.OptionRepository;
// import com.example.onlinequiz.repository.QuizRepository;
// import com.example.onlinequiz.repository.UserRepository;
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

// import java.time.LocalDateTime;
// import java.util.*;
// import java.util.stream.Collectors;

// @Service
// public class AttemptService {

// private final AttemptRepository attemptRepository;
// private final QuizRepository quizRepository;
// private final UserRepository userRepository;
// private final OptionRepository optionRepository;
// private final MailService mailService; // optional; if not present, you can
// remove sending line

// public AttemptService(AttemptRepository attemptRepository,
// QuizRepository quizRepository,
// UserRepository userRepository,
// OptionRepository optionRepository,
// MailService mailService) {
// this.attemptRepository = attemptRepository;
// this.quizRepository = quizRepository;
// this.userRepository = userRepository;
// this.optionRepository = optionRepository;
// this.mailService = mailService;
// }

// @Transactional
// public Attempt startAttempt(Long quizId, Long userId) {
// Quiz quiz = quizRepository.findById(quizId).orElseThrow(() -> new
// NoSuchElementException("Quiz not found"));
// User user = userRepository.findById(userId).orElseThrow(() -> new
// NoSuchElementException("User not found"));

// Attempt attempt = new Attempt();
// attempt.setQuiz(quiz);
// attempt.setUser(user);
// attempt.setStartedAt(LocalDateTime.now());
// attempt.setMaxScore(quiz.getQuestions().size());
// attempt = attemptRepository.save(attempt);
// return attempt;
// }

// @Transactional
// public Attempt submitAttempt(Long attemptId, Map<String, String[]>
// answersMap) {
// Attempt attempt = attemptRepository.findById(attemptId)
// .orElseThrow(() -> new NoSuchElementException("Attempt not found"));
// if (attempt.getFinishedAt() != null)
// return attempt;

// Quiz quiz = attempt.getQuiz();

// if (answersMap == null)
// answersMap = Map.of();

// int correctCount = 0;
// for (Question q : quiz.getQuestions()) {
// String key = "q_" + q.getId();
// String[] selected = answersMap.get(key);
// List<Long> selectedOptionIds = new ArrayList<>();
// if (selected != null) {
// for (String s : selected) {
// try {
// selectedOptionIds.add(Long.parseLong(s));
// } catch (NumberFormatException ignored) {
// }
// }
// }

// Answer answer = new Answer();
// answer.setQuestion(q);

// if (!selectedOptionIds.isEmpty()) {
// List<Option> opts = optionRepository.findAllById(selectedOptionIds);
// answer.setSelectedOptions(opts);
// }

// attempt.addAnswer(answer);

// Set<Long> correctOptionIds = q.getOptions().stream()
// .filter(Option::isCorrect)
// .map(Option::getId)
// .collect(Collectors.toSet());

// Set<Long> selectedSet = new HashSet<>(selectedOptionIds);

// if (!correctOptionIds.isEmpty() && Objects.equals(correctOptionIds,
// selectedSet)) {
// correctCount++;
// }
// }

// attempt.setScore(correctCount);
// attempt.setFinishedAt(LocalDateTime.now());
// attemptRepository.save(attempt);

// // send email after the transaction commits to avoid holding DB locks while
// sending mail
// if (mailService != null) {
// TransactionSynchronizationManager.registerSynchronization(new
// TransactionSynchronization() {
// @Override
// public void afterCommit() {
// try {
// mailService.sendResultEmail(attempt);
// } catch (Exception e) {
// // log but do not rethrow, email failure shouldn't break the flow
// System.err.println("Failed to send result email after commit: " +
// e.getMessage());
// }
// }
// });
// }

// // // send email (optional) — remove if MailService not configured
// // try {
// // if (mailService != null)
// // mailService.sendResultEmail(attempt);
// // } catch (Exception e) {
// // // log but don't fail grading
// // System.err.println("Failed to send result email: " + e.getMessage());
// // }

// // return attempt;
// }

// public Optional<Attempt> findById(Long id) {
// return attemptRepository.findById(id);
// }

// public List<Attempt> getAttemptsByUser(User user) {
// return attemptRepository.findByUser(user);
// }

// public long countAttemptsByUser(Long userId) {
// return attemptRepository.countByUserId(userId);
// }

// public long countAttemptsByUserAndQuiz(Long userId, Long quizId) {
// return attemptRepository.countByUserIdAndQuizId(userId, quizId);
// }
// }
