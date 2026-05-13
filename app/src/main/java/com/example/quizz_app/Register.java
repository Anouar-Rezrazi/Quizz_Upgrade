package com.example.quizz_app;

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
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class Register extends AppCompatActivity {
    EditText etName, etMail, etPassword, etConfPass;
    Button btnSignup;
    FirebaseAuth myAuth;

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
        etName=findViewById(R.id.name_register);
        etMail=findViewById(R.id.email_register);
        etPassword=findViewById(R.id.password_register);
        etConfPass=findViewById(R.id.password_check);
        btnSignup=findViewById(R.id.button_register);
        myAuth=FirebaseAuth.getInstance();
        btnSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String mail=etMail.getText().toString();
                String password=etPassword.getText().toString();
                String confPass=etConfPass.getText().toString();
                if(TextUtils.isEmpty(mail)){
                    Toast.makeText(Register.this,"Please fill in the required fields !",Toast.LENGTH_SHORT).show();
                    return;
                }
                if(TextUtils.isEmpty(password)){
                    Toast.makeText(Register.this, "Please fill in the required fields !", Toast.LENGTH_SHORT).show();
                    return;
                }
                if(TextUtils.isEmpty(confPass)){
                    Toast.makeText(Register.this, "Please confirm your password !", Toast.LENGTH_SHORT).show();
                    return;
                }
                if(password.length()<6){
                    Toast.makeText(Register.this, "Password must be at least 6 characters !", Toast.LENGTH_SHORT).show();
                    return;
                }
                if(!password.equals(confPass)){
                    Toast.makeText(Register.this, "Please enter the same password !", Toast.LENGTH_SHORT).show();
                    return;
                }
                SignUp(mail,password);
            }
        });
    }
    public void SignUp(String mail,String password){
        myAuth.createUserWithEmailAndPassword(mail,password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if(task.isSuccessful()){
                    myAuth.signOut();
                    Toast.makeText(Register.this, "Registration successful", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(getApplicationContext(), MainActivity.class));
                    finish();
                }else{
                    Toast.makeText(Register.this, "Sign up failed " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}