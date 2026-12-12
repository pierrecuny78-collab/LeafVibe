package com.leafvibe.core;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Offline, non-clinical activity summary derived only from this app's private journal.
 * Counts describe note-taking frequency; they are not measures of health or progress.
 */
public final class LeafInsights {
    private LeafInsights() {}

    public static String summary(Context context, JSONArray entries) {
        int total = entries == null ? 0 : entries.length();
        Calendar today = Calendar.getInstance();
        clearTime(today);
        Calendar currentStart = (Calendar) today.clone();
        currentStart.add(Calendar.DAY_OF_YEAR, -6);
        Calendar previousStart = (Calendar) currentStart.clone();
        previousStart.add(Calendar.DAY_OF_YEAR, -7);
        Calendar previousEnd = (Calendar) currentStart.clone();
        previousEnd.add(Calendar.MILLISECOND, -1);

        int recent = 0;
        int previous = 0;
        Date latest = null;
        SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US);
        parser.setLenient(false);

        if (entries != null) {
            for (int i = 0; i < entries.length(); i++) {
                JSONObject item = entries.optJSONObject(i);
                if (item == null) continue;
                Date date = parseDate(parser, item.optString("date", ""));
                if (date == null) continue;
                if (latest == null || date.after(latest)) latest = date;
                if (!date.before(currentStart.getTime()) && !date.after(today.getTime())) {
                    recent++;
                } else if (!date.before(previousStart.getTime()) && !date.after(previousEnd.getTime())) {
                    previous++;
                }
            }
        }

        String rhythm;
        if (recent > previous) {
            rhythm = "plus de notes que pendant les 7 jours précédents";
        } else if (recent < previous) {
            rhythm = "moins de notes que pendant les 7 jours précédents";
        } else {
            rhythm = "autant de notes que pendant les 7 jours précédents";
        }

        String last = latest == null ? "Aucune date exploitable"
            : new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(latest);

        return "TON ESPACE\n" + total + " élément(s) conservé(s)"
            + "\n" + recent + " note(s) sur les 7 derniers jours"
            + "\nTon rythme : " + rhythm
            + "\nDernière note : " + last
            + "\n\nCe résumé décrit uniquement ton activité de prise de notes. "
            + "Il ne mesure ni ta valeur, ni tes progrès, ni un état de santé."
            + "\nDonnées privées, calculées sur cet appareil.";
    }

    private static Date parseDate(SimpleDateFormat parser, String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return parser.parse(value);
        } catch (Exception ignored) {
            try {
                if (value.length() >= 10) {
                    return new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(value.substring(0, 10));
                }
            } catch (Exception ignoredAgain) { }
        }
        return null;
    }

    private static void clearTime(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }
}
