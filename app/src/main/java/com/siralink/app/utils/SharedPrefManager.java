// utils/SharedPrefManager.java
package com.siralink.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefManager {
    private static final String PREF_NAME = "SiraLinkPref";
    private static final String KEY_TOKEN = "jwt_token";
    private static final String KEY_ROLE = "user_role";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_LANGUAGE = "app_language";

    private static SharedPrefManager instance;
    private final SharedPreferences pref;

    private SharedPrefManager(Context context) {
        pref = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SharedPrefManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefManager(context);
        }
        return instance;
    }

    public void saveAuthToken(String token) {
        pref.edit().putString(KEY_TOKEN, token).apply();
    }

    public String getAuthToken() {
        return pref.getString(KEY_TOKEN, null);
    }

    public void saveUserRole(String role) {
        pref.edit().putString(KEY_ROLE, role).apply();
    }

    public String getUserRole() {
        return pref.getString(KEY_ROLE, null);
    }

    public void saveUserId(int userId) {
        pref.edit().putInt(KEY_USER_ID, userId).apply();
    }

    public int getUserId() {
        return pref.getInt(KEY_USER_ID, -1);
    }

    public boolean isLoggedIn() {
        return getAuthToken() != null;
    }

    public void logout() {
        // Clear only session-specific data, preserve language
        SharedPreferences.Editor editor = pref.edit();
        editor.remove(KEY_TOKEN);
        editor.remove(KEY_ROLE);
        editor.remove(KEY_USER_ID);
        editor.apply();
    }

    public void saveLanguage(String language) {
        pref.edit().putString(KEY_LANGUAGE, language).apply();
    }

    public String getLanguage() {
        return pref.getString(KEY_LANGUAGE, null);
    }
}
