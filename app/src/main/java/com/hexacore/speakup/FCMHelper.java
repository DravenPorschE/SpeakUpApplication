package com.hexacore.speakup;

import android.content.Context;
import android.util.Log;

import com.google.auth.oauth2.GoogleCredentials;
import org.json.JSONObject;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;

public class FCMHelper {

    private static final String FCM_URL = "https://fcm.googleapis.com/v1/projects/speakup-63d20/messages:send";

    public static void sendNotification(Context context, String token, String title, String body) {
        new Thread(() -> {
            try {
                // Load service account JSON from assets
                InputStream serviceAccount = context.getAssets().open("speakup-63d20-78cb3eaa9531.json");
                GoogleCredentials credentials = GoogleCredentials.fromStream(serviceAccount)
                        .createScoped(Collections.singletonList("https://www.googleapis.com/auth/firebase.messaging"));
                credentials.refreshIfExpired();
                String accessToken = credentials.getAccessToken().getTokenValue();

                // Build JSON payload
                JSONObject json = new JSONObject();
                JSONObject message = new JSONObject();
                JSONObject notification = new JSONObject();
                notification.put("title", title);
                notification.put("body", body);
                message.put("token", token);
                message.put("notification", notification);
                json.put("message", message);

                // Send HTTP POST request
                URL url = new URL(FCM_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Authorization", "Bearer " + accessToken);
                conn.setRequestProperty("Content-Type", "application/json; UTF-8");
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes("UTF-8"));
                os.close();

                int responseCode = conn.getResponseCode();
                Log.d("FCM", "Response code: " + responseCode);

                conn.disconnect();
            } catch (Exception e) {
                Log.e("FCM", "Error sending FCM: " + e.getMessage());
            }
        }).start();
    }
}
