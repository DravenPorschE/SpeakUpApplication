package com.hexacore.speakup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.messaging.FirebaseMessaging;

public class MainActivity extends AppCompatActivity {

    Button get_started_button;
    TextView text2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "default", "Default Channel", NotificationManager.IMPORTANCE_HIGH);
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }

        PreferenceManager prefManager = PreferenceManager.getInstance(this);
        boolean isLoggedIn = prefManager.getBoolean(PreferenceKeys.IS_LOGGED_IN, false);
        boolean isAdmin = prefManager.getBoolean(PreferenceKeys.IS_ADMIN, false);

        if (isLoggedIn) {

            if (isAdmin) {
                Intent intent = new Intent(MainActivity.this, SimpleAdminPanel.class);
                startActivity(intent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                finish();   // ← IMPORTANT
                return;
            }


            // User is already logged in, go straight to TrackingAndStatusUpdatesScreen
            Intent intent = new Intent(MainActivity.this, TrackingAndStatusUpdatesScreen.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return; // prevent loading the initial screen
        }

        setContentView(R.layout.initial_screen);

        // Set status bar color
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.my_background_color));

        get_started_button = findViewById(R.id.get_started_button);
        get_started_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SwitchActivity(SignupScreen.class);
            }
        });

        text2 = findViewById(R.id.text2);
        text2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SwitchActivity(LoginScreen.class);
            }
        });
    }

    public void SwitchActivity(Class activityName) {
        Intent intent = new Intent(MainActivity.this, activityName);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_up, R.anim.slide_out_up);
    }
}
