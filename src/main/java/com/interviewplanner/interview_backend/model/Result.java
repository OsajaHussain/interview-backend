package com.interviewplanner.interview_backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "results")
public class Result {
    @Id
    private String id;
    private String question;
    private String answer;
    private int score;
    private String feedback;

    public Result() {}

    public Result(String question, String answer, int score, String feedback) {
        this.question = question;
        this.answer = answer;
        this.score = score;
        this.feedback = feedback;
    }

    public String getId() { return id; }
    public String getQuestion() { return question; }
    public String getAnswer() { return answer; }
    public int getScore() { return score; }
    public String getFeedback() { return feedback; }
}