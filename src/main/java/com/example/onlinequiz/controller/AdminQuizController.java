package com.example.onlinequiz.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.onlinequiz.service.*;
import com.example.onlinequiz.entity.*;

@Controller
@RequestMapping("/admin/quizzes")
public class AdminQuizController {
    private final QuizService quizService;

    public AdminQuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("quizzes", quizService.findAll());
        return "admin/quiz_list";
    }

    @GetMapping("/new")
    public String newQuiz(Model model) {
        model.addAttribute("quiz", new Quiz());
        return "admin/quiz_form";
    }

    @PostMapping
    public String saveQuiz(@ModelAttribute Quiz quiz) {
        quizService.save(quiz);
        return "redirect:/admin/quizzes";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("quiz", quizService.findById(id));
        return "admin/quiz_form";
    }

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        quizService.delete(id);
        return "redirect:/admin/quizzes";
    }
}
