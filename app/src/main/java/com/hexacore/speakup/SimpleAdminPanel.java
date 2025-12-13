package com.hexacore.speakup;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import org.json.JSONObject;

import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SimpleAdminPanel extends AppCompatActivity {

    ImageView logoutButton;
    ImageView analyticsPage;
    Spinner filterStatus;
    Spinner filterUrgency;
    Button filterDateButton;
    Button clearFiltersButton;
    LinearLayout complaintsTableContainer;
    TextView tvEmptyComplaints;

    FirebaseFirestore db;
    List<Map<String, Object>> allComplaints = new ArrayList<>();
    List<Map<String, Object>> filteredComplaints = new ArrayList<>();

    String selectedStatus = "All Status";
    String selectedUrgency = "All Urgency";
    String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_panel_screen);

        // Set status bar color
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.secondary_color));

        logoutButton = findViewById(R.id.logout_button);
        filterStatus = findViewById(R.id.filter_status);
        filterUrgency = findViewById(R.id.filter_urgency);
        filterDateButton = findViewById(R.id.filter_date_button);
        clearFiltersButton = findViewById(R.id.clear_filters_button);
        complaintsTableContainer = findViewById(R.id.complaints_table_container);
        tvEmptyComplaints = findViewById(R.id.tv_empty_complaints);
        analyticsPage = findViewById(R.id.analytics_page);

        db = FirebaseFirestore.getInstance();

        // Logout button
        logoutButton.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        // Clear admin session and go to login
                        startActivity(new Intent(this, LoginScreen.class));
                        finish();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        // Status filter
        filterStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedStatus = parent.getItemAtPosition(position).toString();
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Urgency filter
        filterUrgency.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedUrgency = parent.getItemAtPosition(position).toString();
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Date filter
        filterDateButton.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        selectedDate = String.format("%02d-%02d-%d",
                                selectedMonth + 1, selectedDay, selectedYear);
                        filterDateButton.setText(selectedDate);
                        applyFilters();
                    }, year, month, day);
            datePickerDialog.show();
        });

        // Clear filters
        clearFiltersButton.setOnClickListener(v -> {
            filterStatus.setSelection(0);
            filterUrgency.setSelection(0);
            filterDateButton.setText("Date");
            selectedStatus = "All Status";
            selectedUrgency = "All Urgency";
            selectedDate = "";
            applyFilters();
        });

        analyticsPage.setOnClickListener(v -> {
            Intent intent = new Intent(SimpleAdminPanel.this, AnalyticsActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        });

        loadAllComplaints();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                new androidx.appcompat.app.AlertDialog.Builder(SimpleAdminPanel.this)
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

    private void loadAllComplaints() {
        complaintsTableContainer.removeAllViews();
        allComplaints.clear();

        db.collection("speakupUsers")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot userDoc : queryDocumentSnapshots) {
                        Map<String, Object> complaintsMap = (Map<String, Object>) userDoc.get("complaint");

                        if (complaintsMap != null && !complaintsMap.isEmpty()) {
                            // Get user profile settings
                            Map<String, Object> profileSettings = (Map<String, Object>) userDoc.get("profile_settings");
                            Boolean isAnonymous = false;
                            String userName = "Unknown User";

                            if (profileSettings != null) {
                                isAnonymous = (Boolean) profileSettings.get("set_anonymous");
                            }

                            // Get user credentials for name
                            Map<String, Object> userCredentials = (Map<String, Object>) userDoc.get("user_credentials");
                            if (userCredentials != null) {
                                String name = (String) userCredentials.get("name");
                                if (name != null && !name.isEmpty()) {
                                    userName = name;
                                }
                            }

                            for (Map.Entry<String, Object> entry : complaintsMap.entrySet()) {
                                Map<String, Object> complaint = (Map<String, Object>) entry.getValue();

                                // Add user info to complaint
                                complaint.put("user_id", userDoc.getId());
                                complaint.put("complaint_id", entry.getKey());

                                // Add user name (or Anonymous if they chose to be anonymous)
                                if (isAnonymous != null && isAnonymous) {
                                    complaint.put("user_name", "Anonymous");
                                } else {
                                    complaint.put("user_name", userName);
                                }

                                allComplaints.add(complaint);
                            }
                        }
                    }

                    // Apply initial filters (show all)
                    applyFilters();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error loading complaints: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void applyFilters() {
        filteredComplaints.clear();
        complaintsTableContainer.removeAllViews();

        for (Map<String, Object> complaint : allComplaints) {
            boolean matchesStatus = true;
            boolean matchesUrgency = true;
            boolean matchesDate = true;

            // Filter by status
            if (!selectedStatus.equals("All Status")) {
                String status = (String) complaint.get("status");
                matchesStatus = selectedStatus.equalsIgnoreCase(status);
            }

            // Filter by urgency
            if (!selectedUrgency.equals("All Urgency")) {
                Boolean isUrgent = (Boolean) complaint.get("is_urgent");
                if (selectedUrgency.equals("Urgent")) {
                    matchesUrgency = (isUrgent != null && isUrgent);
                } else {
                    matchesUrgency = (isUrgent == null || !isUrgent);
                }
            }

            // Filter by date
            if (!selectedDate.isEmpty()) {
                String dateIssued = (String) complaint.get("date_issued");
                matchesDate = selectedDate.equals(dateIssued);
            }

            // Add to filtered list if all filters match
            if (matchesStatus && matchesUrgency && matchesDate) {
                filteredComplaints.add(complaint);
            }
        }

        // Display filtered complaints
        if (filteredComplaints.isEmpty()) {
            tvEmptyComplaints.setVisibility(View.VISIBLE);
        } else {
            tvEmptyComplaints.setVisibility(View.GONE);
            for (Map<String, Object> complaint : filteredComplaints) {
                addComplaintRow(complaint);
            }
        }
    }

    private void addComplaintRow(Map<String, Object> complaint) {
        View rowView = LayoutInflater.from(this).inflate(
                R.layout.item_admin_complaint_row, complaintsTableContainer, false);

        TextView tvTicketNumber = rowView.findViewById(R.id.tv_ticket_number);
        TextView tvSubjectTitle = rowView.findViewById(R.id.tv_subject_title);
        TextView tvDescription = rowView.findViewById(R.id.tv_description);
        TextView tvStatus = rowView.findViewById(R.id.tv_status);

        String ticketNumber = (String) complaint.get("ticket_number");
        String subjectTitle = (String) complaint.get("subject_title");
        String description = (String) complaint.get("description");
        Boolean isUrgent = (Boolean) complaint.get("is_urgent");
        String status = (String) complaint.get("status");

        tvTicketNumber.setText(ticketNumber != null ? ticketNumber : "N/A");
        tvSubjectTitle.setText(subjectTitle != null ? subjectTitle : "No title");
        tvDescription.setText(description != null ? description : "No description");

        // Set status badge
        if (isUrgent != null && isUrgent) {
            tvStatus.setText("URGENT");
            tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
        } else {
            tvStatus.setText(status != null ? status.toUpperCase() : "PENDING");
            switch (status != null ? status.toLowerCase() : "pending") {
                case "pending":
                    tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
                    break;
                case "reviewed":
                    tvStatus.setBackgroundResource(R.drawable.bg_status_reviewed);
                    break;
                case "resolved":
                    tvStatus.setBackgroundResource(R.drawable.bg_status_resolved);
                    break;
                default:
                    tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
            }
        }

        // Click to view/edit complaint details
        rowView.setOnClickListener(v -> {
            showComplaintDetailsDialog(complaint);
        });

        complaintsTableContainer.addView(rowView);
    }

    private void showComplaintDetailsDialog(Map<String, Object> complaint) {
        // Create a dialog to show full details and allow admin actions
        View dialogView = LayoutInflater.from(this).inflate(
                R.layout.dialog_admin_complaint_details, null);

        // Populate dialog with complaint details
        TextView dialogTicket = dialogView.findViewById(R.id.dialog_ticket);
        TextView dialogTitle = dialogView.findViewById(R.id.dialog_title);
        TextView dialogCategory = dialogView.findViewById(R.id.dialog_category);
        TextView dialogDescription = dialogView.findViewById(R.id.dialog_description);
        TextView dialogDate = dialogView.findViewById(R.id.dialog_date);
        TextView dialogUrgent = dialogView.findViewById(R.id.dialog_urgent);
        TextView dialogUserName = dialogView.findViewById(R.id.dialog_user_name);
        Spinner statusSpinner = dialogView.findViewById(R.id.status_spinner);

// FIX: set default selection
        String currentStatus = (String) complaint.get("status");
        String[] statusArray = getResources().getStringArray(R.array.admin_status_options);

        int index = 0;
        for (int i = 0; i < statusArray.length; i++) {
            if (statusArray[i].equalsIgnoreCase(currentStatus)) {
                index = i;
                break;
            }
        }

        statusSpinner.setSelection(index);


        dialogTicket.setText((String) complaint.get("ticket_number"));
        dialogTitle.setText((String) complaint.get("subject_title"));
        dialogCategory.setText("Category: " + complaint.get("category"));
        dialogDescription.setText((String) complaint.get("description"));
        dialogDate.setText("Date: " + complaint.get("date_issued"));

        // Display user name or Anonymous
        String userName = (String) complaint.get("user_name");
        dialogUserName.setText("Submitted by: " + (userName != null ? userName : "Unknown"));

        Boolean isUrgent = (Boolean) complaint.get("is_urgent");
        dialogUrgent.setText(isUrgent != null && isUrgent ? "🚨 URGENT" : "Normal Priority");

        new AlertDialog.Builder(this)
                .setTitle("Complaint Details")
                .setView(dialogView)
                .setPositiveButton("Update Status", (dialog, which) -> {
                    String newStatus = statusSpinner.getSelectedItem().toString().toLowerCase();
                    updateComplaintStatus(complaint, newStatus);
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void updateComplaintStatus(Map<String, Object> complaint, String newStatus) {
        String userId = (String) complaint.get("user_id");
        String complaintId = (String) complaint.get("complaint_id");

        db.collection("speakupUsers")
                .document(userId)
                .update("complaint." + complaintId + ".status", newStatus)
                .addOnSuccessListener(aVoid -> {

                    // Notify admin locally
                    Toast.makeText(this, "Status updated to: " + newStatus,
                            Toast.LENGTH_SHORT).show();

                    // Reload complaints
                    loadAllComplaints();

                    // Fetch the user's FCM token
                    db.collection("speakupUsers").document(userId).get()
                            .addOnSuccessListener(docSnapshot -> {
                                if (docSnapshot.exists()) {
                                    Map<String, Object> userCredentials = (Map<String, Object>) docSnapshot.get("user_credentials");
                                    if (userCredentials != null) {
                                        String fcmToken = (String) userCredentials.get("fcm_token");
                                        if (fcmToken != null && !fcmToken.isEmpty()) {
                                            // Send notification
                                            FCMHelper.sendNotification(this, fcmToken,
                                                    "Complaint Status Updated",
                                                    "Your complaint '" + complaint.get("subject_title") + "' is now " + newStatus.toUpperCase());
                                        }
                                    }
                                }
                            })
                            .addOnFailureListener(e -> {
                                Log.e("FCM", "Failed to get user token: " + e.getMessage());
                            });

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to update: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void sendFCMNotification(String token, String title, String message) {
        new Thread(() -> {
            try {
                // 1. Load service account JSON
                FileInputStream serviceAccount = new FileInputStream("/assets/speakup-63d20-78cb3eaa9531.json");
                GoogleCredentials credentials = GoogleCredentials.fromStream(serviceAccount)
                        .createScoped(Collections.singletonList("https://www.googleapis.com/auth/firebase.messaging"));
                credentials.refreshIfExpired();
                String accessToken = credentials.getAccessToken().getTokenValue();

                // 2. Build JSON payload
                JSONObject json = new JSONObject();
                JSONObject messageJson = new JSONObject();
                messageJson.put("token", token);

                JSONObject notification = new JSONObject();
                notification.put("title", title);
                notification.put("body", message);

                messageJson.put("notification", notification);
                json.put("message", messageJson);

                // 3. Send HTTP request
                URL url = new URL("https://fcm.googleapis.com/v1/projects/speakup-63d20/messages:send");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Authorization", "Bearer " + accessToken);
                conn.setRequestProperty("Content-Type", "application/json; UTF-8");
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes("UTF-8"));
                os.close();

                int responseCode = conn.getResponseCode();
                Log.d("FCM", "Response Code : " + responseCode);
                conn.disconnect();

            } catch (Exception e) {
                Log.e("FCM", "Error sending FCM: " + e.getMessage());
            }
        }).start();
    }



}