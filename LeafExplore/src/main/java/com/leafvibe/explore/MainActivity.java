package com.leafvibe.explore;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.widget.*;
import com.leafvibe.core.LeafStore;

public class MainActivity extends Activity {
    private final String[] choices = {"Découvrir quelque chose","Lancer une mini-mission","Préparer une aventure","Garder une trace de mon parcours"};
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        int navy=Color.rgb(15,27,43), green=Color.rgb(34,197,94);
        getWindow().setStatusBarColor(navy); getWindow().setNavigationBarColor(navy);
        LinearLayout page=new LinearLayout(this); page.setOrientation(1); page.setPadding(24,34,24,24); page.setBackgroundColor(navy);
        TextView brand=new TextView(this); brand.setText("LeafExplore"); brand.setTextColor(Color.WHITE); brand.setTextSize(30); brand.setTypeface(Typeface.DEFAULT,Typeface.BOLD); page.addView(brand);
        TextView sub=new TextView(this); sub.setText("Découverte • Défis • Aventures • Parcours"); sub.setTextColor(Color.LTGRAY); sub.setPadding(0,8,0,24); page.addView(sub);
        TextView intro=new TextView(this); intro.setText("Sortir de la routine par la curiosité et les expériences."); intro.setTextColor(Color.WHITE); intro.setTextSize(17); page.addView(intro);
        TextView prompt=new TextView(this); prompt.setText("Par où commencer ?"); prompt.setTextColor(Color.WHITE); prompt.setTextSize(21); prompt.setTypeface(Typeface.DEFAULT,Typeface.BOLD); prompt.setPadding(0,18,0,0); page.addView(prompt);
        for(String item:choices){ Button b=new Button(this); b.setText(item); b.setAllCaps(false); b.setTextColor(Color.WHITE); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(31,52,69))); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,10,0,0); page.addView(b,lp); b.setOnClickListener(v->{LeafStore.save(this,"last_action",item); Toast.makeText(this,"Activité enregistrée : "+item,Toast.LENGTH_SHORT).show();}); }
        TextView footer=new TextView(this); String last=LeafStore.read(this,"last_action",""); footer.setText(last.isEmpty()?"Vos données restent sur cet appareil.":"Dernière activité : "+last); footer.setTextColor(green); footer.setPadding(0,22,0,0); page.addView(footer);
        setContentView(page);
    }
}