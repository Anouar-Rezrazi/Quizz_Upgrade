package com.example.quizz_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Quiz4 extends AppCompatActivity {

    RadioGroup rg;
    RadioButton rb;
    Button btnNext;
    String correctResponse="William Shakespeare";
    int score;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quiz4);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        rg = findViewById(R.id.rg);
        btnNext=findViewById(R.id.buttonNext);
        Intent i1=getIntent();
        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                score = i1.getIntExtra("score",0);
                if(rg.getCheckedRadioButtonId()==-1){
                    Toast.makeText(getApplicationContext(), "Merci de choisir une réponse SVP !", Toast.LENGTH_SHORT).show();
                }else{
                    rb = findViewById(rg.getCheckedRadioButtonId());
                    if(rb.getText().toString().equals(correctResponse)){
                        score += 1;
                    }
                    Intent i2 = new Intent(getApplicationContext(), Quiz5.class);
                    i2.putExtra("score",score);
                    startActivity(i2);
                    finish();
                    overridePendingTransition(R.anim.exit,R.anim.entry);
                }
            }
        });
    }
}