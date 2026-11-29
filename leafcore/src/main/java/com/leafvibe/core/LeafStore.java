package com.leafvibe.core;

import android.content.Context;
import android.content.SharedPreferences;

public final class LeafStore {
    private static final String PREFS = "leaf_local_data";
    private LeafStore() {}
    public static void save(Context c, String key, String value) {
        prefs(c).edit().putString(key, value).apply();
    }
    public static String read(Context c, String key, String fallback) {
        return prefs(c).getString(key, fallback);
    }
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
