package com.example.onlinequiz.controller;

import com.example.onlinequiz.entity.Role;
import com.example.onlinequiz.entity.User;
import com.example.onlinequiz.service.MailService;
import com.example.onlinequiz.service.UserService;
import jakarta.validation.Valid;
import org.springframework.lang.Nullable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@Controller
public class AuthController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService; // may be null if bean not configured

    // MailService is @Nullable so this controller still constructs if MailService
    // bean is absent.
    public AuthController(UserService userService,
            PasswordEncoder passwordEncoder,
            @Nullable MailService mailService) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@ModelAttribute("user") @Valid User user, BindingResult br, Model model) {
        if (br.hasErrors()) {
            return "register";
        }
        if (userService.findByEmail(user.getEmail()).isPresent()) {
            model.addAttribute("error", "Email already exists");
            return "register";
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRoles(Set.of(Role.ROLE_PARTICIPANT));
        User saved = userService.save(user);

        // send registration email if MailService is available
        if (mailService != null) {
            try {
                mailService.sendRegistrationEmail(saved);
            } catch (Exception e) {
                // log but don't fail registration if email sending fails
                System.err.println("Failed to send registration email: " + e.getMessage());
            }
        }

        return "redirect:/login?registered";
    }
}

// package com.example.onlinequiz.controller;

// import com.example.onlinequiz.entity.Role;
// import com.example.onlinequiz.entity.User;
// import com.example.onlinequiz.service.UserService;
// import jakarta.validation.Valid;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.stereotype.Controller;
// import org.springframework.ui.Model;
// import org.springframework.validation.BindingResult;
// import org.springframework.web.bind.annotation.*;

// import java.util.Set;

// @Controller
// public class AuthController {

// private final UserService userService;
// private final PasswordEncoder passwordEncoder;

// public AuthController(UserService userService, PasswordEncoder
// passwordEncoder) {
// this.userService = userService;
// this.passwordEncoder = passwordEncoder;
// }

// @GetMapping("/login")
// public String login() {
// return "login";
// }

// @GetMapping("/register")
// public String registerForm(Model model) {
// model.addAttribute("user", new User());
// return "register";
// }

// @PostMapping("/register")
// public String registerSubmit(@ModelAttribute("user") @Valid User user,
// BindingResult br, Model model) {
// if (br.hasErrors()) {
// return "register";
// }
// if (userService.findByEmail(user.getEmail()).isPresent()) {
// model.addAttribute("error", "Email already exists");
// return "register";
// }
// user.setPassword(passwordEncoder.encode(user.getPassword()));
// user.setRoles(Set.of(Role.ROLE_PARTICIPANT));
// userService.save(user);
// return "redirect:/login?registered";
// }
// }
