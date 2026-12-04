package com.example.workouttracker;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.text.format.DateFormat;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.Locale;

public class Workout_Tools extends AppCompatActivity {

    private TextToSpeech textToSpeech;
    private boolean speechReady = false;

    private EditText workoutReadInput;
    private TextView readerStatusLabel;
    private Button readWorkoutButton;

    private TextView reminderStatusLabel;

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

        Button backButton = findViewById(R.id.backButton);

        backButton.setOnClickListener(v -> finish());

        reminderStatusLabel = findViewById(R.id.reminderStatusLabel);
        Button setReminderButton = findViewById(R.id.setReminderButton);
        Button cancelReminderButton = findViewById(R.id.cancelReminderButton);

        NotificationHelper.createChannel(this);
        loadReminderStatus();

        setReminderButton.setOnClickListener(v -> chooseReminderTime());

        cancelReminderButton.setOnClickListener(v -> {
            ReminderScheduler.cancel(this);
            reminderStatusLabel.setText("No reminder scheduled");

            Toast.makeText(
                    this,
                    "Workout reminder canceled",
                    Toast.LENGTH_SHORT
            ).show();
        });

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

    private void chooseReminderTime() {

        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    200
            );

            Toast.makeText(
                    this,
                    "Allow notifications, then choose the reminder time again.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        Calendar now = Calendar.getInstance();

        TimePickerDialog picker = new TimePickerDialog(
                this,
                (view, hour, minute) -> {

                    long scheduledTime =
                            ReminderScheduler.schedule(
                                    this,
                                    hour,
                                    minute
                            );

                    Calendar scheduled = Calendar.getInstance();
                    scheduled.setTimeInMillis(scheduledTime);

                    reminderStatusLabel.setText(
                            "Reminder scheduled for around " +
                                    formatTime(
                                            scheduled.get(Calendar.HOUR_OF_DAY),
                                            scheduled.get(Calendar.MINUTE)
                                    )
                    );

                    Toast.makeText(
                            this,
                            "Workout reminder scheduled",
                            Toast.LENGTH_SHORT
                    ).show();
                },
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                DateFormat.is24HourFormat(this)
        );

        picker.show();
    }

    private void loadReminderStatus() {

        long savedTime =
                ReminderScheduler.getScheduledTime(this);

        if (savedTime > System.currentTimeMillis()) {

            Calendar scheduled = Calendar.getInstance();
            scheduled.setTimeInMillis(savedTime);

            reminderStatusLabel.setText(
                    "Reminder scheduled for around " +
                            formatTime(
                                    scheduled.get(Calendar.HOUR_OF_DAY),
                                    scheduled.get(Calendar.MINUTE)
                            )
            );

        } else {

            if (savedTime != 0) {
                ReminderScheduler.clearStoredTime(this);
            }

            reminderStatusLabel.setText(
                    "No reminder scheduled"
            );
        }
    }

    private String formatTime(int hour, int minute) {

        Calendar time = Calendar.getInstance();

        time.set(Calendar.HOUR_OF_DAY, hour);
        time.set(Calendar.MINUTE, minute);

        return DateFormat
                .getTimeFormat(this)
                .format(time.getTime());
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