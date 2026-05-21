package com.example.quizupg;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class DynamicQuizActivity extends AppCompatActivity {

    private TextView tvCount, tvQuestion;
    private RadioGroup rgOptions;
    private RadioButton[] radioButtons = new RadioButton[4];
    private Button btnNext;

    private List<QuestionModel> questions;
    private int currentIndex = 0;
    private int score = 0;
    private long startTime;
    private String topic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dynamic_quiz);

        tvCount = findViewById(R.id.tv_question_count);
        tvQuestion = findViewById(R.id.tv_question_text);
        rgOptions = findViewById(R.id.rg_options);
        radioButtons[0] = findViewById(R.id.rb_opt1);
        radioButtons[1] = findViewById(R.id.rb_opt2);
        radioButtons[2] = findViewById(R.id.rb_opt3);
        radioButtons[3] = findViewById(R.id.rb_opt4);
        btnNext = findViewById(R.id.btn_next);

        questions = (ArrayList<QuestionModel>) getIntent().getSerializableExtra("questions");
        startTime = getIntent().getLongExtra("startTime", System.currentTimeMillis());
        topic = getIntent().getStringExtra("topic");

        if (questions == null || questions.isEmpty()) {
            Toast.makeText(this, "No questions loaded", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        displayQuestion();

        btnNext.setOnClickListener(v -> {
            int selectedId = rgOptions.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton selectedRb = findViewById(selectedId);
            int selectedIndex = -1;
            for (int i = 0; i < 4; i++) {
                if (radioButtons[i] == selectedRb) {
                    selectedIndex = i;
                    break;
                }
            }

            if (selectedIndex == questions.get(currentIndex).getAnswerIndex()) {
                score++;
            }

            currentIndex++;
            if (currentIndex < questions.size()) {
                displayQuestion();
            } else {
                Intent intent = new Intent(this, activity_score.class);
                intent.putExtra("score", score);
                intent.putExtra("startTime", startTime);
                intent.putExtra("topic", topic);
                startActivity(intent);
                finish();
            }
        });
    }

    private void displayQuestion() {
        QuestionModel q = questions.get(currentIndex);
        tvCount.setText("Question " + (currentIndex + 1) + "/" + questions.size());
        tvQuestion.setText(q.getQuestion());
        
        rgOptions.clearCheck();
        for (int i = 0; i < 4; i++) {
            radioButtons[i].setText(q.getOptions().get(i));
        }
    }
}
