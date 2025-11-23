package com.hexacore.speakup;

// PreferenceManager.java
import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {
    private static final String PREF_NAME = "UserPreferences";
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    private Context context;

    // Singleton instance
    private static PreferenceManager instance;

    private PreferenceManager(Context context) {
        this.context = context;
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public static synchronized PreferenceManager getInstance(Context context) {
        if (instance == null) {
            instance = new PreferenceManager(context.getApplicationContext());
        }
        return instance;
    }

    // Save String
    public void saveString(String key, String value) {
        editor.putString(key, value);
        editor.apply();
    }

    // Get String
    public String getString(String key, String defaultValue) {
        return sharedPreferences.getString(key, defaultValue);
    }

    // Save Boolean
    public void saveBoolean(String key, boolean value) {
        editor.putBoolean(key, value);
        editor.apply();
    }

    // Get Boolean
    public boolean getBoolean(String key, boolean defaultValue) {
        return sharedPreferences.getBoolean(key, defaultValue);
    }

    // Save Integer
    public void saveInt(String key, int value) {
        editor.putInt(key, value);
        editor.apply();
    }

    // Get Integer
    public int getInt(String key, int defaultValue) {
        return sharedPreferences.getInt(key, defaultValue);
    }

    // Clear all preferences
    public void clearAll() {
        editor.clear();
        editor.apply();
    }

    // Remove specific key
    public void remove(String key) {
        editor.remove(key);
        editor.apply();
    }

    // Check if key exists
    public boolean contains(String key) {
        return sharedPreferences.contains(key);
    }
}