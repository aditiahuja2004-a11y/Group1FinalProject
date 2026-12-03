package com.example.nutrilicious;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import org.json.JSONObject;
import org.json.JSONException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Preserves the original one-local-account design. */
final class AccountStore {
    static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    static final String[] PROFILE_FIELDS = {"name", "email", "height", "age", "gender", "goal", "workoutDay"};
    private static volatile String sessionUser;
    private static final String PROFILE = "profile_encrypted", HASH = "password_hash";
    private AccountStore() {}
    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE); }
    static boolean exists(Context c) { return prefs(c).contains(HASH) || prefs(c).contains("password"); }
    static String username() { return sessionUser; }
    static void signOut() { sessionUser = null; }
    static boolean requireSession(Activity activity) {
        if (sessionUser != null) return true;
        Intent intent = new Intent(activity, MainActivity2.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent); activity.finish(); return false;
    }
    static JSONObject profile(Context c) {
        String encrypted = prefs(c).getString(PROFILE, null);
        if (encrypted == null) throw new IllegalStateException("No encrypted profile");
        try { return new JSONObject(SecureData.decrypt(encrypted, PROFILE)); }
        catch (JSONException e) { throw new IllegalStateException("Invalid profile", e); }
    }
    static synchronized boolean login(Context c, String username, String password) {
        SharedPreferences p = prefs(c);
        String hash = p.getString(HASH, null);
        if (hash != null) {
            JSONObject data = profile(c);
            String saved = data.optString("username");
            if (!username.equals(saved) || !PasswordHasher.verify(password, hash)) return false;
            sessionUser = saved; return true;
        }
        // Migrate only after authenticating against the old local account.
        String legacy = p.getString("password", null);
        String saved = p.getString("username", p.getString("name", ""));
        if (saved.isEmpty() || legacy == null || !legacy.equals(password) ||
                !(username.equals(saved) || username.equals(p.getString("name", "")))) return false;
        JSONObject data = new JSONObject();
        try {
            data.put("username", saved);
            for (String field : PROFILE_FIELDS) data.put(field, p.getString(field, ""));
        } catch (JSONException e) { throw new IllegalStateException(e); }
        persist(p, data, PasswordHasher.hash(password));
        sessionUser = saved; return true;
    }
    static synchronized void register(Context c, JSONObject data, String hash) {
        if (exists(c)) throw new IllegalStateException("An account already exists");
        persist(prefs(c), data, hash); sessionUser = data.optString("username");
    }
    static synchronized void update(Context c, JSONObject data, String replacementHash) {
        if (sessionUser == null || !sessionUser.equals(data.optString("username"))) throw new IllegalStateException("Sign in required");
        String hash = replacementHash == null ? prefs(c).getString(HASH, null) : replacementHash;
        if (hash == null) throw new IllegalStateException("Missing password verifier");
        persist(prefs(c), data, hash);
    }
    private static void persist(SharedPreferences p, JSONObject data, String hash) {
        SharedPreferences.Editor editor = p.edit().putString(PROFILE, SecureData.encrypt(data.toString(), PROFILE)).putString(HASH, hash)
                .remove("password").remove("username");
        for (String field : PROFILE_FIELDS) editor.remove(field);
        if (!editor.commit()) throw new IllegalStateException("Account could not be saved");
    }
}
