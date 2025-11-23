package com.hexacore.speakup;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class HelpSupportScreen extends AppCompatActivity {

    ImageView backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.help_support_screen);

        // Set status bar color
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.secondary_color));

        backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(view -> {
            Intent newIntent = new Intent(HelpSupportScreen.this, SettingsScreen.class);
            startActivity(newIntent);
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {

                // Your custom back behavior here
                Intent intent = new Intent(HelpSupportScreen.this, SettingsScreen.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                finish();
            }
        });
    }

}
