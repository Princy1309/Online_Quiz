package com.example.onlinequiz.controller;

import com.example.onlinequiz.entity.Attempt;
import com.example.onlinequiz.entity.User;
import com.example.onlinequiz.entity.Quiz;
import com.example.onlinequiz.service.AttemptService;
import com.example.onlinequiz.service.QuizService;
import com.example.onlinequiz.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
@RequestMapping("/quizzes")
public class ParticipantQuizController {

    private final QuizService quizService;
    private final AttemptService attemptService;
    private final UserService userService;

    public ParticipantQuizController(QuizService quizService, AttemptService attemptService, UserService userService) {
        this.quizService = quizService;
        this.attemptService = attemptService;
        this.userService = userService;
    }

    @GetMapping
    public String listAvailable(Authentication authentication, Model model) {
        List<Quiz> quizzes = quizService.findAll(); // or filter published
        model.addAttribute("quizzes", quizzes);
        return "participant/available-quizzes";
    }

    @GetMapping("/{quizId}/take")
    public String takeQuiz(@PathVariable Long quizId, Authentication auth, Model model,
            RedirectAttributes redirectAttributes) {
        if (auth == null) {
            redirectAttributes.addFlashAttribute("error", "Please login");
            return "redirect:/login";
        }
        User user = userService.getByEmail(auth.getName());
        Quiz quiz = quizService.findById(quizId).orElseThrow();

        Attempt attempt = attemptService.startAttempt(quizId, user.getId());
        model.addAttribute("quiz", quiz);
        model.addAttribute("attempt", attempt);
        return "participant/take-quiz";
    }

    @PostMapping("/{quizId}/submit")
    public String submitQuiz(@PathVariable Long quizId,
            @RequestParam("attemptId") Long attemptId,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        Map<String, String[]> paramMap = request.getParameterMap();

        // Server-side ensure every question answered
        Quiz quiz = quizService.findById(quizId).orElseThrow();
        for (var q : quiz.getQuestions()) {
            String key = "q_" + q.getId();
            String[] vals = paramMap.get(key);
            if (vals == null || vals.length == 0
                    || (vals.length == 1 && (vals[0] == null || vals[0].trim().isEmpty()))) {
                redirectAttributes.addFlashAttribute("error", "Please answer all questions before submitting.");
                return "redirect:/quizzes/" + quizId + "/take";
            }
        }

        Attempt attempt = attemptService.submitAttempt(attemptId, paramMap);
        return "redirect:/attempts/" + attempt.getId() + "/result";
    }
}
