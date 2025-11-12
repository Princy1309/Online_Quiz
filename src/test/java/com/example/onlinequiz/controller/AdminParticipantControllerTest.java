package com.example.onlinequiz.controller;

import com.example.onlinequiz.entity.User;
import com.example.onlinequiz.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminParticipantControllerTest {

    @Mock
    private UserService userService;
    @InjectMocks
    private AdminParticipantController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void listParticipants_addsUsersToModel_andReturnsView() {
        // create a mocked user so we don't depend on entity constructors
        User user1 = mock(User.class);
        User user2 = mock(User.class);
        List<User> users = List.of(user1, user2);

        when(userService.findAll()).thenReturn(users);

        Model model = new ExtendedModelMap();
        String view = controller.listParticipants(model);

        assertEquals("admin/participants_list", view);
        assertTrue(model.containsAttribute("users"));
        assertSame(users, model.getAttribute("users"));

        verify(userService).findAll();
    }

    @Test
    void deleteParticipant_delegatesToService_andRedirects() {
        doNothing().when(userService).deleteById(42L);

        String result = controller.deleteParticipant(42L);

        assertEquals("redirect:/admin/participants", result);
        verify(userService).deleteById(42L);
    }
}
