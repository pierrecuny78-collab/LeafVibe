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
    private LeafJournal() {}

    public static synchronized void add(Context context, String kind, String text, int score) {
        if (text == null || text.trim().isEmpty()) return;
        JSONArray items = read(context);
        JSONObject item = new JSONObject();
        try {
            item.put("id", System.currentTimeMillis());
            item.put("kind", kind);
            item.put("text", text.trim());
            item.put("score", score);
            item.put("date", new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date()));
            items.put(item);
        } catch (JSONException ignored) { return; }
        prefs(context).edit().putString(KEY, items.toString()).apply();
    }

    public static synchronized JSONArray read(Context context) {
        String raw = prefs(context).getString(KEY, "[]");
        try { return new JSONArray(raw); }
        catch (JSONException error) { return new JSONArray(); }
    }

    public static synchronized void clear(Context context) {
        prefs(context).edit().remove(KEY).apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }
}
