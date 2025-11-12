package com.example.onlinequiz.controller;

import com.example.onlinequiz.entity.Role;
import com.example.onlinequiz.entity.User;
import com.example.onlinequiz.service.MailService;
import com.example.onlinequiz.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    UserService userService;
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    MailService mailService;
    @Mock
    BindingResult bindingResult;
    @Mock
    Model model;

    @InjectMocks
    AuthController authController;

    @BeforeEach
    void setup() {
        // ensure controller is constructed with mocks by @InjectMocks
    }

    @Test
    void login_returnsLoginView() {
        String view = authController.login();
        assertEquals("login", view);
    }

    @Test
    void registerForm_populatesModelAndReturnsRegisterView() {
        // use a real (empty) model implementation to inspect attribute
        org.springframework.ui.ExtendedModelMap realModel = new org.springframework.ui.ExtendedModelMap();
        String view = authController.registerForm(realModel);
        assertEquals("register", view);
        assertTrue(realModel.containsAttribute("user"));
        assertNotNull(realModel.getAttribute("user"));
        assertTrue(realModel.getAttribute("user") instanceof User);
    }

    @Test
    void registerSubmit_whenBindingHasErrors_returnsRegisterView() {
        User user = new User(); // content doesn't matter when binding has errors
        when(bindingResult.hasErrors()).thenReturn(true);

        String view = authController.registerSubmit(user, bindingResult, model);
        assertEquals("register", view);
        // ensure we did not attempt to save user or send email
        verify(userService, never()).save(any());
        verify(mailService, never()).sendRegistrationEmail(any());
    }

    @Test
    void registerSubmit_whenEmailExists_returnsRegisterViewAndAddsError() {
        User user = new User();
        user.setEmail("exists@x.com");

        when(bindingResult.hasErrors()).thenReturn(false);
        when(userService.findByEmail("exists@x.com")).thenReturn(Optional.of(new User()));

        String view = authController.registerSubmit(user, bindingResult, model);
        assertEquals("register", view);

        // Should have added an "error" attribute to the model telling the user the
        // email exists.
        verify(model).addAttribute(eq("error"), anyString());
        verify(userService, never()).save(any());
        verify(mailService, never()).sendRegistrationEmail(any());
    }

    @Test
    void registerSubmit_success_savesUser_setsRole_and_sendsEmail_onSuccess() {
        User user = new User();
        user.setEmail("u@x.com");
        user.setPassword("rawpwd");
        user.setName("Joe");

        when(bindingResult.hasErrors()).thenReturn(false);
        when(userService.findByEmail("u@x.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("rawpwd")).thenReturn("ENCODED");
        // make save(...) return the same user instance
        when(userService.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        // mailService will succeed (do nothing)

        String view = authController.registerSubmit(user, bindingResult, model);
        assertEquals("redirect:/login?registered", view);

        // capture the saved user and inspect fields set by controller
        ArgumentCaptor<User> cap = ArgumentCaptor.forClass(User.class);
        verify(userService).save(cap.capture());
        User saved = cap.getValue();
        assertEquals("ENCODED", saved.getPassword(), "password should be encoded before save");
        assertEquals(Set.of(Role.ROLE_PARTICIPANT), saved.getRoles(), "role should be participant");

        // ensure email sending was attempted with the saved user
        verify(mailService, times(1)).sendRegistrationEmail(saved);
    }

    @Test
    void registerSubmit_success_savesUser_butMailThrows_exceptionIsHandled_andRedirects() {
        User user = new User();
        user.setEmail("u2@x.com");
        user.setPassword("rawpwd2");
        user.setName("Jane");

        when(bindingResult.hasErrors()).thenReturn(false);
        when(userService.findByEmail("u2@x.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("rawpwd2")).thenReturn("ENC2");
        when(userService.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        // Simulate mail sending throwing an exception (controller should catch and not
        // rethrow)
        doThrow(new RuntimeException("smtp failed")).when(mailService).sendRegistrationEmail(any(User.class));

        // Call controller; should not throw despite mailService throwing
        assertDoesNotThrow(() -> {
            String view = authController.registerSubmit(user, bindingResult, model);
            // still redirects even when mail fails
            assertEquals("redirect:/login?registered", view);
        });

        // Verify save happened
        ArgumentCaptor<User> cap = ArgumentCaptor.forClass(User.class);
        verify(userService).save(cap.capture());
        User saved = cap.getValue();
        assertEquals("ENC2", saved.getPassword());

        // mailService was invoked and threw — controller caught it, so test verifies
        // invocation
        verify(mailService, times(1)).sendRegistrationEmail(saved);

        // Optionally: we could capture System.err output but that's not necessary —
        // controller logs the error.
    }
}
