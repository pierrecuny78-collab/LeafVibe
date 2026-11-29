package com.leafvibe.pulse;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.widget.*;
import com.leafvibe.core.LeafStore;

public class MainActivity extends Activity {
    private final String[] choices = {
            "Bouger quelques minutes",
            "Choisir une activité simple",
            "Faire une pause",
            "Noter mon niveau d’énergie"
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
        brand.setText("LeafPulse");
        brand.setTextColor(Color.WHITE);
        brand.setTextSize(30);
        brand.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        page.addView(brand);
        TextView sub = new TextView(this);
        sub.setText("Mouvement • Énergie • Quotidien");
        sub.setTextColor(Color.LTGRAY);
        sub.setTextSize(15);
        sub.setPadding(0,8,0,24);
        page.addView(sub);
        TextView intro = new TextView(this);
        intro.setText("Retrouver de l’élan à son propre rythme.");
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
