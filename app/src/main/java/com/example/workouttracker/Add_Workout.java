package com.example.workouttracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.ArrayAdapter;

import com.google.firebase.Firebase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class Add_Workout extends AppCompatActivity {

    private Spinner exerciseSpinner;

    private EditText setsInput;
    private EditText repsInput;
    private EditText weightInput;
    private EditText notesInput;

    private TextView selectedDateLabel;
    private TextView saveStatusLabel;

    private Button saveWorkButton;

    private final Calendar selectedDate = Calendar.getInstance();

    private FirebaseAuth auth;
    private FirebaseFirestore database;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_workout);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //connect to Firebase Authentication and the Firestone database
        auth = FirebaseAuth.getInstance();
        database = FirebaseFirestore.getInstance();

        exerciseSpinner = findViewById(R.id.exerciseSpinner);
        // Make the selected text black.
        ArrayAdapter<CharSequence> adapter =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.Body_Weight_Workouts,
                        R.layout.spinner_item
                );

        // Keep the opened dropdown's default styling.
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        exerciseSpinner.setAdapter(adapter);

        setsInput = findViewById(R.id.setsInput);
        repsInput = findViewById(R.id.repsInput);
        weightInput = findViewById(R.id.weightInput);
        notesInput = findViewById(R.id.notesInput);

        selectedDateLabel = findViewById(R.id.selectedDateLabel);
        saveStatusLabel = findViewById(R.id.saveStatusLabel);

        Button selectDateButton = findViewById(R.id.selectDateButton);
        saveWorkButton = findViewById(R.id.saveWorkButton);
        Button backButton = findViewById(R.id.backButton);

        //restore the chosen date after screen recreation
        if (savedInstanceState != null) {
            selectedDate.setTimeInMillis(savedInstanceState.getLong(
                    "selected_date", selectedDate.getTimeInMillis()));
        }

        //set up the date picker, save button and  back button
        updateDateLabel();
        selectDateButton.setOnClickListener(v -> showDatePicker());

        saveWorkButton.setOnClickListener(v -> saveWorkout());

        backButton.setOnClickListener(v -> finish());
    }

    //open a calendar dialog so the user can select a workout date
    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    selectedDate.set(year, month, day);
                    updateDateLabel();
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    //format the selected date and display it on the screen
    private void updateDateLabel() {
        SimpleDateFormat displayFormat = new SimpleDateFormat(
                "MMMM d, yyyy",
                Locale.US
        );

        selectedDateLabel.setText(
                displayFormat.format(selectedDate.getTime())
        );
    }

    private void saveWorkout() {
        //check that the user is logged in before saving
        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            Toast.makeText(
                    this,
                    "Please log in before saving a workout.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        Object selectedExercise = exerciseSpinner.getSelectedItem();

        String exercise = selectedExercise == null
                ? ""
                : selectedExercise.toString().trim();

        if (exercise.isEmpty()
                || exercise.equalsIgnoreCase("Select an exercise")) {
            saveStatusLabel.setText("Please select an exercise.");
            return;
        }

        String setsText = setsInput.getText().toString().trim();
        String repsText = repsInput.getText().toString().trim();
        String weightText = weightInput.getText().toString().trim();
        String notes = notesInput.getText().toString().trim();

        int sets;
        int reps;
        double weight;

        try {
            sets = Integer.parseInt(setsText);

            if (sets <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            setsInput.setError("Enter a positive whole number");
            setsInput.requestFocus();
            return;
        }

        try {
            reps = Integer.parseInt(repsText);

            if (reps <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            repsInput.setError("Enter a positive whole number");
            repsInput.requestFocus();
            return;
        }

        try {
            weight = Double.parseDouble(weightText);

            if (weight < 0
                    || Double.isNaN(weight)
                    || Double.isInfinite(weight)) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            weightInput.setError(
                    "Enter a valid weight, or 0 for bodyweight only"
            );
            weightInput.requestFocus();
            return;
        }

        //this format sorts correctly by workout date
        SimpleDateFormat storageFormat = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
        );

        Map<String, Object> workout = new HashMap<>();

        workout.put(
                "date",
                storageFormat.format(selectedDate.getTime())
        );
        workout.put("exercise", exercise);
        workout.put("sets", sets);
        workout.put("reps", reps);
        workout.put("weight", weight);
        workout.put("notes", notes);
        workout.put("createdAt", FieldValue.serverTimestamp());

        saveWorkButton.setEnabled(false);
        saveStatusLabel.setText("Saving workout...");

        database.collection("users")
                .document(user.getUid())
                .collection("workouts")
                .add(workout)
                .addOnSuccessListener(this, documentReference -> {
                    saveWorkButton.setEnabled(true);
                    saveStatusLabel.setText("Workout saved!");

                    setsInput.setText("");
                    repsInput.setText("");
                    weightInput.setText("");
                    notesInput.setText("");
                })
                .addOnFailureListener(this, error -> {
                    saveWorkButton.setEnabled(true);
                    saveStatusLabel.setText(
                            "Save failed: " + error.getLocalizedMessage()
                    );
                });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putLong(
                "selected_date",
                selectedDate.getTimeInMillis()
        );

        super.onSaveInstanceState(outState);
    }
}