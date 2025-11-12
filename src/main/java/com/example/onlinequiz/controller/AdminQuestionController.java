package com.example.onlinequiz.controller;

import com.example.onlinequiz.entity.Option;
import com.example.onlinequiz.entity.Question;
import com.example.onlinequiz.entity.Quiz;
import com.example.onlinequiz.service.QuestionService;
import com.example.onlinequiz.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.stream.IntStream;

@Controller
@RequestMapping("/admin/quizzes/{quizId}/questions")
public class AdminQuestionController {

    private final QuizService quizService;
    private final QuestionService questionService;

    public AdminQuestionController(QuizService quizService, QuestionService questionService) {
        this.quizService = quizService;
        this.questionService = questionService;
    }

    @GetMapping
    public String list(@PathVariable Long quizId, Model model) {
        Quiz quiz = quizService.findById(quizId).orElseThrow();
        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questionService.findByQuizId(quizId));
        return "admin/questions_list";
    }

    @GetMapping("/new")
    public String newForm(@PathVariable Long quizId, Model model) {
        Quiz quiz = quizService.findById(quizId).orElseThrow();
        Question q = new Question();
        q.setQuiz(quiz);
        // create 4 empty options by default to fill in the form
        IntStream.range(0, 4).forEach(i -> q.addOption(new Option()));
        model.addAttribute("quiz", quiz);
        model.addAttribute("question", q);
        return "admin/question_form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long quizId, @PathVariable Long id, Model model) {
        Quiz quiz = quizService.findById(quizId).orElseThrow();
        Question q = questionService.findById(id).orElseThrow();
        // ensure at least 4 option slots
        while (q.getOptions().size() < 4) {
            q.addOption(new Option());
        }
        model.addAttribute("quiz", quiz);
        model.addAttribute("question", q);
        return "admin/question_form";
    }

    @PostMapping("/save")
    public String save(@PathVariable Long quizId,
            @ModelAttribute("question") @Valid Question question,
            BindingResult br,
            Model model) {
        // retrieve the quiz to attach
        Quiz quiz = quizService.findById(quizId).orElseThrow();
        question.setQuiz(quiz);

        // Remove empty options (text is null or blank)
        question.getOptions().removeIf(opt -> opt.getText() == null || opt.getText().trim().isEmpty());

        // Ensure each option's question reference is set
        question.getOptions().forEach(opt -> opt.setQuestion(question));

        questionService.save(question);
        return "redirect:/admin/quizzes/" + quizId + "/questions";
    }

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long quizId, @PathVariable Long id) {
        questionService.deleteById(id);
        return "redirect:/admin/quizzes/" + quizId + "/questions";
    }
}
