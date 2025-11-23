package com.hexacore.speakup;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class LoginScreen extends AppCompatActivity {

    EditText email_input;
    EditText password_input;
    Button login_button;
    TextView signup_instead_label;
    ImageView togglePasswordVisibility;

    FirebaseFirestore db;

    private boolean passwordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_screen);

        // Set status bar color
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.my_background_color));

        db = FirebaseFirestore.getInstance();

        email_input = findViewById(R.id.email_input);
        password_input = findViewById(R.id.password_input);
        togglePasswordVisibility = findViewById(R.id.toggle_password_visibility);

        login_button = findViewById(R.id.login_button);

        signup_instead_label = findViewById(R.id.signup_instead_label);
        signup_instead_label.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent newIntent = new Intent(LoginScreen.this, SignupScreen.class);
                startActivity(newIntent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            }
        });

        togglePasswordVisibility.setOnClickListener(view -> {
            if(!passwordVisible) {
                // Show password as plain text
                password_input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                passwordVisible = true;
            } else {
                // Hide password (show dots)
                password_input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                passwordVisible = false;
            }
            // Move cursor to the end of the text
            password_input.setSelection(password_input.getText().length());
        });

        login_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkIfValid(email_input.getText().toString(), password_input.getText().toString());
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {

                // Your custom back behavior here
                Intent intent = new Intent(LoginScreen.this, MainActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                finish();
            }
        });
    }

    public void checkIfValid(String email, String password) {
        String hashedPassword = hashPassword(password);

        db.collection("speakupUsers")
                .whereEqualTo("user_credentials.email", email)
                .whereEqualTo("user_credentials.password", hashedPassword)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {

                        DocumentSnapshot userDoc = task.getResult().getDocuments().get(0);

                        // Extract user data
                        String userDocId = userDoc.getId();
                        String userName = userDoc.getString("user_credentials.name");
                        String userEmail = userDoc.getString("user_credentials.email");
                        String userPassword = userDoc.getString("user_credentials.password");
                        Boolean isAdmin = userDoc.getBoolean("user_credentials.isAdmin");

                        Boolean isAnonymous = userDoc.getBoolean("profile_settings.set_anonymous");
                        Boolean darkMode = userDoc.getBoolean("profile_settings.dark_mode");
                        Boolean notifications = userDoc.getBoolean("profile_settings.notifications_on");
                        Long profileIconId = userDoc.getLong("profile_settings.image_icon");

                        // Save to shared preferences
                        PreferenceManager prefManager = PreferenceManager.getInstance(LoginScreen.this);
                        prefManager.saveString(PreferenceKeys.USER_DOC, userDocId);
                        prefManager.saveString(PreferenceKeys.USER_NAME, userName != null ? userName : "User");
                        prefManager.saveString(PreferenceKeys.USER_EMAIL, userEmail != null ? userEmail : "");
                        prefManager.saveString(PreferenceKeys.USER_PASSWORD, userPassword != null ? userPassword : "");

                        prefManager.saveBoolean(PreferenceKeys.IS_ANONYMOUS, isAnonymous != null ? isAnonymous : false);
                        prefManager.saveInt(PreferenceKeys.PROFILE_ICON_ID, profileIconId != null ? profileIconId.intValue() : 1);
                        prefManager.saveBoolean(PreferenceKeys.DARK_MODE, darkMode != null ? darkMode : false);
                        prefManager.saveBoolean(PreferenceKeys.NOTIFICATIONS, notifications != null ? notifications : true);

                        prefManager.saveBoolean(PreferenceKeys.IS_LOGGED_IN, true);
                        prefManager.saveBoolean(PreferenceKeys.IS_ADMIN, isAdmin != null ? isAdmin : false);

                        Toast.makeText(LoginScreen.this, "Welcome back, " + userName + "!", Toast.LENGTH_SHORT).show();

                        // ================================
                        // ADMIN CHECK
                        // ================================
                        if (isAdmin != null && isAdmin) {
                            Intent adminIntent = new Intent(LoginScreen.this, SimpleAdminPanel.class);
                            startActivity(adminIntent);
                            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                            finish();
                            return;
                        }

                        // Normal user
                        Intent newIntent = new Intent(LoginScreen.this, TrackingAndStatusUpdatesScreen.class);
                        startActivity(newIntent);
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                        finish();

                    } else if (task.isSuccessful() && task.getResult().isEmpty()) {
                        Toast.makeText(LoginScreen.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(LoginScreen.this, "Login error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }



    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if(hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
