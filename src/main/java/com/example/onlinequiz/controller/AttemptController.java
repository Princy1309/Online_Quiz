package com.example.onlinequiz.controller;

import com.example.onlinequiz.entity.Attempt;
import com.example.onlinequiz.entity.User;
import com.example.onlinequiz.service.AttemptService;
import com.example.onlinequiz.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/attempts")
public class AttemptController {

    private final AttemptService attemptService;
    private final UserService userService;

    public AttemptController(AttemptService attemptService, UserService userService) {
        this.attemptService = attemptService;
        this.userService = userService;
    }

    /**
     * View a single attempt result.
     * URL: /attempts/{id}/result
     */
    @GetMapping("/{id}/result")
    public String viewResult(@PathVariable Long id, Authentication auth, Model model) {
        Attempt attempt = attemptService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found"));

        // Security: allow access if user owns the attempt OR user is admin
        if (auth != null) {
            String currentEmail = auth.getName();
            User current = userService.findByEmail(currentEmail).orElse(null);

            boolean allowed = false;
            if (current != null) {
                if (attempt.getUser() != null && attempt.getUser().getId().equals(current.getId())) {
                    allowed = true;
                }
                // check admin authority (roles are stored as enums)
                if (!allowed && current.getRoles() != null) {
                    allowed = current.getRoles().stream().anyMatch(r -> r.name().equals("ROLE_ADMIN"));
                }
            }

            if (!allowed) {
                return "error/403"; // optional: create a 403 page, or return "error"
            }
        } else {
            // not authenticated — redirect to login
            return "redirect:/login";
        }

        model.addAttribute("attempt", attempt);
        model.addAttribute("quiz", attempt.getQuiz());
        model.addAttribute("answers", attempt.getAnswers());
        return "participant/attempt_result";
    }

    /**
     * List attempts for current user
     * URL: /attempts
     */
    @GetMapping
    public String listAttempts(Authentication auth, Model model) {
        if (auth == null) {
            return "redirect:/login";
        }
        String email = auth.getName();
        User user = userService.findByEmail(email).orElseThrow(() -> new IllegalStateException("User not found"));
        List<Attempt> attempts = attemptService.getAttemptsByUser(user);
        model.addAttribute("attempts", attempts);
        return "participant/attempts_list";
    }
}
