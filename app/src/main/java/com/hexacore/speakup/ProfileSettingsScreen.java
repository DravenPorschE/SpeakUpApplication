package com.hexacore.speakup;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileSettingsScreen extends AppCompatActivity {

    ImageView backButton, profileIcon1, profileIcon2, profileIcon3, profileIcon4, profileIcon5, profileIcon6, profileIcon7, profileIcon8, profileIcon9;

    FirebaseFirestore db;
    Switch anonymousModeSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.profile_settings);

        // Set status bar color
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.secondary_color));

        anonymousModeSwitch = findViewById(R.id.anonymous_mode_switch);

        profileIcon1 = findViewById(R.id.profile_icon_1);
        profileIcon2 = findViewById(R.id.profile_icon_2);
        profileIcon3 = findViewById(R.id.profile_icon_3);
        profileIcon4 = findViewById(R.id.profile_icon_4);
        profileIcon5 = findViewById(R.id.profile_icon_5);
        profileIcon6 = findViewById(R.id.profile_icon_6);
        profileIcon7 = findViewById(R.id.profile_icon_7);
        profileIcon8 = findViewById(R.id.profile_icon_8);
        profileIcon9 = findViewById(R.id.profile_icon_9);

        profileIcon1.setOnClickListener(view -> {chooseProfile(1);});
        profileIcon2.setOnClickListener(view -> {chooseProfile(2);});
        profileIcon3.setOnClickListener(view -> {chooseProfile(3);});
        profileIcon4.setOnClickListener(view -> {chooseProfile(4);});
        profileIcon5.setOnClickListener(view -> {chooseProfile(5);});
        profileIcon6.setOnClickListener(view -> {chooseProfile(6);});
        profileIcon7.setOnClickListener(view -> {chooseProfile(7);});
        profileIcon8.setOnClickListener(view -> {chooseProfile(8);});
        profileIcon9.setOnClickListener(view -> {chooseProfile(9);});

        backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(view -> {
           Intent newIntent = new Intent(ProfileSettingsScreen.this, SettingsScreen.class);
           startActivity(newIntent);
           overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        db = FirebaseFirestore.getInstance();

        loadProfileSettings();

        anonymousModeSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    // Switch is ON
                    setAnonymousMode(true);
                } else {
                    // Switch is OFF
                    setAnonymousMode(false);
                }
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {

                // Your custom back behavior here
                Intent intent = new Intent(ProfileSettingsScreen.this, SettingsScreen.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                finish();
            }
        });
    }

    private void setAnonymousMode(boolean isAnonymous) {
        PreferenceManager prefManager = PreferenceManager.getInstance(this);
        String userDoc = prefManager.getString(PreferenceKeys.USER_DOC, "Not found");

        db.collection("speakupUsers")
                .document(userDoc)
                .update("profile_settings.set_anonymous", isAnonymous)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Anonymous Mode is now " + (isAnonymous ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void chooseProfile(int profileNumber) {
        PreferenceManager prefManager = PreferenceManager.getInstance(this);
        String userDocId = prefManager.getString(PreferenceKeys.USER_DOC, "Not found");

        new androidx.appcompat.app.AlertDialog.Builder(ProfileSettingsScreen.this)
                .setTitle("Choose Profile")
                .setMessage("Are you sure you want to choose this profile?")
                .setPositiveButton("Yes", (dialog, which) -> {

                    db.collection("speakupUsers")
                            .document(userDocId)
                            .update("profile_settings.image_icon", profileNumber)
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {

                                    // Save locally
                                    prefManager.saveInt(PreferenceKeys.PROFILE_ICON_ID, profileNumber);

                                    // Refresh UI
                                    loadProfileSettings();
                                }
                            });

                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();  // <-- THIS IS THE IMPORTANT PART
    }


    private void loadProfileSettings() {
        PreferenceManager prefManager = PreferenceManager.getInstance(this);
        String userDocId = prefManager.getString(PreferenceKeys.USER_DOC, "Not found");

        db.collection("speakupUsers")
                .document(userDocId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        DocumentSnapshot doc = task.getResult();

                        int profileIcon = doc.getLong("profile_settings.image_icon").intValue();

                        String name = doc.getString("user_credentials.name");
                        String email = doc.getString("user_credentials.email");

                        Boolean is_anonymous = doc.getBoolean("profile_settings.set_anonymous");

                        ImageView selectedProfileIcon = findViewById(R.id.selected_profile_icon);
                        TextView profileName = findViewById(R.id.profile_name);
                        TextView profileEmail = findViewById(R.id.profile_email);
                        Switch anonymousModeSwitch = findViewById(R.id.anonymous_mode_switch);

                        if (profileName != null) profileName.setText(name);
                        if (profileEmail != null) profileEmail.setText(email);
                        if(anonymousModeSwitch != null) anonymousModeSwitch.setChecked(is_anonymous);

                        switch (profileIcon) {
                            case 1: selectedProfileIcon.setImageResource(android.R.drawable.ic_menu_myplaces); break;
                            case 2: selectedProfileIcon.setImageResource(android.R.drawable.ic_menu_compass); break;
                            case 3: selectedProfileIcon.setImageResource(android.R.drawable.ic_menu_camera); break;
                            case 4: selectedProfileIcon.setImageResource(android.R.drawable.ic_menu_gallery); break;
                            case 5: selectedProfileIcon.setImageResource(android.R.drawable.ic_menu_preferences); break;
                            case 6: selectedProfileIcon.setImageResource(android.R.drawable.ic_menu_agenda); break;
                            case 7: selectedProfileIcon.setImageResource(android.R.drawable.ic_menu_send); break;
                            case 8: selectedProfileIcon.setImageResource(android.R.drawable.ic_menu_recent_history); break;
                            case 9: selectedProfileIcon.setImageResource(android.R.drawable.ic_menu_today); break;
                        }
                    }
                });
    }

}
