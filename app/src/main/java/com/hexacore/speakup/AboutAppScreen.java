package com.hexacore.speakup;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class AboutAppScreen extends AppCompatActivity {

    TextView termsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.about_app_screen);

        // Set status bar color
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.secondary_color));


        ImageView backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(view -> {
            Intent newIntent = new Intent(AboutAppScreen.this, SettingsScreen.class);
            startActivity(newIntent);
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        termsButton = findViewById(R.id.terms_button);
        termsButton.setOnClickListener(view -> {

            String termsText = "These are the Terms and Conditions.\n\n" +
                    "1. You agree to use SpeakUp in a safe and proper way.\n\n" +
                    "2. Do not share fake reports or harmful content.\n\n" +
                    "3. Your account may be limited if you break the rules.\n\n" +
                    "4. We collect basic data to improve the service.\n\n" +
                    "5. By using the app, you accept these terms.";

            new androidx.appcompat.app.AlertDialog.Builder(AboutAppScreen.this)
                    .setTitle("Terms & Conditions")
                    .setMessage(termsText)
                    .setPositiveButton("Close", (dialog, which) -> dialog.dismiss())
                    .setCancelable(true)
                    .show();
        });


        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {

                // Your custom back behavior here
                Intent intent = new Intent(AboutAppScreen.this, SettingsScreen.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                finish();
            }
        });
    }
}
