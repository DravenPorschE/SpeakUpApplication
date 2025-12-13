package com.hexacore.speakup;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.messaging.FirebaseMessaging;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

public class SignupScreen extends AppCompatActivity {

    FirebaseFirestore db;
    EditText username_input;
    EditText email_input;
    EditText password_input;
    Button signup_button;
    TextView login_instead_label;
    EditText usernameInput;
    EditText emailInput;
    EditText passwordInput;
    ImageView togglePasswordVisibility;

    //Data
    Map<String, Object> userInfo;
    Map<String, Object> complaintInfo;
    Map<String, Object> profileSettings;
    Map<String, Object> user_credentials;

    private boolean passwordVisible = false;

    String FCM_TOKEN;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signup_screen);

        // Set status bar color
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.my_background_color));

        username_input = findViewById(R.id.username_input);
        email_input = findViewById(R.id.email_input);
        password_input = findViewById(R.id.password_input);
        signup_button = findViewById(R.id.signup_button);
        togglePasswordVisibility = findViewById(R.id.toggle_password_visibility);

        db = FirebaseFirestore.getInstance();

        userInfo = new HashMap<>();
        complaintInfo = new HashMap<>();
        profileSettings = new HashMap<>();
        user_credentials = new HashMap<>();

        login_instead_label = findViewById(R.id.login_instead_label);
        login_instead_label.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent newIntent = new Intent(SignupScreen.this, LoginScreen.class);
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

        signup_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(username_input.getText().toString().isEmpty() || email_input.getText().toString().isEmpty() || password_input.getText().toString().isEmpty()) {
                    Toast.makeText(SignupScreen.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                } else if(!email_input.getText().toString().contains("@")) {
                    Toast.makeText(SignupScreen.this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
                    email_input.setError("Please enter a valid email");
                } else {
                    checkEmailAndRegister(username_input.getText().toString(), email_input.getText().toString(), password_input.getText().toString());
                }
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {

                // Your custom back behavior here
                Intent intent = new Intent(SignupScreen.this, MainActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                finish();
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

    private void signUpAction(String name, String email, String password) {

        user_credentials.put("name", name);
        user_credentials.put("email", email);
        user_credentials.put("password", hashPassword(password));

        profileSettings.put("image_icon", 4);
        profileSettings.put("notifications_on", true);
        profileSettings.put("set_anonymous", false);
        profileSettings.put("dark_mode", false);

        complaintInfo = new HashMap<>();

        userInfo.put("user_credentials", user_credentials);
        userInfo.put("profile_settings", profileSettings);
        userInfo.put("complaint", complaintInfo);

        user_credentials.put("isAdmin", false);
        user_credentials.put("fcm_token", FCM_TOKEN);

        db.collection("speakupUsers")
                .add(userInfo)
                .addOnSuccessListener(documentReference -> {

                    String newUserDocId = documentReference.getId();

                    // Fetch the document we just created
                    db.collection("speakupUsers")
                            .document(newUserDocId)
                            .get()
                            .addOnSuccessListener(userDoc -> {

                                // Extract fields safely
                                String userName = userDoc.getString("user_credentials.name");
                                String userEmail = userDoc.getString("user_credentials.email");
                                String userPassword = userDoc.getString("user_credentials.password");
                                Boolean isAdmin = userDoc.getBoolean("user_credentials.isAdmin");

                                Boolean isAnonymous = userDoc.getBoolean("profile_settings.set_anonymous");
                                Boolean darkMode = userDoc.getBoolean("profile_settings.dark_mode");
                                Boolean notifications = userDoc.getBoolean("profile_settings.notifications_on");

                                Long profileIconId = userDoc.getLong("profile_settings.image_icon");

                                // Save to SharedPreferences
                                PreferenceManager prefManager = PreferenceManager.getInstance(SignupScreen.this);

                                prefManager.saveString(PreferenceKeys.USER_DOC, newUserDocId);
                                prefManager.saveString(PreferenceKeys.USER_NAME, userName != null ? userName : "User");
                                prefManager.saveString(PreferenceKeys.USER_EMAIL, userEmail != null ? userEmail : "");
                                prefManager.saveString(PreferenceKeys.USER_PASSWORD, userPassword != null ? userPassword : "");

                                prefManager.saveBoolean(PreferenceKeys.IS_ANONYMOUS, isAnonymous != null ? isAnonymous : false);
                                prefManager.saveBoolean(PreferenceKeys.DARK_MODE, darkMode != null ? darkMode : false);

                                prefManager.saveBoolean(PreferenceKeys.NOTIFICATIONS, notifications != null ? notifications : true);
                                prefManager.saveInt(PreferenceKeys.PROFILE_ICON_ID, profileIconId != null ? profileIconId.intValue() : 4);

                                prefManager.saveBoolean(PreferenceKeys.IS_LOGGED_IN, true);
                                prefManager.saveBoolean(PreferenceKeys.IS_ADMIN, isAdmin != null ? isAdmin : false);

                                Toast.makeText(SignupScreen.this, "Account created successfully!", Toast.LENGTH_SHORT).show();

                                // Navigate to main screen
                                Intent newIntent = new Intent(SignupScreen.this, TrackingAndStatusUpdatesScreen.class);
                                startActivity(newIntent);
                                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                                finish();
                            });
                })
                .addOnFailureListener(e -> {
                    Log.w("Signup", "Error adding document", e);
                    Toast.makeText(SignupScreen.this, "Failed to create account", Toast.LENGTH_SHORT).show();
                });
    }

    public void checkEmailAndRegister(String name, String email, String password) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // 1. Query the "speakupUsers" collection
        // We use Dot Notation "user_credentials.email" to look inside the map
        db.collection("speakupUsers")
                .whereEqualTo("user_credentials.email", email)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot snapshot = task.getResult();

                        // 2. Check if the snapshot is empty or not
                        if (snapshot != null && !snapshot.isEmpty()) {
                            // EMAIL EXISTS
                            Toast.makeText(this, "Email is already taken!", Toast.LENGTH_SHORT).show();
                            Log.d("Firestore", "Found " + snapshot.size() + " user(s) with this email.");
                            // You can access the user's data here if needed:
                            // DocumentSnapshot userDoc = snapshot.getDocuments().get(0);

                        } else {
                            // EMAIL DOES NOT EXIST (Safe to create user)
                            Toast.makeText(this, "Email is available. Creating user...", Toast.LENGTH_SHORT).show();

                            FirebaseMessaging.getInstance().getToken()
                                    .addOnCompleteListener(newTask -> {
                                        if (!newTask.isSuccessful()) {
                                            Log.w("FCM", "Fetching FCM registration token failed", newTask.getException());
                                            // Still proceed without token
                                            signUpAction(name, email, password);
                                            return;
                                        }

                                        // Get new FCM registration token
                                        String token = newTask.getResult();
                                        FCM_TOKEN = token;
                                        Log.d("FCM", "FCM Token: " + token);

                                        // Now call sign-up with the token available
                                        signUpAction(name, email, password);
                                    });


                            signUpAction(name, email, password);
                        }
                    } else {
                        // ERROR
                        Log.e("Firestore", "Error checking email", task.getException());
                    }
                });

    }
}
