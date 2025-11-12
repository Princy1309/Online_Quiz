package com.example.onlinequiz.controller;

import com.example.onlinequiz.entity.User;
import com.example.onlinequiz.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/participants")
public class AdminParticipantController {

    private final UserService userService;

    public AdminParticipantController(UserService userService) {
        this.userService = userService;
    }

    // List all participants
    @GetMapping
    public String listParticipants(Model model) {
        List<User> users = userService.findAll();
        model.addAttribute("users", users);
        return "admin/participants_list";
    }

    // Delete participant (simple, mirrors your admin delete patterns)
    @GetMapping("/{id}/delete")
    public String deleteParticipant(@PathVariable Long id) {
        userService.deleteById(id);
        return "redirect:/admin/participants";
    }
}
