package com.example.onlinequiz.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/participant")
public class ParticipantController {

    @GetMapping("/home")
    public String home() {
        return "/quizzes";
    }
}
