package com.example.onlinequiz.controller;

import com.example.onlinequiz.entity.Attempt;
import com.example.onlinequiz.entity.Question;
import com.example.onlinequiz.entity.Quiz;
import com.example.onlinequiz.entity.User;
import com.example.onlinequiz.service.AttemptService;
import com.example.onlinequiz.service.QuizService;
import com.example.onlinequiz.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParticipantQuizControllerTest {

    @Mock
    QuizService quizService;
    @Mock
    AttemptService attemptService;
    @Mock
    UserService userService;

    @InjectMocks
    ParticipantQuizController controller;

    @BeforeEach
    void setup() {
        // MockitoExtension handles initialization
    }

    @Test
    void listAvailable_addsQuizzesToModel_andReturnsView() {
        Quiz q1 = new Quiz();
        q1.setId(1L);
        q1.setTitle("Q1");
        Quiz q2 = new Quiz();
        q2.setId(2L);
        q2.setTitle("Q2");
        when(quizService.findAll()).thenReturn(List.of(q1, q2));

        Model model = new ExtendedModelMap();
        String view = controller.listAvailable(null, model);

        assertEquals("participant/available-quizzes", view);
        assertTrue(model.containsAttribute("quizzes"));
        @SuppressWarnings("unchecked")
        List<Quiz> quizzes = (List<Quiz>) model.getAttribute("quizzes");
        assertEquals(2, quizzes.size());
        assertEquals("Q1", quizzes.get(0).getTitle());
        verify(quizService).findAll();
    }

    @Test
    void takeQuiz_whenAuthNull_redirectsToLogin_andAddsFlashError() {
        Long quizId = 10L;
        RedirectAttributes redirectAttributes = mock(RedirectAttributes.class);

        String view = controller.takeQuiz(quizId, null, mock(Model.class), redirectAttributes);

        assertEquals("redirect:/login", view);
        verify(redirectAttributes).addFlashAttribute(eq("error"), anyString());
        verifyNoInteractions(userService, quizService, attemptService);
    }

    @Test
    void takeQuiz_whenAuthPresent_loadsUserQuizStartsAttempt_andReturnsView() {
        Long quizId = 5L;
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("user@example.com");

        User user = new User();
        user.setId(99L);
        user.setEmail("user@example.com");
        when(userService.getByEmail("user@example.com")).thenReturn(user);

        Quiz quiz = new Quiz();
        quiz.setId(5L);
        when(quizService.findById(5L)).thenReturn(Optional.of(quiz));

        Attempt attempt = new Attempt();
        attempt.setId(77L);
        when(attemptService.startAttempt(5L, 99L)).thenReturn(attempt);

        Model model = new ExtendedModelMap();
        RedirectAttributes redirectAttributes = mock(RedirectAttributes.class);

        String view = controller.takeQuiz(quizId, auth, model, redirectAttributes);

        assertEquals("participant/take-quiz", view);
        assertTrue(model.containsAttribute("quiz"));
        assertTrue(model.containsAttribute("attempt"));
        assertSame(quiz, model.getAttribute("quiz"));
        assertSame(attempt, model.getAttribute("attempt"));

        verify(userService).getByEmail("user@example.com");
        verify(quizService).findById(5L);
        verify(attemptService).startAttempt(5L, 99L);
    }

    @Test
    void submitQuiz_whenAQuestionNotAnswered_redirectsBack_andSetsFlashError() {
        // Create quiz with 2 questions; only provide answer for one -> should fail
        // validation
        Quiz quiz = new Quiz();
        quiz.setId(20L);

        Question q1 = new Question();
        q1.setId(201L);
        Question q2 = new Question();
        q2.setId(202L);
        quiz.setQuestions(List.of(q1, q2));

        when(quizService.findById(20L)).thenReturn(Optional.of(quiz));

        // Mock request parameter map to include only q_201
        HttpServletRequest request = mock(HttpServletRequest.class);
        Map<String, String[]> params = new HashMap<>();
        params.put("q_201", new String[] { "11" }); // answered q1
        when(request.getParameterMap()).thenReturn(params);

        RedirectAttributes redirectAttributes = new RedirectAttributesModelMap();

        String view = controller.submitQuiz(20L, 123L, request, redirectAttributes);

        assertEquals("redirect:/quizzes/20/take", view);
        // flash attribute "error" should be present
        assertTrue(((RedirectAttributesModelMap) redirectAttributes).getFlashAttributes().containsKey("error"));
        verify(attemptService, never()).submitAttempt(anyLong(), anyMap());
    }

    @Test
    void submitQuiz_whenAllQuestionsAnswered_submitsAttempt_andRedirectsToResult() {
        // Create quiz with 2 questions; provide answers for both -> should submit
        Quiz quiz = new Quiz();
        quiz.setId(30L);

        Question q1 = new Question();
        q1.setId(301L);
        Question q2 = new Question();
        q2.setId(302L);
        quiz.setQuestions(List.of(q1, q2));

        when(quizService.findById(30L)).thenReturn(Optional.of(quiz));

        // Mock request parameter map to include both answers
        HttpServletRequest request = mock(HttpServletRequest.class);
        Map<String, String[]> params = new HashMap<>();
        params.put("q_301", new String[] { "1001" });
        params.put("q_302", new String[] { "1002" });
        when(request.getParameterMap()).thenReturn(params);

        Attempt returned = new Attempt();
        returned.setId(500L);
        when(attemptService.submitAttempt(eq(999L), anyMap())).thenReturn(returned);

        RedirectAttributes redirectAttributes = new RedirectAttributesModelMap();

        String view = controller.submitQuiz(30L, 999L, request, redirectAttributes);

        assertEquals("redirect:/attempts/500/result", view);

        // verify submitAttempt called with provided attemptId and param map
        verify(attemptService).submitAttempt(eq(999L), anyMap());
    }
}
