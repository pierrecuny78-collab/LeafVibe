package com.leafvibe.explore;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;
import com.leafvibe.core.LeafJournal;
import com.leafvibe.core.LeafNavigator;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private final int navy=Color.rgb(15,27,43), accent=0xFF263B63, panel=Color.rgb(31,52,69);
    private EditText editor;
    private SeekBar scale;
    private TextView scaleValue, history;
    private final String[] quick={"Découvrir un nouveau lieu","Apprendre quelque chose","Tester une activité","Faire une mini-mission","Préparer une aventure","Noter un souvenir"};
    private final String[] scores={"Très facile","Facile","Modéré","Stimulant","Audacieux"};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        buildScreen();
    }
    private void buildScreen() {
        ScrollView scroll=new ScrollView(this);
        LinearLayout page=new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22),dp(26),dp(22),dp(32));
        page.setBackgroundColor(navy);
        scroll.addView(page);

        TextView brand=text("LeafExplore",30,true,Color.WHITE);
        page.addView(brand);
        TextView subtitle=text("Discovery • Quest • Adventure • Journey",13,true,accent);
        subtitle.setPadding(0,dp(5),0,dp(18)); page.addView(subtitle);
        TextView intro=text("Transforme la curiosité en expériences. Découvre, lance une mission, prépare une sortie ou garde une trace.",16,false,Color.LTGRAY);
        intro.setPadding(0,0,0,dp(20)); page.addView(intro);

        TextView section=text("Un espace pour toi",21,true,Color.WHITE);
        page.addView(section);
        TextView quickTitle=text("Choisis un point de départ",14,true,Color.LTGRAY);
        quickTitle.setPadding(0,dp(12),0,dp(8)); page.addView(quickTitle);
        LinearLayout chips=new LinearLayout(this); chips.setOrientation(LinearLayout.VERTICAL);
        for(String choice:quick) {
            Button b=button(choice);
            b.setOnClickListener(v -> {
                String current=editor.getText().toString().trim();
                editor.setText(current.isEmpty()?choice:current+" • "+choice);
                editor.setSelection(editor.getText().length());
            });
            chips.addView(b,buttonParams());
        }
        page.addView(chips);

        TextView write=text("Mission / découverte",17,true,Color.WHITE);
        write.setPadding(0,dp(18),0,dp(8)); page.addView(write);
        editor=new EditText(this);
        editor.setHint("Quelle découverte ou expérience veux-tu tenter ?");
        editor.setHintTextColor(Color.GRAY);
        editor.setTextColor(Color.WHITE);
        editor.setTextSize(16);
        editor.setGravity(Gravity.TOP|Gravity.START);
        editor.setMinLines(3);
        editor.setPadding(dp(14),dp(12),dp(14),dp(12));
        editor.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        editor.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        page.addView(editor,new LinearLayout.LayoutParams(-1,-2));

        TextView ratingTitle=text("Niveau de défi",15,true,Color.WHITE);
        ratingTitle.setPadding(0,dp(18),0,dp(4)); page.addView(ratingTitle);
        scale=new SeekBar(this); scale.setMax(4); scale.setProgress(2);
        scale.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));
        scale.setThumbTintList(android.content.res.ColorStateList.valueOf(accent));
        page.addView(scale);
        scaleValue=text(scores[2],14,false,accent); page.addView(scaleValue);
        scale.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int p,boolean u){scaleValue.setText(scores[p]);}
            public void onStartTrackingTouch(SeekBar s){}
            public void onStopTrackingTouch(SeekBar s){}
        });

        Button save=button("Ajouter à mon parcours");
        save.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        save.setOnClickListener(v -> saveEntry());
        LinearLayout.LayoutParams saveLp=buttonParams(); saveLp.topMargin=dp(18); page.addView(save,saveLp);

        TextView prompt=text("Quel est le premier pas concret ?",15,true,Color.WHITE);
        prompt.setPadding(0,dp(22),0,dp(8)); page.addView(prompt);
        TextView privacy=text("Tes notes restent sur cet appareil. Rien n'est envoyé automatiquement.",12,false,Color.LTGRAY);
        page.addView(privacy);

        TextView linksTitle=text("Continuer avec un autre Leaf",18,true,Color.WHITE);
        linksTitle.setPadding(0,dp(24),0,dp(8)); page.addView(linksTitle);
        String[][] destinations={{"LeafSoul","com.leafvibe.soul"},{"LeafPulse","com.leafvibe.pulse"},{"LeafDream","com.leafvibe.dream"}};
        for(String[] destination:destinations){
            Button link=button("Ouvrir "+destination[0]);
            link.setOnClickListener(v -> LeafNavigator.open(this,destination[1],destination[0]));
            page.addView(link,buttonParams());
        }

        TextView historyTitle=text("Mon historique",21,true,Color.WHITE);
        historyTitle.setPadding(0,dp(24),0,dp(8)); page.addView(historyTitle);
        history=text("",14,false,Color.LTGRAY); page.addView(history);
        Button clear=button("Effacer mon historique");
        clear.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
            .setTitle("Effacer l'historique ?")
            .setMessage("Cette action supprimera les entrées enregistrées dans cette application.")
            .setNegativeButton("Annuler",null)
            .setPositiveButton("Effacer",(d,w)->{LeafJournal.clear(this);refreshHistory();})
            .show());
        page.addView(clear,buttonParams());
        setContentView(scroll);
        refreshHistory();
    }
    private void saveEntry() {
        String value=editor.getText().toString().trim();
        if(value.isEmpty()){editor.setError("Écris quelques mots avant d'enregistrer");return;}
        LeafJournal.add(this,"Mission / découverte",value,scale.getProgress()+1);
        editor.setText("");
        Toast.makeText(this,"Enregistré sur cet appareil",Toast.LENGTH_SHORT).show();
        refreshHistory();
    }
    private void refreshHistory() {
        JSONArray data=LeafJournal.read(this);
        StringBuilder out=new StringBuilder();
        for(int i=data.length()-1;i>=0;i--){
            JSONObject item=data.optJSONObject(i);
            if(item!=null) out.append("• ").append(item.optString("date")).append(" — ")
                .append(item.optString("text")).append("\n")
                .append("  ").append(scores[Math.max(0,Math.min(4,item.optInt("score",3)-1))]).append("\n\n");
        }
        history.setText(out.length()==0?"Tes premiers moments apparaîtront ici.":out.toString());
    }
    private TextView text(String value,int size,boolean bold,int color){
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
    }
    private Button button(String value){
        Button b=new Button(this);b.setText(value);b.setAllCaps(false);b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(panel));return b;
    }
    private LinearLayout.LayoutParams buttonParams(){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(4),0,dp(4));return p;
    }
    private int dp(int value){return (int)(value*getResources().getDisplayMetrics().density+0.5f);}
}