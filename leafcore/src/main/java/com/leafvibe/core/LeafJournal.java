package com.leafvibe.core;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class LeafJournal {
    private static final String FILE = "leaf_journal_v1";
    private static final String KEY = "entries";
    private static final int MAX_ENTRIES = 5000;
    private static final int MAX_TEXT_LENGTH = 10000;
    private LeafJournal() {}

    public static synchronized long add(Context context, String kind, String text, int score) {
        if (text == null || text.trim().isEmpty() || text.trim().length() > MAX_TEXT_LENGTH) return -1L;
        JSONArray items = read(context);
        while (items.length() >= MAX_ENTRIES) items.remove(0);
        long id = System.currentTimeMillis();
        while (contains(items, id)) id++;
        JSONObject item = new JSONObject();
        try {
            item.put("id", id);
            item.put("kind", kind == null ? "" : kind);
            item.put("text", text.trim());
            item.put("score", Math.max(1, Math.min(5, score)));
            item.put("date", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US).format(new Date()));
            items.put(item);
        } catch (JSONException ignored) { return -1L; }
        prefs(context).edit().putString(KEY, items.toString()).apply();
        return id;
    }

    public static synchronized JSONArray read(Context context) {
        String raw = prefs(context).getString(KEY, "[]");
        try { return new JSONArray(raw); }
        catch (JSONException error) { return new JSONArray(); }
    }

    public static synchronized boolean update(Context context, long id, String text, int score) {
        if (text == null || text.trim().isEmpty() || text.trim().length() > MAX_TEXT_LENGTH) return false;
        JSONArray items = read(context);
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item != null && item.optLong("id", -1L) == id) {
                try {
                    item.put("text", text.trim());
                    item.put("score", Math.max(1, Math.min(5, score)));
                    item.put("updatedAt", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US).format(new Date()));
                    prefs(context).edit().putString(KEY, items.toString()).apply();
                    return true;
                } catch (JSONException ignored) { return false; }
            }
        }
        return false;
    }

    public static synchronized boolean delete(Context context, long id) {
        JSONArray source = read(context), result = new JSONArray();
        boolean removed = false;
        for (int i = 0; i < source.length(); i++) {
            JSONObject item = source.optJSONObject(i);
            if (item != null && item.optLong("id", -1L) == id) { removed = true; continue; }
            if (item != null) result.put(item);
        }
        if (removed) prefs(context).edit().putString(KEY, result.toString()).apply();
        return removed;
    }

    public static synchronized int merge(Context context, JSONArray incoming) {
        JSONArray current = read(context);
        int added = 0;
        for (int i = 0; i < incoming.length() && current.length() < 5000; i++) {
            JSONObject item = incoming.optJSONObject(i);
            if (item == null) continue;
            String value = item.optString("text", "").trim();
            if (value.isEmpty() || value.length() > MAX_TEXT_LENGTH) continue;
            long id = item.optLong("id", System.currentTimeMillis() + i);
            if (contains(current, id)) continue;
            JSONObject clean = new JSONObject();
            try {
                clean.put("id", id);
                clean.put("kind", item.optString("kind", "Importé"));
                clean.put("text", value);
                clean.put("score", Math.max(1, Math.min(5, item.optInt("score", 3))));
                clean.put("date", item.optString("date", "Date inconnue"));
                current.put(clean);
                added++;
            } catch (JSONException ignored) { }
        }
        prefs(context).edit().putString(KEY, current.toString()).apply();
        return added;
    }

    public static synchronized void clear(Context context) {
        prefs(context).edit().remove(KEY).apply();
    }

    private static boolean contains(JSONArray items, long id) {
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item != null && item.optLong("id", -1L) == id) return true;
        }
        return false;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }
}
