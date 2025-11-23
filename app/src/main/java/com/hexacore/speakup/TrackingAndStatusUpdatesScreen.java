package com.hexacore.speakup;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TrackingAndStatusUpdatesScreen extends AppCompatActivity {

    LinearLayout trackingAndUpdatesButton;
    LinearLayout submitComplaintButton;
    LinearLayout accountSettingsButton;

    LinearLayout linearPendingItems;
    LinearLayout linearReviewedItems;
    LinearLayout linearResolvedItems;
    TextView tvEmptyPending;
    TextView tvEmptyReviewed;
    TextView tvEmptyResolved;

    FirebaseFirestore db;

    // Store all complaints in a list
    List<Map<String, Object>> complaintsList = new ArrayList<>();

    // All the user data from Preferences
    String userDocId;
    String userName;
    String userEmail;
    boolean isLoggedIn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tracking_updates_screen);

        // Set status bar color
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.my_background_color));

        trackingAndUpdatesButton = findViewById(R.id.tracking_and_updates_button);
        submitComplaintButton = findViewById(R.id.submit_complaint_button);
        accountSettingsButton = findViewById(R.id.account_settings_button);

        linearPendingItems = findViewById(R.id.linear_pending_items);
        linearReviewedItems = findViewById(R.id.linear_reviewed_items);
        linearResolvedItems = findViewById(R.id.linear_resolved_items);

        tvEmptyPending = findViewById(R.id.tv_empty_pending);
        tvEmptyReviewed = findViewById(R.id.tv_empty_reviewed);
        tvEmptyResolved = findViewById(R.id.tv_empty_resolved);

        db = FirebaseFirestore.getInstance();

        submitComplaintButton.setOnClickListener(view -> {
            startActivity(new Intent(this, SubmitFeedbackScreen.class));
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        });

        accountSettingsButton.setOnClickListener(view -> {
            startActivity(new Intent(this, SettingsScreen.class));
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        });

        loadDatabase();

        // Back press handler
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                new AlertDialog.Builder(TrackingAndStatusUpdatesScreen.this)
                        .setTitle("Exit App")
                        .setMessage("Do you want to exit the app?")
                        .setPositiveButton("Yes", (dialog, which) -> finishAffinity())
                        .setNegativeButton("No", null)
                        .setCancelable(true)
                        .show();
            }
        });
    }

    private void loadDatabase() {
        // Get user data from SharedPreferences
        PreferenceManager prefManager = PreferenceManager.getInstance(this);
        userDocId = prefManager.getString(PreferenceKeys.USER_DOC, "Not found");
        userName = prefManager.getString(PreferenceKeys.USER_NAME, "Not found");
        userEmail = prefManager.getString(PreferenceKeys.USER_EMAIL, "Not found");
        isLoggedIn = prefManager.getBoolean(PreferenceKeys.IS_LOGGED_IN, false);

        // Load complaints from Firestore
        if (!userDocId.equals("Not found")) {
            db.collection("speakupUsers")
                    .document(userDocId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            // Get the complaints map
                            Map<String, Object> complaintsMap = (Map<String, Object>) documentSnapshot.get("complaint");

                            if (complaintsMap != null && !complaintsMap.isEmpty()) {
                                // Clear the list first
                                complaintsList.clear();

                                // Loop through each complaint
                                for (Map.Entry<String, Object> entry : complaintsMap.entrySet()) {
                                    String complaintId = entry.getKey(); // e.g., "complaint_04141"
                                    Map<String, Object> complaintData = (Map<String, Object>) entry.getValue();

                                    // Add complaint ID to the data
                                    complaintData.put("complaint_id", complaintId);

                                    // Add to list
                                    complaintsList.add(complaintData);

                                    // Extract complaint details
                                    String category = (String) complaintData.get("category");
                                    String dateIssued = (String) complaintData.get("date_issued");
                                    String description = (String) complaintData.get("description");
                                    Boolean isUrgent = (Boolean) complaintData.get("isurgent");
                                    String subjectTitle = (String) complaintData.get("subject_title");
                                    String ticketNumber = (String) complaintData.get("ticket_number");
                                    String status = (String) complaintData.get("status");

                                    switch (status) {
                                        case "pending":
                                            // Add to UI (you can modify this based on status)
                                            addComplaintToPending(
                                                    ticketNumber != null ? ticketNumber : "N/A",
                                                    subjectTitle != null ? subjectTitle : "No title",
                                                    dateIssued != null ? dateIssued : "Unknown date",
                                                    "Pending" // You can add a status field in Firestore later
                                            );
                                            break;
                                        case "reviewed":
                                            // Add to UI (you can modify this based on status)
                                            addComplaintToReviewed(
                                                    ticketNumber != null ? ticketNumber : "N/A",
                                                    subjectTitle != null ? subjectTitle : "No title",
                                                    dateIssued != null ? dateIssued : "Unknown date",
                                                    "Reviewed" // You can add a status field in Firestore later
                                            );
                                            break;
                                        case "resolved":
                                            // Add to UI (you can modify this based on status)
                                            addComplaintToResolved(
                                                    ticketNumber != null ? ticketNumber : "N/A",
                                                    subjectTitle != null ? subjectTitle : "No title",
                                                    dateIssued != null ? dateIssued : "Unknown date",
                                                    "Resolved" // You can add a status field in Firestore later
                                            );
                                    }

                                    // Debug: Print complaint details
                                    System.out.println("Complaint ID: " + complaintId);
                                    System.out.println("Category: " + category);
                                    System.out.println("Date: " + dateIssued);
                                    System.out.println("Description: " + description);
                                    System.out.println("Is Urgent: " + isUrgent);
                                    System.out.println("Subject: " + subjectTitle);
                                    System.out.println("Ticket: " + ticketNumber);
                                    System.out.println("---");
                                }

                                // Show total complaints loaded
                                System.out.println("Total complaints loaded: " + complaintsList.size());

                            } else {
                                // No complaints found
                                System.out.println("No complaints found for this user");
                                tvEmptyPending.setVisibility(View.VISIBLE);
                            }
                        }
                    })
                    .addOnFailureListener(e -> {
                        System.out.println("Error loading complaints: " + e.getMessage());
                        new AlertDialog.Builder(this)
                                .setTitle("Error")
                                .setMessage("Failed to load complaints: " + e.getMessage())
                                .setPositiveButton("OK", null)
                                .show();
                    });
        } else {
            new AlertDialog.Builder(this)
                    .setTitle("Error")
                    .setMessage("User not logged in")
                    .setPositiveButton("OK", (dialog, which) -> {
                        // Redirect to login
                        startActivity(new Intent(this, LoginScreen.class));
                        finish();
                    })
                    .show();
        }
    }

    // UPDATED FUNCTION: Now with click → show full details in AlertDialog
    private void addComplaintToPending(String id, String title, String date, String status) {
        View itemView = LayoutInflater.from(this).inflate(R.layout.item_complaint, linearPendingItems, false);

        TextView tvId = itemView.findViewById(R.id.tv_id);
        TextView tvTitle = itemView.findViewById(R.id.tv_title);
        TextView tvDate = itemView.findViewById(R.id.tv_date);
        TextView tvStatus = itemView.findViewById(R.id.tv_status);

        tvId.setText(id);
        tvTitle.setText(title);
        tvDate.setText(date);
        tvStatus.setText(status.toUpperCase());

        // Set status color
        int bgColor;
        switch (status.toLowerCase()) {
            case "pending":
                bgColor = R.drawable.bg_status_pending;
                break;
            case "reviewed":
                bgColor = R.drawable.bg_status_reviewed;
                break;
            case "resolved":
                bgColor = R.drawable.bg_status_resolved;
                break;
            default:
                bgColor = R.drawable.bg_status_pending;
        }
        tvStatus.setBackgroundResource(bgColor);

        // MAKE THE WHOLE CARD CLICKABLE
        itemView.setOnClickListener(v -> {
            // Find the complaint in the list
            Map<String, Object> selectedComplaint = null;
            for (Map<String, Object> complaint : complaintsList) {
                if (id.equals(complaint.get("ticket_number"))) {
                    selectedComplaint = complaint;
                    break;
                }
            }

            if (selectedComplaint != null) {
                // Create custom dialog view
                View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_complaint_details, null);

                TextView dialogId = dialogView.findViewById(R.id.dialog_id);
                TextView dialogTitle = dialogView.findViewById(R.id.dialog_title);
                TextView dialogDescription = dialogView.findViewById(R.id.dialog_description);
                TextView dialogDate = dialogView.findViewById(R.id.dialog_date);
                TextView dialogStatus = dialogView.findViewById(R.id.dialog_status);

                dialogId.setText(id);
                dialogTitle.setText((String) selectedComplaint.get("subject_title"));
                dialogDescription.setText((String) selectedComplaint.get("description"));
                dialogDate.setText("Submitted on: " + selectedComplaint.get("date_issued"));
                dialogStatus.setText("Current Status: " + status.toUpperCase());

                // Set status color in dialog too
                dialogStatus.setBackgroundResource(bgColor);

                new AlertDialog.Builder(this)
                        .setTitle("Complaint Details")
                        .setView(dialogView)
                        .setPositiveButton("Close", null)
                        .setCancelable(true)
                        .show();
            }
        });

        linearPendingItems.addView(itemView);
        tvEmptyPending.setVisibility(View.GONE); // Hide empty message for THIS section only
    }

    private void addComplaintToReviewed(String id, String title, String date, String status) {
        View itemView = LayoutInflater.from(this).inflate(R.layout.item_complaint, linearReviewedItems, false);

        TextView tvId = itemView.findViewById(R.id.tv_id);
        TextView tvTitle = itemView.findViewById(R.id.tv_title);
        TextView tvDate = itemView.findViewById(R.id.tv_date);
        TextView tvStatus = itemView.findViewById(R.id.tv_status);

        tvId.setText(id);
        tvTitle.setText(title);
        tvDate.setText(date);
        tvStatus.setText(status.toUpperCase());

        // Set status color
        int bgColor;
        switch (status.toLowerCase()) {
            case "pending":
                bgColor = R.drawable.bg_status_pending;
                break;
            case "reviewed":
                bgColor = R.drawable.bg_status_reviewed;
                break;
            case "resolved":
                bgColor = R.drawable.bg_status_resolved;
                break;
            default:
                bgColor = R.drawable.bg_status_pending;
        }
        tvStatus.setBackgroundResource(bgColor);

        // MAKE THE WHOLE CARD CLICKABLE
        itemView.setOnClickListener(v -> {
            // Find the complaint in the list
            Map<String, Object> selectedComplaint = null;
            for (Map<String, Object> complaint : complaintsList) {
                if (id.equals(complaint.get("ticket_number"))) {
                    selectedComplaint = complaint;
                    break;
                }
            }

            if (selectedComplaint != null) {
                // Create custom dialog view
                View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_complaint_details, null);

                TextView dialogId = dialogView.findViewById(R.id.dialog_id);
                TextView dialogTitle = dialogView.findViewById(R.id.dialog_title);
                TextView dialogDescription = dialogView.findViewById(R.id.dialog_description);
                TextView dialogDate = dialogView.findViewById(R.id.dialog_date);
                TextView dialogStatus = dialogView.findViewById(R.id.dialog_status);

                dialogId.setText(id);
                dialogTitle.setText((String) selectedComplaint.get("subject_title"));
                dialogDescription.setText((String) selectedComplaint.get("description"));
                dialogDate.setText("Submitted on: " + selectedComplaint.get("date_issued"));
                dialogStatus.setText("Current Status: " + status.toUpperCase());

                // Set status color in dialog too
                dialogStatus.setBackgroundResource(bgColor);

                new AlertDialog.Builder(this)
                        .setTitle("Complaint Details")
                        .setView(dialogView)
                        .setPositiveButton("Close", null)
                        .setCancelable(true)
                        .show();
            }
        });

        linearReviewedItems.addView(itemView);
        tvEmptyReviewed.setVisibility(View.GONE); // Hide empty message for THIS section only
    }

    private void addComplaintToResolved(String id, String title, String date, String status) {
        View itemView = LayoutInflater.from(this).inflate(R.layout.item_complaint, linearResolvedItems, false);

        TextView tvId = itemView.findViewById(R.id.tv_id);
        TextView tvTitle = itemView.findViewById(R.id.tv_title);
        TextView tvDate = itemView.findViewById(R.id.tv_date);
        TextView tvStatus = itemView.findViewById(R.id.tv_status);

        tvId.setText(id);
        tvTitle.setText(title);
        tvDate.setText(date);
        tvStatus.setText(status.toUpperCase());

        // Set status color
        int bgColor;
        switch (status.toLowerCase()) {
            case "pending":
                bgColor = R.drawable.bg_status_pending;
                break;
            case "reviewed":
                bgColor = R.drawable.bg_status_reviewed;
                break;
            case "resolved":
                bgColor = R.drawable.bg_status_resolved;
                break;
            default:
                bgColor = R.drawable.bg_status_pending;
        }
        tvStatus.setBackgroundResource(bgColor);

        // MAKE THE WHOLE CARD CLICKABLE
        itemView.setOnClickListener(v -> {
            // Find the complaint in the list
            Map<String, Object> selectedComplaint = null;
            for (Map<String, Object> complaint : complaintsList) {
                if (id.equals(complaint.get("ticket_number"))) {
                    selectedComplaint = complaint;
                    break;
                }
            }

            if (selectedComplaint != null) {
                // Create custom dialog view
                View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_complaint_details, null);

                TextView dialogId = dialogView.findViewById(R.id.dialog_id);
                TextView dialogTitle = dialogView.findViewById(R.id.dialog_title);
                TextView dialogDescription = dialogView.findViewById(R.id.dialog_description);
                TextView dialogDate = dialogView.findViewById(R.id.dialog_date);
                TextView dialogStatus = dialogView.findViewById(R.id.dialog_status);

                dialogId.setText(id);
                dialogTitle.setText((String) selectedComplaint.get("subject_title"));
                dialogDescription.setText((String) selectedComplaint.get("description"));
                dialogDate.setText("Submitted on: " + selectedComplaint.get("date_issued"));
                dialogStatus.setText("Current Status: " + status.toUpperCase());

                // Set status color in dialog too
                dialogStatus.setBackgroundResource(bgColor);

                new AlertDialog.Builder(this)
                        .setTitle("Complaint Details")
                        .setView(dialogView)
                        .setPositiveButton("Close", null)
                        .setCancelable(true)
                        .show();
            }
        });

        linearResolvedItems.addView(itemView);
        tvEmptyResolved.setVisibility(View.GONE); // Hide empty message for THIS section only
    }

    // Helper method to get a specific complaint by ticket number
    public Map<String, Object> getComplaintByTicketNumber(String ticketNumber) {
        for (Map<String, Object> complaint : complaintsList) {
            if (ticketNumber.equals(complaint.get("ticket_number"))) {
                return complaint;
            }
        }
        return null;
    }

    // Helper method to get all complaints
    public List<Map<String, Object>> getAllComplaints() {
        return complaintsList;
    }
}