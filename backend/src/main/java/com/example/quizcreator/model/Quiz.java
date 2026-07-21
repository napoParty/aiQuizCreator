package com.example.quizcreator.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class Quiz {

    private UUID id;
    private CreatedBy createdBy;
    private String question;
    private List<String> choices;
    private int answerIndex;
    private String explanation;
    private List<Integer> sourcePages;
    private QuizStatus status;
    private Instant createdAt;

    public Quiz() {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
    }

    public Quiz(CreatedBy createdBy, String question, List<String> choices,
                int answerIndex, String explanation, List<Integer> sourcePages, QuizStatus status) {
        this();
        this.createdBy = createdBy;
        this.question = question;
        this.choices = choices;
        this.answerIndex = answerIndex;
        this.explanation = explanation;
        this.sourcePages = sourcePages;
        this.status = status;
    }

    // Getters and Setters

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public CreatedBy getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(CreatedBy createdBy) {
        this.createdBy = createdBy;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public List<String> getChoices() {
        return choices;
    }

    public void setChoices(List<String> choices) {
        this.choices = choices;
    }

    public int getAnswerIndex() {
        return answerIndex;
    }

    public void setAnswerIndex(int answerIndex) {
        this.answerIndex = answerIndex;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public List<Integer> getSourcePages() {
        return sourcePages;
    }

    public void setSourcePages(List<Integer> sourcePages) {
        this.sourcePages = sourcePages;
    }

    public QuizStatus getStatus() {
        return status;
    }

    public void setStatus(QuizStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
