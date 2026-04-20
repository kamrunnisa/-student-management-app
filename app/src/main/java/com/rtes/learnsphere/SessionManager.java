package com.rtes.learnsphere;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREFS = "learnsphere_prefs";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_ROLE = "user_role";
    private static final String KEY_UID = "user_uid";
    private static final String KEY_SEMESTER = "user_semester";
    private static final String KEY_DEPARTMENT = "user_department";
    private final SharedPreferences prefs;

    public SessionManager(Context ctx) {
        this.prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void saveSession(String token, String role, String uid) {
        prefs.edit().putString(KEY_TOKEN, token).putString(KEY_ROLE, role).putString(KEY_UID, uid).apply();
    }

    public void saveSession(String token, String role, String uid, String semester, String department) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_ROLE, role)
                .putString(KEY_UID, uid)
                .putString(KEY_SEMESTER, semester)
                .putString(KEY_DEPARTMENT, department)
                .apply();
    }

    public String getToken() { return prefs.getString(KEY_TOKEN, null); }
    public String getRole() { return prefs.getString(KEY_ROLE, null); }
    public String getUid() { return prefs.getString(KEY_UID, null); }
    public String getSemester() { return prefs.getString(KEY_SEMESTER, null); }
    public String getDepartment() { return prefs.getString(KEY_DEPARTMENT, null); }

    public void clear() { prefs.edit().clear().apply(); }
}