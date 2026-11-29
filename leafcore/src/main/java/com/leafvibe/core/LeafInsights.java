package com.leafvibe.core;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Small, offline summary derived only from the current app's private journal. */
public final class LeafInsights {
    private LeafInsights() {}
    public static String summary(Context context, JSONArray entries) {
        int total = entries == null ? 0 : entries.length();
        int recent = 0, scoreTotal = 0, scoreCount = 0;
        Calendar cutoff = Calendar.getInstance();
        cutoff.add(Calendar.DAY_OF_YEAR, -6);
        String firstDay = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cutoff.getTime());
        if (entries != null) {
            for (int i = 0; i < entries.length(); i++) {
                JSONObject item = entries.optJSONObject(i);
                if (item == null) continue;
                String date = item.optString("date", "");
                if (date.length() >= 10 && date.substring(0, 10).compareTo(firstDay) >= 0) recent++;
                int score = item.optInt("score", 0);
                if (score >= 1 && score <= 5) { scoreTotal += score; scoreCount++; }
            }
        }
        String average = scoreCount == 0 ? "—" :
            String.format(Locale.getDefault(), "%.1f/5", (double) scoreTotal / scoreCount);
        return "TON ESPACE\n" + total + " élément(s) conservé(s)   •   " + recent
            + " sur les 7 derniers jours\nMoyenne de tes évaluations : " + average
            + "\nDonnées privées, calculées sur cet appareil.";
    }
}
