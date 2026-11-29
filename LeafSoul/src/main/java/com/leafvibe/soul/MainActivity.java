package com.leafvibe.soul;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.widget.*;
import com.leafvibe.core.LeafStore;

public class MainActivity extends Activity {
    private final String[] choices = {
            "Faire le point sur mon humeur",
            "Déposer mes pensées",
            "Identifier ce dont j’ai besoin",
            "Trouver une petite action apaisante"
    };
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        int navy = Color.rgb(15,27,43), green = Color.rgb(34,197,94);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(24, 34, 24, 24);
        page.setBackgroundColor(navy);
        TextView brand = new TextView(this);
        brand.setText("LeafSoul");
        brand.setTextColor(Color.WHITE);
        brand.setTextSize(30);
        brand.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        page.addView(brand);
        TextView sub = new TextView(this);
        sub.setText("Humeur • Émotions • Pensées");
        sub.setTextColor(Color.LTGRAY);
        sub.setTextSize(15);
        sub.setPadding(0,8,0,24);
        page.addView(sub);
        TextView intro = new TextView(this);
        intro.setText("Prendre un instant pour comprendre ce qui se passe en soi.");
        intro.setTextColor(Color.WHITE);
        intro.setTextSize(17);
        intro.setPadding(0,0,0,16);
        page.addView(intro);
        TextView prompt = new TextView(this);
        prompt.setText("Par où commencer ?");
        prompt.setTextColor(Color.WHITE);
        prompt.setTextSize(21);
        prompt.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        page.addView(prompt);
        for (String item : choices) {
            Button button = new Button(this);
            button.setText(item);
            button.setAllCaps(false);
            button.setTextColor(Color.WHITE);
            button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(31,52,69)));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
            lp.setMargins(0,10,0,0);
            page.addView(button,lp);
            button.setOnClickListener(v -> {
                LeafStore.save(this, "last_action", item);
                Toast.makeText(this, "Activité enregistrée : " + item, Toast.LENGTH_SHORT).show();
            });
        }
        TextView footer = new TextView(this);
        String last = LeafStore.read(this, "last_action", "");
        footer.setText(last.isEmpty() ? "Vos données restent sur cet appareil." : "Dernière activité : " + last);
        footer.setTextColor(green);
        footer.setPadding(0,22,0,0);
        page.addView(footer);
        setContentView(page);
    }
}
