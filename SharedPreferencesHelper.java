package com.example.runna;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;

public class SharedPreferencesHelper {

    private static final String PREFS_NAME = "RunnaPrefs";
    private static final String KEY_USER = "user";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_NOTIFICATIONS = "notifications";
    private static final String KEY_SOUND = "sound";
    private static final String KEY_HAPTIC = "haptic";
    private static final String KEY_AUTO_PLAY = "auto_play";
    private static final String KEY_COUNTDOWN = "countdown";
    private static final String KEY_VOICE = "voice";
    private static final String KEY_WEIGHT_UNIT = "weight_unit";
    private static final String KEY_DISTANCE_UNIT = "distance_unit";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private SharedPreferences prefs;
    private Gson gson;

    public SharedPreferencesHelper(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // User Management
    public void saveUser(User user) {
        String userJson = gson.toJson(user);
        prefs.edit().putString(KEY_USER, userJson).apply();
        setLoggedIn(true);
    }

    public User getUser() {
        String userJson = prefs.getString(KEY_USER, null);
        if (userJson != null) {
            return gson.fromJson(userJson, User.class);
        }
        return null;
    }

    public void clearUser() {
        prefs.edit().remove(KEY_USER).apply();
        setLoggedIn(false);
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    private void setLoggedIn(boolean loggedIn) {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, loggedIn).apply();
    }

    // Preferences Getters
    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    public boolean isNotificationsEnabled() {
        return prefs.getBoolean(KEY_NOTIFICATIONS, true);
    }

    public boolean isSoundEnabled() {
        return prefs.getBoolean(KEY_SOUND, true);
    }

    public boolean isHapticEnabled() {
        return prefs.getBoolean(KEY_HAPTIC, true);
    }

    public boolean isAutoPlayEnabled() {
        return prefs.getBoolean(KEY_AUTO_PLAY, true);
    }

    public boolean isCountdownEnabled() {
        return prefs.getBoolean(KEY_COUNTDOWN, true);
    }

    public boolean isVoiceGuidanceEnabled() {
        return prefs.getBoolean(KEY_VOICE, false);
    }

    public String getWeightUnit() {
        return prefs.getString(KEY_WEIGHT_UNIT, "kg");
    }

    public String getDistanceUnit() {
        return prefs.getString(KEY_DISTANCE_UNIT, "km");
    }

    // Preferences Setters
    public void setDarkMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }

    public void setNotifications(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply();
    }

    public void setSound(boolean enabled) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply();
    }

    public void setHaptic(boolean enabled) {
        prefs.edit().putBoolean(KEY_HAPTIC, enabled).apply();
    }

    public void setAutoPlay(boolean enabled) {
        prefs.edit().putBoolean(KEY_AUTO_PLAY, enabled).apply();
    }

    public void setCountdown(boolean enabled) {
        prefs.edit().putBoolean(KEY_COUNTDOWN, enabled).apply();
    }

    public void setVoiceGuidance(boolean enabled) {
        prefs.edit().putBoolean(KEY_VOICE, enabled).apply();
    }

    public void setWeightUnit(String unit) {
        prefs.edit().putString(KEY_WEIGHT_UNIT, unit).apply();
    }

    public void setDistanceUnit(String unit) {
        prefs.edit().putString(KEY_DISTANCE_UNIT, unit).apply();
    }

    // Clear all preferences (for logout)
    public void clearAll() {
        prefs.edit().clear().apply();
    }
}