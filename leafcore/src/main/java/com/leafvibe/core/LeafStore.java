package com.leafvibe.core;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.Map;

/** Private, app-scoped local settings with bounded backup support. */
public final class LeafStore {
    private static final String PREFS = "leaf_local_data";
    private static final int MAX_VALUE_LENGTH = 20000;
    private LeafStore() {}

    public static void save(Context c, String key, String value) {
        if (key == null || !allowed(key) || value == null || value.length() > MAX_VALUE_LENGTH) return;
        prefs(c).edit().putString(key, value).apply();
    }

    public static String read(Context c, String key, String fallback) {
        if (key == null || !allowed(key)) return fallback;
        return prefs(c).getString(key, fallback);
    }

    /** Export only known Leaf feature namespaces; no Android/system preferences. */
    public static JSONObject export(Context c) {
        JSONObject result = new JSONObject();
        Map<String, ?> all = prefs(c).getAll();
        for (Map.Entry<String, ?> entry : all.entrySet()) {
            Object value = entry.getValue();
            if (!allowed(entry.getKey()) || !(value instanceof String)) continue;
            String text = (String) value;
            if (text.length() > MAX_VALUE_LENGTH) continue;
            try { result.put(entry.getKey(), text); }
            catch (JSONException ignored) { }
        }
        return result;
    }

    /** Import only app-owned namespaces, after the caller has asked the user to confirm. */
    public static int merge(Context c, JSONObject incoming) {
        if (incoming == null) return 0;
        SharedPreferences.Editor editor = prefs(c).edit();
        int merged = 0;
        java.util.Iterator<String> keys = incoming.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            Object value = incoming.opt(key);
            if (!allowed(key) || prefs(c).contains(key) || !(value instanceof String)) continue;
            String text = (String) value;
            if (text.length() > MAX_VALUE_LENGTH) continue;
            editor.putString(key, text);
            merged++;
        }
        if (merged > 0) editor.apply();
        return merged;
    }

    private static boolean allowed(String key) {
        return key != null && key.length() <= 100
            && (key.startsWith("soul_") || key.startsWith("pulse_") || key.startsWith("explore_") || key.startsWith("dream_"));
    }

    private static SharedPreferences prefs(Context c) {
        return LeafSecurePreferences.open(c, PREFS);
    }
}
