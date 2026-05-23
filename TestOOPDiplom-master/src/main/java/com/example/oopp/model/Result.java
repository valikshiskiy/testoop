package com.example.oopp.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "results")
public class Result {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String studentName;
    private String testTitle;
    private int score;
    private int totalQuestions;
    private int streak;
    private boolean perfectRun;

    private Long timeSpentSeconds;
    private String mode;
    private LocalDateTime dateTime = LocalDateTime.now();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "result_details", joinColumns = @JoinColumn(name = "result_id"))
    private List<AnswerDetail> details = new ArrayList<>();

    public Result() {}

    public Result(String studentName, String testTitle, int score, int totalQuestions) {
        this.studentName = studentName;
        this.testTitle = testTitle;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.dateTime = LocalDateTime.now();
    }

    @Embeddable
    public static class AnswerDetail {
        private String questionText;
        private String studentAnswer;
        private String correctAnswer;
        private boolean isCorrect;

        public AnswerDetail() {}

        public AnswerDetail(String questionText, String studentAnswer, String correctAnswer, boolean isCorrect) {
            this.questionText = questionText;
            this.studentAnswer = studentAnswer;
            this.correctAnswer = correctAnswer;
            this.isCorrect = isCorrect;
        }
        public String getQuestionText() { return questionText; }
        public String getStudentAnswer() { return studentAnswer; }
        public String getCorrectAnswer() { return correctAnswer; }
        public boolean isCorrect() { return isCorrect; }
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getTestTitle() { return testTitle; }
    public void setTestTitle(String testTitle) { this.testTitle = testTitle; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }
    public int getStreak() { return streak; }
    public void setStreak(int streak) { this.streak = streak; }
    public boolean isPerfectRun() { return perfectRun; }
    public void setPerfectRun(boolean perfectRun) { this.perfectRun = perfectRun; }

    public Long getTimeSpentSeconds() { return timeSpentSeconds; }
    public void setTimeSpentSeconds(Long timeSpentSeconds) { this.timeSpentSeconds = timeSpentSeconds; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public List<AnswerDetail> getDetails() { return details; }
    public void setDetails(List<AnswerDetail> details) { this.details = details; }
}