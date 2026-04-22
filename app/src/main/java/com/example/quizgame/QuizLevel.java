package com.example.quizgame;

import java.util.List;

public class QuizLevel {
    private int levelNumber;
    private String title;
    private boolean isUnlocked;
    private List<Question> questions;

    public QuizLevel(int levelNumber, String title, boolean isUnlocked, List<Question> questions) {
        this.levelNumber = levelNumber;
        this.title = title;
        this.isUnlocked = isUnlocked;
        this.questions = questions;
    }

    public int getLevelNumber() { return levelNumber; }
    public String getTitle() { return title; }
    public boolean isUnlocked() { return isUnlocked; }
    public void setUnlocked(boolean unlocked) { isUnlocked = unlocked; }
    public List<Question> getQuestions() { return questions; }
}