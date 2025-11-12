package com.example.onlinequiz.controller;

import com.example.onlinequiz.entity.Option;
import com.example.onlinequiz.entity.Question;
import com.example.onlinequiz.entity.Quiz;
import com.example.onlinequiz.service.QuestionService;
import com.example.onlinequiz.service.QuizService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminQuestionControllerTest {

    @Mock
    private QuizService quizService;
    @Mock
    private QuestionService questionService;

    @InjectMocks
    private AdminQuestionController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void newForm_attachesEmptyQuizAndQuestion_withFourEmptyOptions() {
        Long quizId = 22L;
        Quiz quiz = new Quiz();
        quiz.setId(quizId);
        when(quizService.findById(quizId)).thenReturn(Optional.of(quiz));

        Model model = new ExtendedModelMap();
        String view = controller.newForm(quizId, model);

        assertEquals("admin/question_form", view);

        Object quizAttr = model.getAttribute("quiz");
        assertSame(quiz, quizAttr);

        Object qObj = model.getAttribute("question");
        assertNotNull(qObj);
        assertTrue(qObj instanceof Question);
        Question q = (Question) qObj;

        // quiz should be set on the question
        assertSame(quiz, q.getQuiz());

        // ensure 4 options created
        assertNotNull(q.getOptions());
        assertEquals(4, q.getOptions().size());
        q.getOptions().forEach(opt -> assertNotNull(opt));
        verify(quizService).findById(quizId);
    }

    @Test
    void editForm_padsOptionsUpToFour_andReturnsFormView() {
        Long quizId = 33L;
        Long questionId = 7L;
        Quiz quiz = new Quiz();
        quiz.setId(quizId);
        // create question with only 2 options
        Question q = new Question();
        q.setId(questionId);
        q.setOptions(new ArrayList<>());
        q.addOption(new Option());
        q.addOption(new Option());

        when(quizService.findById(quizId)).thenReturn(Optional.of(quiz));
        when(questionService.findById(questionId)).thenReturn(Optional.of(q));

        Model model = new ExtendedModelMap();
        String view = controller.editForm(quizId, questionId, model);

        assertEquals("admin/question_form", view);
        assertSame(quiz, model.getAttribute("quiz"));

        Object attr = model.getAttribute("question");
        assertNotNull(attr);
        assertTrue(attr instanceof Question);
        Question returned = (Question) attr;

        // ensure at least 4 options after padding
        assertTrue(returned.getOptions().size() >= 4);
        assertEquals(4, returned.getOptions().size()); // exactly padded to 4 in controller
        verify(quizService).findById(quizId);
        verify(questionService).findById(questionId);
    }

    @Test
    void save_removesEmptyOptions_setsBackrefs_callsSave_andRedirects() {
        Long quizId = 44L;
        Quiz quiz = new Quiz();
        quiz.setId(quizId);

        // build question with options: some empty and some filled
        Question q = new Question();
        q.setOptions(new ArrayList<>());
        Option filled1 = new Option();
        filled1.setText("A");
        Option empty1 = new Option();
        empty1.setText("   "); // blank should be removed
        Option nullText = new Option();
        nullText.setText(null); // null should be removed
        Option filled2 = new Option();
        filled2.setText("B");
        q.addOption(filled1);
        q.addOption(empty1);
        q.addOption(nullText);
        q.addOption(filled2);

        when(quizService.findById(quizId)).thenReturn(Optional.of(quiz));
        when(questionService.save(any(Question.class))).thenAnswer(i -> i.getArgument(0));

        Model model = new ExtendedModelMap();
        // BindingResult not used in controller logic path for save, so we pass null
        // (controller accepts it).
        String res = controller.save(quizId, q, null, model);

        // After save, redirect path expected
        assertEquals("redirect:/admin/quizzes/" + quizId + "/questions", res);

        // Verify that only filled options remain
        assertEquals(2, q.getOptions().size());
        assertTrue(q.getOptions().stream().allMatch(opt -> opt.getText() != null && !opt.getText().trim().isEmpty()));

        // Each remaining option must reference the parent question
        q.getOptions().forEach(opt -> assertSame(q, opt.getQuestion()));

        verify(quizService).findById(quizId);
        verify(questionService).save(q);
    }

    @Test
    void delete_delegatesToService_andRedirects() {
        Long quizId = 55L;
        Long questionId = 99L;

        doNothing().when(questionService).deleteById(questionId);

        String res = controller.delete(quizId, questionId);

        assertEquals("redirect:/admin/quizzes/" + quizId + "/questions", res);
        verify(questionService).deleteById(questionId);
    }
}
