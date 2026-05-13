package com.example.quizupg;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    LeaderboardAdapter adapter;
    List<ScoreEntry> scoreList = new ArrayList<>();
    FirebaseFirestore db;
    FirebaseAuth mAuth;
    ListenerRegistration listenerRegistration; // so we can detach it onStop

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        recyclerView = findViewById(R.id.recyclerView);
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LeaderboardAdapter(scoreList, mAuth.getCurrentUser().getUid());
        recyclerView.setAdapter(adapter);

        listenToScores();
    }

    // ── Real-time listener (READ) ─────────────────────────────────────────────
    private void listenToScores() {
        listenerRegistration = db.collection("scores")
                .orderBy("score", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Failed to load leaderboard: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    scoreList.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        ScoreEntry entry = new ScoreEntry(
                                doc.getId(),                                    // uid (document ID)
                                doc.getString("displayName"),
                                ((Long) doc.get("score")).intValue(),
                                ((Long) doc.get("percentage")).intValue()
                        );
                        scoreList.add(entry);
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    // ── UPDATE — called from adapter ──────────────────────────────────────────
    public void updateDisplayName(String uid, String newName) {
        // Update in scores collection
        db.collection("scores").document(uid)
                .update("displayName", newName)
                .addOnSuccessListener(aVoid -> {
                    // Also keep the users collection in sync
                    db.collection("users").document(uid)
                            .update("displayName", newName);
                    Toast.makeText(this, "Name updated!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    // ── DELETE — called from adapter ──────────────────────────────────────────
    public void deleteScore(String uid) {
        new AlertDialog.Builder(this)
                .setTitle("Delete your score")
                .setMessage("Are you sure you want to remove your entry from the leaderboard?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.collection("scores").document(uid)
                            .delete()
                            .addOnSuccessListener(aVoid ->
                                    Toast.makeText(this, "Score deleted.", Toast.LENGTH_SHORT).show()
                            )
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                            );
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ── Detach listener when activity is not visible ──────────────────────────
    @Override
    protected void onStop() {
        super.onStop();
        if (listenerRegistration != null) {
            listenerRegistration.remove();
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // ScoreEntry — simple data model
    // ═════════════════════════════════════════════════════════════════════════
    public static class ScoreEntry {
        public String uid, displayName;
        public int score, percentage;

        public ScoreEntry(String uid, String displayName, int score, int percentage) {
            this.uid = uid;
            this.displayName = displayName;
            this.score = score;
            this.percentage = percentage;
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // LeaderboardAdapter — RecyclerView adapter
    // ═════════════════════════════════════════════════════════════════════════
    public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.ViewHolder> {

        List<ScoreEntry> entries;
        String currentUid;

        public LeaderboardAdapter(List<ScoreEntry> entries, String currentUid) {
            this.entries = entries;
            this.currentUid = currentUid;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_leaderboard, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ScoreEntry entry = entries.get(position);

            holder.tvRank.setText("#" + (position + 1));
            holder.tvName.setText(entry.displayName);
            holder.tvScore.setText(entry.percentage + "%");

            // Only show delete button for the current user's own row
            if (entry.uid.equals(currentUid)) {
                holder.btnDelete.setVisibility(View.VISIBLE);
                holder.btnDelete.setOnClickListener(v -> deleteScore(entry.uid));

                // Long-press on own name to edit it
                holder.tvName.setOnLongClickListener(v -> {
                    showEditNameDialog(entry.uid, entry.displayName);
                    return true;
                });
            } else {
                holder.btnDelete.setVisibility(View.GONE);
                holder.tvName.setOnLongClickListener(null);
            }
        }

        @Override
        public int getItemCount() {
            return entries.size();
        }

        // Show an edit dialog for the display name (UPDATE)
        private void showEditNameDialog(String uid, String currentName) {
            EditText input = new EditText(LeaderboardActivity.this);
            input.setInputType(InputType.TYPE_CLASS_TEXT);
            input.setText(currentName);
            input.setSelection(currentName.length()); // cursor at end

            new AlertDialog.Builder(LeaderboardActivity.this)
                    .setTitle("Edit your name")
                    .setView(input)
                    .setPositiveButton("Save", (dialog, which) -> {
                        String newName = input.getText().toString().trim();
                        if (!newName.isEmpty()) {
                            updateDisplayName(uid, newName);
                        } else {
                            Toast.makeText(LeaderboardActivity.this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvRank, tvName, tvScore;
            Button btnDelete;

            ViewHolder(View itemView) {
                super(itemView);
                tvRank = itemView.findViewById(R.id.tv_rank);
                tvName = itemView.findViewById(R.id.tv_name);
                tvScore = itemView.findViewById(R.id.tv_score);
                btnDelete = itemView.findViewById(R.id.btn_delete);
            }
        }
    }
}