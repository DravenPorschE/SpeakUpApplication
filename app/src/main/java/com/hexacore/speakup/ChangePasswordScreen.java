package com.hexacore.speakup;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.FirebaseFirestore;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class ChangePasswordScreen extends AppCompatActivity {

    ImageView backButton;

    String userPassword;
    Button updatePasswordButton;
    EditText currentPasswordInput;
    EditText newPasswordInput;
    EditText confirmNewPasswordInput;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.change_password_screen);

        // Set status bar color
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.secondary_color));

        db = FirebaseFirestore.getInstance();

        PreferenceManager prefManager = PreferenceManager.getInstance(this);
        userPassword = prefManager.getString(PreferenceKeys.USER_PASSWORD, "Not found");

        currentPasswordInput = findViewById(R.id.old_password);
        newPasswordInput = findViewById(R.id.new_password);
        confirmNewPasswordInput = findViewById(R.id.confirm_new_password);

        updatePasswordButton = findViewById(R.id.update_password_button);
        updatePasswordButton.setOnClickListener(view -> {
            if(newPasswordInput != null && confirmNewPasswordInput != null && currentPasswordInput != null) {
                if(newPasswordInput.getText().toString().equals(confirmNewPasswordInput.getText().toString())) {
                    if(newPasswordInput.getText().toString().length() >= 8) {
                        if(hashPassword(currentPasswordInput.getText().toString()).equals(userPassword)) {
                            updateUserPassword(newPasswordInput.getText().toString());
                        } else {
                            Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Password must be at least 8 characters long", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            }
        });

        backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(view -> {
            Intent newIntent = new Intent(ChangePasswordScreen.this, SettingsScreen.class);
            startActivity(newIntent);
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });


        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {

                // Your custom back behavior here
                Intent intent = new Intent(ChangePasswordScreen.this, SettingsScreen.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                finish();
            }
        });
    }

    private void updateUserPassword(String inputNewPassword) {
        PreferenceManager prefManager = PreferenceManager.getInstance(this);
        String userDoc = prefManager.getString(PreferenceKeys.USER_DOC, "Not found");

        String hashedPassword = hashPassword(inputNewPassword);

        db.collection("speakupUsers")
                .document(userDoc)
                .update("user_credentials.password", hashedPassword)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Password updated successfully", Toast.LENGTH_SHORT).show();
                        prefManager.saveString(PreferenceKeys.USER_PASSWORD, hashedPassword);

                        Intent newIntent = new Intent(ChangePasswordScreen.this, SettingsScreen.class);
                        startActivity(newIntent);
                        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                    } else {
                        Toast.makeText(this, "Failed to update password", Toast.LENGTH_SHORT).show();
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
