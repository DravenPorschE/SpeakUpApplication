package com.hexacore.speakup;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class SubmitFeedbackScreen extends AppCompatActivity {

    LinearLayout trackingAndUpdatesButton;
    LinearLayout submitComplaintButton;
    LinearLayout accountSettingsButton;

    FirebaseFirestore db;
    Button submitComplaint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.submit_feedback_screen);

        // Set status bar color
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.my_background_color));

        trackingAndUpdatesButton = findViewById(R.id.tracking_and_updates_button);
        accountSettingsButton = findViewById(R.id.account_settings_button);
        submitComplaint = findViewById(R.id.submit_complaint);

        db = FirebaseFirestore.getInstance();

        trackingAndUpdatesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent newIntent = new Intent(SubmitFeedbackScreen.this, TrackingAndStatusUpdatesScreen.class);
                startActivity(newIntent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            }
        });

        accountSettingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent newIntent = new Intent(SubmitFeedbackScreen.this, SettingsScreen.class);
                startActivity(newIntent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            }
        });

        Spinner spinnerCategory = findViewById(R.id.spinner_category);

        // Optional: Listen when user selects something
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = parent.getItemAtPosition(position).toString();
                Toast.makeText(SubmitFeedbackScreen.this, "Selected: " + selected, Toast.LENGTH_SHORT).show();
                // Save it: selectedCategory = selected;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        submitComplaint.setOnClickListener(view -> {
            Toast.makeText(this, "Submitting complaint...", Toast.LENGTH_SHORT).show();
            submitComplaint();
        });

// To get the selected value anytime:
        String selectedCategory = spinnerCategory.getSelectedItem().toString();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                new androidx.appcompat.app.AlertDialog.Builder(SubmitFeedbackScreen.this)
                        .setTitle("Exit App")
                        .setMessage("Do you want to exit the app?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            // Exit the app
                            finishAffinity(); // closes all activities
                        })
                        .setNegativeButton("No", (dialog, which) -> {
                            dialog.dismiss(); // just close the dialog
                        })
                        .setCancelable(true)
                        .show();
            }
        });

    }
    private void submitComplaint() {
        PreferenceManager prefManager = PreferenceManager.getInstance(this);
        String userDocId = prefManager.getString(PreferenceKeys.USER_DOC, "Not found");

        EditText title = findViewById(R.id.subject_title);
        EditText description = findViewById(R.id.description_complaint);
        CheckBox urgent = findViewById(R.id.is_urgent);
        Spinner spinnerCategory = findViewById(R.id.spinner_category);

        String category = spinnerCategory.getSelectedItem().toString();
        String subject_title = title.getText().toString().trim();
        String description_complaint = description.getText().toString().trim();
        Boolean isUrgent = urgent.isChecked();

        // Validate inputs
        if(subject_title.isEmpty() || description_complaint.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if(category.equals("Select category") || category.isEmpty()) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if user is logged in
        if(userDocId.equals("Not found")) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginScreen.class));
            finish();
            return;
        }

        // Show loading message
        Toast.makeText(this, "Submitting complaint...", Toast.LENGTH_SHORT).show();

        // Generate date and ticket number
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd-yyyy", Locale.getDefault());
        String currentDate = sdf.format(new Date());

        Random random = new Random();
        int ticketNumber = random.nextInt(90000) + 10000;
        String complaintId = "complaint_" + ticketNumber;

        // Create complaint data
        Map<String, Object> complaint = new HashMap<>();
        complaint.put("category", category);
        complaint.put("subject_title", subject_title);
        complaint.put("description", description_complaint);
        complaint.put("is_urgent", isUrgent);
        complaint.put("status", "pending");
        complaint.put("date_issued", currentDate);
        complaint.put("ticket_number", "#" + ticketNumber);

        // Save to Firestore
        db.collection("speakupUsers")
                .document(userDocId)
                .update("complaint." + complaintId, complaint)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(SubmitFeedbackScreen.this,
                            "Complaint submitted successfully! Ticket: #" + ticketNumber,
                            Toast.LENGTH_LONG).show();

                    // Navigate back to tracking screen
                    Intent intent = new Intent(SubmitFeedbackScreen.this, TrackingAndStatusUpdatesScreen.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    // If update fails (complaint field doesn't exist yet), use set with merge
                    Map<String, Object> data = new HashMap<>();
                    Map<String, Object> complaintMap = new HashMap<>();
                    complaintMap.put(complaintId, complaint);
                    data.put("complaint", complaintMap);

                    db.collection("speakupUsers")
                            .document(userDocId)
                            .set(data, SetOptions.merge())
                            .addOnSuccessListener(aVoid2 -> {
                                Toast.makeText(SubmitFeedbackScreen.this,
                                        "Complaint submitted successfully! Ticket: #" + ticketNumber,
                                        Toast.LENGTH_LONG).show();

                                // Navigate back to tracking screen
                                Intent intent = new Intent(SubmitFeedbackScreen.this, TrackingAndStatusUpdatesScreen.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                startActivity(intent);
                                finish();
                            })
                            .addOnFailureListener(e2 -> {
                                Toast.makeText(SubmitFeedbackScreen.this,
                                        "Failed to submit: " + e2.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                });
    }
}
