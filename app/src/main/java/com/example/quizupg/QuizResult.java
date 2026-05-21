package com.example.quizupg;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class QuizResult {
    private String uid; // Added field
    private String topic;
    private int score;
    private long timeTaken; // in seconds
    @ServerTimestamp
    private Date timestamp;

    // Required no-argument constructor for Firestore
    public QuizResult() {}

    public QuizResult(String topic, int score, long timeTaken) {
        this.topic = topic;
        this.score = score;
        this.timeTaken = timeTaken;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public long getTimeTaken() { return timeTaken; }
    public void setTimeTaken(long timeTaken) { this.timeTaken = timeTaken; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
}
