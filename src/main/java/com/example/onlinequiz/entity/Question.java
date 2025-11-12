package com.example.onlinequiz.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "questions")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2000)
    private String text;

    // allow multiple correct options for this question
    private boolean multipleCorrect = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id")
    private Quiz quiz;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Option> options = new ArrayList<>();

    // convenience add/remove
    public void addOption(Option o) {
        options.add(o);
        o.setQuestion(this);
    }

    public void removeOption(Option o) {
        options.remove(o);
        o.setQuestion(null);
    }

    // getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public boolean isMultipleCorrect() {
        return multipleCorrect;
    }

    public void setMultipleCorrect(boolean multipleCorrect) {
        this.multipleCorrect = multipleCorrect;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    public List<Option> getOptions() {
        return options;
    }

    public void setOptions(List<Option> options) {
        this.options = options;
    }
}

// package com.example.onlinequiz.entity;

// import jakarta.persistence.*;
// import lombok.Data;

// import java.util.*;

// @Entity
// @Data
// public class Question {
// @Id
// @GeneratedValue(strategy = GenerationType.IDENTITY)
// private Long id;

// private String text;
// private boolean multipleCorrect;

// @ManyToOne
// @JoinColumn(name = "quiz_id")
// private Quiz quiz;

// @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval =
// true)
// private List<Option> options = new ArrayList<>();

// // getters and setters
// }
