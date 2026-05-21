package com.example.quizupg;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class HomeActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_CODE = 101;

    private CircleImageView profileImage;
    private EditText etTopic;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    
    private ActivityResultLauncher<Intent> voiceLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Register voice input launcher
        voiceLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    ArrayList<String> matches = result.getData()
                        .getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    if (matches != null && !matches.isEmpty()) {
                        String text = matches.get(0);
                        etTopic.setText(text);
                        etTopic.setSelection(text.length());
                        Toast.makeText(this, "Recognized: " + text, Toast.LENGTH_SHORT).show();
                    }
                }
            }
        );
        
        setContentView(R.layout.activity_home);

        profileImage = findViewById(R.id.profile_image);
        etTopic = findViewById(R.id.et_topic);
        Button btnChangePhoto = findViewById(R.id.btn_change_photo);
        ImageButton btnVoice = findViewById(R.id.btn_voice);
        Button btnStartQuiz = findViewById(R.id.btn_start_quiz);
        Button btnViewHistory = findViewById(R.id.btn_view_history);
        Button btnLogout = findViewById(R.id.btn_logout);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        loadProfilePicture();

        btnChangePhoto.setOnClickListener(v -> checkCameraPermission());
        btnVoice.setOnClickListener(v -> startVoiceInput());
        btnStartQuiz.setOnClickListener(v -> {
            String topic = etTopic.getText().toString().trim();
            android.util.Log.d("HomeActivity", "Start Quiz clicked for topic: " + topic);
            
            if (topic.isEmpty()) {
                Toast.makeText(this, "Please enter or speak a topic", Toast.LENGTH_SHORT).show();
                return;
            }

            long startTime = System.currentTimeMillis();
            btnStartQuiz.setEnabled(false);
            btnStartQuiz.setText("Generating Quiz...");

            GroqQuizService.generateQuiz(topic, new GroqQuizService.QuizCallback() {
                @Override
                public void onSuccess(List<QuestionModel> questions) {
                    android.util.Log.d("HomeActivity", "onSuccess received " + questions.size() + " questions");
                    runOnUiThread(() -> {
                        btnStartQuiz.setEnabled(true);
                        btnStartQuiz.setText("Start Quiz");
                        
                        Intent intent = new Intent(HomeActivity.this, DynamicQuizActivity.class);
                        intent.putExtra("questions", new ArrayList<>(questions));
                        intent.putExtra("startTime", startTime);
                        intent.putExtra("topic", topic);
                        startActivity(intent);
                    });
                }

                @Override
                public void onError(Throwable t) {
                    android.util.Log.e("HomeActivity", "onError received: " + t.getMessage(), t);
                    runOnUiThread(() -> {
                        btnStartQuiz.setEnabled(true);
                        btnStartQuiz.setText("Start Quiz");
                        Toast.makeText(HomeActivity.this, "AI Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }
            });
        });
        btnViewHistory.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, HistoryActivity.class);
            startActivity(intent);
        });
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(HomeActivity.this, MainActivity.class));
            finish();
        });
    }

    // --- PART 1: PROFILE PICTURE (CAMERA & STORAGE) ---

    private void loadProfilePicture() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        db.collection("users").document(user.getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    String url = documentSnapshot.getString("profileUrl");
                    String base64Image = documentSnapshot.getString("profileImageBase64");
                    if (base64Image != null && !base64Image.isEmpty()) {
                        try {
                            byte[] decodedBytes = Base64.decode(base64Image, Base64.DEFAULT);
                            android.graphics.Bitmap decodedBitmap = android.graphics.BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                            if (decodedBitmap != null) {
                                profileImage.setImageBitmap(decodedBitmap);
                            }
                        } catch (Exception e) {
                            android.util.Log.e("HomeActivity", "Failed to decode base64 image", e);
                        }
                    }
                });
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        } else {
            openCamera();
        }
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(intent);
    }

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bitmap bitmap = null;
                    if (result.getData().getExtras() != null) {
                        bitmap = (Bitmap) result.getData().getExtras().get("data");
                    }
                    if (bitmap == null) {
                        android.util.Log.e("HomeActivity", "Camera returned no thumbnail bitmap");
                        Toast.makeText(this, "Could not capture image. Please try again.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    uploadImageToStorage(bitmap);
                }
            });

    private void uploadImageToStorage(Bitmap bitmap) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User not authenticated!", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Saving...", Toast.LENGTH_SHORT).show();

        // Compress and convert to base64
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 60, baos); // Compress for Firestore (1MB limit per doc)
        byte[] data = baos.toByteArray();
        String base64Image = Base64.encodeToString(data, Base64.DEFAULT);

        android.util.Log.d("HomeActivity", "Image size: " + data.length + " bytes, base64 length: " + base64Image.length());

        // Save base64 directly to Firestore
        saveBase64ToFirestore(base64Image);
    }

    private void saveBase64ToFirestore(String base64Image) {
        String uid = mAuth.getCurrentUser().getUid();
        java.util.Map<String, Object> profileData = new java.util.HashMap<>();
        profileData.put("profileImageBase64", base64Image);
        
        android.util.Log.d("HomeActivity", "Saving profile image to Firestore for user: " + uid);
        
        db.collection("users").document(uid).set(profileData, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    android.util.Log.d("HomeActivity", "Profile image saved successfully");
                    // Decode and display immediately
                    try {
                        byte[] decodedBytes = Base64.decode(base64Image, Base64.DEFAULT);
                        android.graphics.Bitmap decodedBitmap = android.graphics.BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                        if (decodedBitmap != null) {
                            profileImage.setImageBitmap(decodedBitmap);
                        }
                    } catch (Exception e) {
                        android.util.Log.e("HomeActivity", "Failed to decode for display", e);
                    }
                    Toast.makeText(this, "Profile picture updated", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    android.util.Log.e("HomeActivity", "Failed to save profile image to Firestore", e);
                    String errorMsg = e.getMessage();
                    if (errorMsg != null && errorMsg.contains("Permission denied") || errorMsg.contains("PERMISSION_DENIED")) {
                        Toast.makeText(this, "Check Firestore Security Rules.", Toast.LENGTH_LONG).show();
                    } else if (errorMsg != null && errorMsg.contains("exceeds the maximum")) {
                        Toast.makeText(this, "Image too large. Try a smaller photo.", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Failed to save: " + errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // --- VOICE INPUT METHODS ---

    private void startVoiceInput() {
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.ENGLISH);
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a quiz topic...");
            voiceLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Speech recognition not supported on this device", Toast.LENGTH_SHORT).show();
            android.util.Log.e("HomeActivity", "Speech recognition error", e);
        }
    }
}
