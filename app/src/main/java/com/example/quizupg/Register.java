package com.example.quizupg;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class Register extends AppCompatActivity {
    EditText etName, etMail, etPassword, etConfPass;
    Button btnSignup;
    FirebaseAuth myAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etName = findViewById(R.id.name_register);
        etMail = findViewById(R.id.email_register);
        etPassword = findViewById(R.id.password_register);
        etConfPass = findViewById(R.id.password_check);
        btnSignup = findViewById(R.id.button_register);
        myAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etName.getText().toString().trim();
                String mail = etMail.getText().toString().trim();
                String password = etPassword.getText().toString().trim();
                String confPass = etConfPass.getText().toString().trim();

                if (TextUtils.isEmpty(name)) {
                    Toast.makeText(Register.this, "Please enter a display name !", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (TextUtils.isEmpty(mail)) {
                    Toast.makeText(Register.this, "Please fill in the required fields !", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (TextUtils.isEmpty(password)) {
                    Toast.makeText(Register.this, "Please fill in the required fields !", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (TextUtils.isEmpty(confPass)) {
                    Toast.makeText(Register.this, "Please confirm your password !", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (password.length() < 6) {
                    Toast.makeText(Register.this, "Password must be at least 6 characters !", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!password.equals(confPass)) {
                    Toast.makeText(Register.this, "Please enter the same password !", Toast.LENGTH_SHORT).show();
                    return;
                }

                SignUp(name, mail, password);
            }
        });
    }

    public void SignUp(String name, String mail, String password) {
        myAuth.createUserWithEmailAndPassword(mail, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = myAuth.getCurrentUser();

                            // 1. Save display name into Firebase Auth profile
                            UserProfileChangeRequest profileUpdate = new UserProfileChangeRequest.Builder()
                                    .setDisplayName(name)
                                    .build();

                            user.updateProfile(profileUpdate).addOnCompleteListener(profileTask -> {

                                // 2. Save user document to Firestore
                                Map<String, Object> userDoc = new HashMap<>();
                                userDoc.put("displayName", name);
                                userDoc.put("email", mail);
                                userDoc.put("profileUrl", "");
                                userDoc.put("total_questions", 0L);
                                userDoc.put("total_games", 0L);

                                db.collection("users").document(user.getUid())
                                        .set(userDoc)
                                        .addOnSuccessListener(aVoid -> {
                                            myAuth.signOut();
                                            Toast.makeText(Register.this, "Registration successful", Toast.LENGTH_SHORT).show();
                                            startActivity(new Intent(getApplicationContext(), MainActivity.class));
                                            finish();
                                        })
                                        .addOnFailureListener(e -> {
                                            Toast.makeText(Register.this, "Failed to save user data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                        });
                            });

                        } else {
                            Toast.makeText(Register.this, "Sign up failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
}