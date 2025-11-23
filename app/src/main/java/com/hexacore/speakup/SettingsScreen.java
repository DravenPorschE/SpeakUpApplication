package com.hexacore.speakup;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class SettingsScreen extends AppCompatActivity {

    LinearLayout trackingAndUpdatesButton;
    LinearLayout submitComplaintButton;
    LinearLayout accountSettingsButton;
    LinearLayout profileSettings;
    LinearLayout changePassword;
    LinearLayout aboutApp;
    LinearLayout privacyPolicy;
    LinearLayout helpSupport;

    FirebaseFirestore db;

    int profileImageIcon;
    String name;
    String email;
    Boolean notifications;
    Boolean darkMode;

    Button logoutButton;
    Switch notificationSwitch;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings_screen);

        // Set status bar color
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.my_background_color));

        trackingAndUpdatesButton = findViewById(R.id.tracking_and_updates_button);
        submitComplaintButton = findViewById(R.id.submit_complaint_button);
        accountSettingsButton = findViewById(R.id.account_settings_button);

        profileSettings = findViewById(R.id.profile_settings);
        changePassword = findViewById(R.id.change_password);

        logoutButton = findViewById(R.id.logout_button);

        aboutApp = findViewById(R.id.about_app);
        privacyPolicy = findViewById(R.id.privacy_policy);
        helpSupport = findViewById(R.id.help_support);
        notificationSwitch = findViewById(R.id.notifications_switch);

        db = FirebaseFirestore.getInstance();

        trackingAndUpdatesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent newIntent = new Intent(SettingsScreen.this, TrackingAndStatusUpdatesScreen.class);
                startActivity(newIntent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            }
        });

        submitComplaintButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent newIntent = new Intent(SettingsScreen.this, SubmitFeedbackScreen.class);
                startActivity(newIntent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            }
        });

        profileSettings.setOnClickListener(view -> {
            Intent newIntent = new Intent(SettingsScreen.this, ProfileSettingsScreen.class);
            startActivity(newIntent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        changePassword.setOnClickListener(view -> {
            Intent newIntent = new Intent(SettingsScreen.this, ChangePasswordScreen.class);
            startActivity(newIntent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        aboutApp.setOnClickListener(view -> {
            Intent intent = new Intent(SettingsScreen.this, AboutAppScreen.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        privacyPolicy.setOnClickListener(view -> {
            Intent intent = new Intent(SettingsScreen.this, PrivacyPolicyScreen.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        helpSupport.setOnClickListener(view -> {
            Intent intent = new Intent(SettingsScreen.this, HelpSupportScreen.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        notificationSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    // Switch is ON
                    updateNotification(true);
                } else {
                    // Switch is OFF
                    updateNotification(false);
                }
            }
        });


        logoutButton.setOnClickListener(view -> {
            new androidx.appcompat.app.AlertDialog.Builder(SettingsScreen.this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        PreferenceManager prefManager = PreferenceManager.getInstance(SettingsScreen.this);
                        prefManager.clearAll();

                        Intent intent = new Intent(SettingsScreen.this, LoginScreen.class);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("No", (dialog, which) -> {
                        dialog.dismiss(); // just close the dialog
                    })
                    .setCancelable(true)
                    .show();
        });

        loadProfile();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                new androidx.appcompat.app.AlertDialog.Builder(SettingsScreen.this)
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

    private void updateNotification(boolean notification) {
        PreferenceManager prefManager = PreferenceManager.getInstance(this);
        String userDoc = prefManager.getString(PreferenceKeys.USER_DOC, "Not found");

        db.collection("speakupUsers")
                .document(userDoc)
                .update("profile_settings.notifications_on", notification)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Notifications is " + (notification ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
                    }
                });

    }

    private void loadProfile() {
        PreferenceManager prefManager = PreferenceManager.getInstance(this);
        String userDocId = prefManager.getString(PreferenceKeys.USER_DOC, "Not found");

        db.collection("speakupUsers")
                .document(userDocId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        // Get the document snapshot
                        DocumentSnapshot doc = task.getResult();

                        // Retrieve values safely
                        String name = doc.getString("user_credentials.name");
                        String email = doc.getString("user_credentials.email");

                        Boolean notifications = doc.getBoolean("profile_settings.notifications_on");
                        Boolean darkMode = doc.getBoolean("profile_settings.dark_mode");

                        Long iconLong = doc.getLong("profile_settings.image_icon");
                        int profileIcon = iconLong != null ? iconLong.intValue() : 0;

                        // Update UI
                        TextView profileName = findViewById(R.id.user_name);
                        TextView profileEmail = findViewById(R.id.user_email);
                        ImageView profileImage = findViewById(R.id.profile_image);
                        Switch switchNotifications = findViewById(R.id.notifications_switch);

                        if (profileName != null) profileName.setText(name);
                        if (profileEmail != null) profileEmail.setText(email);
                        if (switchNotifications != null && notifications != null)
                            switchNotifications.setChecked(notifications);

                        if (profileImage != null) {
                            switch (profileIcon) {
                                case 1: profileImage.setImageResource(android.R.drawable.ic_menu_myplaces); break;
                                case 2: profileImage.setImageResource(android.R.drawable.ic_menu_compass); break;
                                case 3: profileImage.setImageResource(android.R.drawable.ic_menu_camera); break;
                                case 4: profileImage.setImageResource(android.R.drawable.ic_menu_gallery); break;
                                case 5: profileImage.setImageResource(android.R.drawable.ic_menu_preferences); break;
                                case 6: profileImage.setImageResource(android.R.drawable.ic_menu_agenda); break;
                                case 7: profileImage.setImageResource(android.R.drawable.ic_menu_send); break;
                                case 8: profileImage.setImageResource(android.R.drawable.ic_menu_recent_history); break;
                                case 9: profileImage.setImageResource(android.R.drawable.ic_menu_today); break;
                            }
                        }
                    }
                });
    }

}
