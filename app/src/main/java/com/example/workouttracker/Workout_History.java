package com.example.workouttracker;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class Workout_History extends AppCompatActivity {
    //controls
    private TextView workoutHistoryText;
    private TextView historyStatusLabel;
    private Button refreshButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout_history);

        //finding the controls
        workoutHistoryText = findViewById(R.id.workoutHistoryText);
        historyStatusLabel = findViewById(R.id.historyStatusLabel);
        refreshButton = findViewById(R.id.refreshButton);

        Button backButton = findViewById(R.id.backButton);

        refreshButton.setOnClickListener(v -> loadWorkouts());
        backButton.setOnClickListener(v -> finish());

    }

    //load workout history whenever this screen becomes visible
    @Override
    protected void onStart(){
        super.onStart();
        loadWorkouts();
    }

    //retrieve and display the signed-in user's saved workouts
    private void loadWorkouts() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        //check that a user is logged in before requesting their records
        if (user == null) {
            workoutHistoryText.setText("");
            historyStatusLabel.setText("Please log in first");
            return;
        }

        historyStatusLabel.setText("Loading...");
        refreshButton.setEnabled(false);

        //retrieve this user's workouts, ordered by newest workout date first
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("workouts")
                .orderBy("date", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(this, results -> {
                    //build one block of text containing all the saved workouts
                    StringBuilder history = new StringBuilder();

                    //read each workout document and add its details to the history text
                    for (QueryDocumentSnapshot workout : results) {
                        history.append(workout.getString("date"))
                                .append("\n")
                                .append(workout.get("exercise"))
                                .append("\nSets: ")
                                .append(workout.getLong("sets"))
                                .append(" | Reps: ")
                                .append(workout.getLong("reps"))
                                .append("\nAdded weight: ")
                                .append(workout.getDouble("weight"))
                                .append(" lb\n");

                        String notes = workout.getString("notes");

                        if (notes != null && !notes.isEmpty()) {
                            history.append("Notes: ")
                                    .append(notes)
                                    .append("\n");
                        }

                        history.append("\n\n");
                    }

                    workoutHistoryText.setText(history.toString());

                    historyStatusLabel.setText(results.isEmpty()
                            ? "No workouts yet" : "Workouts loaded: " +
                            results.size());

                    refreshButton.setEnabled(true);
                })

                .addOnFailureListener(this, error -> {
                    historyStatusLabel.setText("Could not load workouts: " +
                            error.getLocalizedMessage());

                    refreshButton.setEnabled(true);
                });
    }
}