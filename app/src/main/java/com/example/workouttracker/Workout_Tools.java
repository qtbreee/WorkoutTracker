package com.example.workouttracker;

import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class Workout_Tools extends AppCompatActivity {

    private TextToSpeech textToSpeech;
    private boolean speechReady = false;

    private EditText workoutReadInput;
    private TextView readerStatusLabel;
    private Button readWorkoutButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout_tools);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        workoutReadInput = findViewById(R.id.workoutReadInput);
        readerStatusLabel = findViewById(R.id.readerStatusLabel);
        readWorkoutButton = findViewById(R.id.readWorkoutButton);
        Button stopReadingButton = findViewById(R.id.stopReadingButton);

        readWorkoutButton.setEnabled(false);
        readerStatusLabel.setText("Preparing voice...");

        //prepare the phone's text-to-speech engine.
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = textToSpeech.setLanguage(Locale.US);

                speechReady =
                        result != TextToSpeech.LANG_MISSING_DATA
                                && result != TextToSpeech.LANG_NOT_SUPPORTED;

                readWorkoutButton.setEnabled(speechReady);

                readerStatusLabel.setText(
                        speechReady
                                ? "Ready to read"
                                : "English voice data is unavailable"
                );
            } else {
                readerStatusLabel.setText(
                        "Could not start text-to-speech"
                );
            }
        });

        //read the text entered by the user.
        readWorkoutButton.setOnClickListener(v -> {
            String workout =
                    workoutReadInput.getText().toString().trim();

            if (workout.isEmpty()) {
                workoutReadInput.setError(
                        "Enter a workout to read aloud"
                );
                workoutReadInput.requestFocus();
                return;
            }

            if (!speechReady) {
                readerStatusLabel.setText("Voice is not ready");
                return;
            }

            int result = textToSpeech.speak(
                    workout,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "workout_read"
            );

            readerStatusLabel.setText(
                    result == TextToSpeech.SUCCESS
                            ? "Workout sent to reader"
                            : "Could not read workout"
            );
        });

        //stop speaking.
        stopReadingButton.setOnClickListener(v -> {
            if (textToSpeech != null) {
                textToSpeech.stop();
            }

            readerStatusLabel.setText("Reading stopped");
        });
    }

    @Override
    protected void onStop() {
        if (textToSpeech != null) {
            textToSpeech.stop();
        }

        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.shutdown();
        }

        super.onDestroy();
    }
}