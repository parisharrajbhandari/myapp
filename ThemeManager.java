package com.example.runna;

import android.app.Activity;
import android.content.Context;

public class ThemeManager {

    public static void applyTheme(Context context) {
        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(context);
        boolean isDarkMode = prefsHelper.isDarkMode();

        applyTheme(context, isDarkMode);
    }

    public static void applyTheme(Context context, boolean isDarkMode) {
        // Material 3 handles dark mode automatically with DayNight theme
        // We just need to set the theme
        int themeResId = R.style.Theme_Runna;
        context.setTheme(themeResId);
    }

    public static void toggleTheme(Activity activity) {
        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(activity);
        boolean currentMode = prefsHelper.isDarkMode();
        prefsHelper.setDarkMode(!currentMode);

        // Restart activity to apply new theme
        activity.recreate();
    }

    public static boolean isDarkMode(Context context) {
        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(context);
        return prefsHelper.isDarkMode();
    }
}