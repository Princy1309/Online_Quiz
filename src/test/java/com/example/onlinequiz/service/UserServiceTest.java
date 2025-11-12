package com.example.onlinequiz.service;

import com.example.onlinequiz.entity.User;
import com.example.onlinequiz.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sampleUser = new User();
        sampleUser.setId(1L);
        sampleUser.setEmail("test@example.com");
        sampleUser.setName("testuser");
    }

    @Test
    void save_shouldDelegateToRepository() {
        when(userRepository.save(sampleUser)).thenReturn(sampleUser);

        User result = userService.save(sampleUser);

        assertNotNull(result);
        assertEquals(sampleUser, result);
        verify(userRepository).save(sampleUser);
    }

    @Test
    void findByEmail_existingEmail_returnsOptionalUser() {
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(sampleUser));

        Optional<User> result = userService.findByEmail("test@example.com");

        assertTrue(result.isPresent());
        assertEquals(sampleUser, result.get());
        verify(userRepository).findByEmail("test@example.com");
    }

    @Test
    void findByEmail_nonExistingEmail_returnsEmptyOptional() {
        when(userRepository.findByEmail("none@example.com"))
                .thenReturn(Optional.empty());

        Optional<User> result = userService.findByEmail("none@example.com");

        assertTrue(result.isEmpty());
        verify(userRepository).findByEmail("none@example.com");
    }

    @Test
    void getByEmail_existingEmail_returnsUser() {
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(sampleUser));

        User result = userService.getByEmail("test@example.com");

        assertEquals(sampleUser, result);
        verify(userRepository).findByEmail("test@example.com");
    }

    @Test
    void getByEmail_nonExistingEmail_throwsException() {
        when(userRepository.findByEmail("missing@example.com"))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.getByEmail("missing@example.com"));

        assertTrue(ex.getMessage().toLowerCase().contains("user not found"));
        verify(userRepository).findByEmail("missing@example.com");
    }

    @Test
    void findAll_returnsListOfUsers() {
        List<User> users = List.of(sampleUser, new User());
        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.findAll();

        assertEquals(2, result.size());
        verify(userRepository).findAll();
    }

    @Test
    void deleteById_delegatesToRepository() {
        doNothing().when(userRepository).deleteById(1L);

        userService.deleteById(1L);

        verify(userRepository).deleteById(1L);
    }
}
