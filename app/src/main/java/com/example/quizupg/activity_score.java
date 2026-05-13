package com.example.quizupg;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class activity_score extends AppCompatActivity {

    ProgressBar pb;
    TextView tvscore;
    Button btnTryAgain, btnLogout, btnLeaderboard;
    int score;
    FirebaseFirestore db;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_score);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        pb = findViewById(R.id.progressBar);
        tvscore = findViewById(R.id.textView2);
        btnLogout = findViewById(R.id.button_logout);
        btnTryAgain = findViewById(R.id.button_tryagain);
        btnLeaderboard = findViewById(R.id.button_leaderboard); // we'll add this to XML in Step 5

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        score = getIntent().getIntExtra("score", 0);
        int percentage = 100 * score / 5;
        tvscore.setText(percentage + "%");
        pb.setProgress(percentage);

        // Save score to Firestore as soon as the screen loads
        saveScore(score, percentage);

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                Toast.makeText(activity_score.this, "Merci pour votre participation !", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });

        btnTryAgain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), Quiz1.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });

        btnLeaderboard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), LeaderboardActivity.class));
            }
        });
    }

    private void saveScore(int score, int percentage) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        String uid = user.getUid();
        String displayName = user.getDisplayName(); // saved during registration

        Map<String, Object> scoreDoc = new HashMap<>();
        scoreDoc.put("displayName", displayName);
        scoreDoc.put("score", score);
        scoreDoc.put("percentage", percentage);
        scoreDoc.put("timestamp", new Date()); // server-side date

        // .set() overwrites — so each user always has one score entry (their latest)
        db.collection("scores").document(uid)
                .set(scoreDoc)
                .addOnSuccessListener(aVoid -> {
                    // silent success — no need to bother the user
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(activity_score.this, "Could not save score: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}