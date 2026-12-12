package com.leafvibe.explore;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;
import com.leafvibe.core.LeafJournal;
import com.leafvibe.core.LeafInsights;
import com.leafvibe.core.LeafStore;
import com.leafvibe.core.LeafHandoff;
import com.leafvibe.core.LeafNavigator;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private final int navy=Color.rgb(15,27,43), accent=0xFF263B63, panel=Color.rgb(31,52,69);
    private EditText editor;
    private SeekBar scale;
    private TextView scaleValue, history, dashboard;
    private String historyFilter = "";
    private final String[] quick={"Découvrir un nouveau lieu","Apprendre quelque chose","Tester une activité","Faire une mini-mission","Préparer une aventure","Noter un souvenir"};
    private final String[] scores={"Très facile","Facile","Modéré","Stimulant","Audacieux"};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        buildScreen();
        LeafHandoff.receive(this, getIntent(), editor);
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        LeafHandoff.receive(this, intent, editor);
    }

    private void buildScreen() {
        ScrollView scroll=new ScrollView(this);
        LinearLayout page=new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22),dp(26),dp(22),dp(32));
        page.setBackgroundColor(navy);
        scroll.addView(page);

        LinearLayout brandRow=new LinearLayout(this);
        brandRow.setGravity(Gravity.CENTER_VERTICAL);
        ImageView brandIcon=new ImageView(this);
        brandIcon.setImageResource(R.mipmap.ic_launcher);
        brandRow.addView(brandIcon,new LinearLayout.LayoutParams(dp(54),dp(54)));
        TextView brand=text("LeafExplore",28,true,Color.WHITE);
        LinearLayout.LayoutParams brandTextParams=new LinearLayout.LayoutParams(-2,-2);
        brandTextParams.leftMargin=dp(12);
        brandRow.addView(brand,brandTextParams);
        page.addView(brandRow);
        TextView subtitle=text("Discovery • Quest • Adventure • Journey",13,true,accent);
        subtitle.setPadding(0,dp(5),0,dp(18)); page.addView(subtitle);
        TextView intro=text("Transforme la curiosité en expériences. Découvre, lance une mission, prépare une sortie ou garde une trace.",16,false,Color.LTGRAY);
        intro.setPadding(0,0,0,dp(20)); page.addView(intro);
        dashboard=text("",14,true,Color.WHITE);
        dashboard.setPadding(dp(14),dp(14),dp(14),dp(14));
        dashboard.setBackgroundColor(panel);
        LinearLayout.LayoutParams dashboardParams=new LinearLayout.LayoutParams(-1,-2);
        dashboardParams.bottomMargin=dp(18);
        page.addView(dashboard,dashboardParams);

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
        addSignatureTools(page);

        Button dialogue=button("Ouvrir un dialogue guidé");
        dialogue.setOnClickListener(v -> {
            String[] topics={"Choisir une découverte","Préparer une sortie ou expérience","Sortir de ma zone de confort","Partager une découverte"};
            String[] prompts={"Ce qui m'intéresse en ce moment :\n\nUne chose que je ne connais pas :\n\nUne découverte accessible :\n\nQuand et comment l'essayer :\n\nCe que j'aimerais en retenir :","Lieu ou thème :\n\nBudget / temps disponible :\n\nCe que je veux découvrir :\n\nCe que je dois préparer :\n\nUne alternative si le plan change :","Une petite nouveauté à essayer :\n\nPourquoi cela m'attire :\n\nCe qui me rend hésitant :\n\nUne version facile et rassurante :\n\nMon retour après l'expérience :","Ce que j'ai découvert :\n\nCe qui m'a surpris :\n\nCe que je recommande :\n\nÀ qui j'aimerais le transmettre :\n\nUne question pour continuer l'échange :"};
            new android.app.AlertDialog.Builder(this).setTitle("Choisir le sujet de notre échange")
                .setItems(topics,(dialog,which)->{
                    String current=editor.getText().toString().trim();
                    String next=prompts[which];
                    editor.setText(current.isEmpty()?next:current+"\\n\\n— Dialogue guidé —\\n"+next);
                    editor.setSelection(editor.getText().length());
                    editor.requestFocus();
                }).show();
        });
        page.addView(dialogue,buttonParams());

        addQuestProgress(page);

        TextView privacy=text("Tes notes restent sur cet appareil. Rien n'est envoyé automatiquement.",12,false,Color.LTGRAY);
        page.addView(privacy);

        Button share=button("Partager un contenu avec un autre Leaf");
        share.setOnClickListener(v -> LeafHandoff.share(this, "LeafExplore", editor.getText().toString()));
        page.addView(share,buttonParams());
        Button exchanges=button("Consulter mes échanges Leaf");
        exchanges.setOnClickListener(v -> LeafHandoff.showHistory(this, editor));
        page.addView(exchanges,buttonParams());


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
        EditText searchBox=new EditText(this);
        searchBox.setSingleLine(true);
        searchBox.setTextColor(Color.WHITE);
        searchBox.setHintTextColor(Color.GRAY);
        searchBox.setHint("Rechercher dans mon historique…");
        searchBox.setPadding(dp(12),dp(8),dp(12),dp(8));
        searchBox.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        searchBox.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence value,int start,int count,int after) {}
            public void onTextChanged(CharSequence value,int start,int before,int count) {
                historyFilter=value==null?"":value.toString().trim().toLowerCase(java.util.Locale.getDefault());
                refreshHistory();
            }
            public void afterTextChanged(android.text.Editable value) {}
        });
        page.addView(searchBox,new LinearLayout.LayoutParams(-1,-2));
        history=text("",14,false,Color.LTGRAY); page.addView(history);
        Button manage=button("Modifier ou supprimer une entrée");
        manage.setOnClickListener(v -> manageEntries()); page.addView(manage,buttonParams());
        Button export=button("Exporter mes données (JSON)");
        export.setOnClickListener(v -> exportData()); page.addView(export,buttonParams());
        Button importButton=button("Importer des données (JSON)");
        importButton.setOnClickListener(v -> importData()); page.addView(importButton,buttonParams());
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
    private void addSignatureTools(LinearLayout page) {
        TextView title=text("Le générateur d'aventures",20,true,Color.WHITE);
        title.setPadding(0,dp(22),0,dp(8)); page.addView(title);
        Button quest=button("Générer une mini-quête");
        quest.setOnClickListener(v -> {
            String[] missions={"Trouve un détail insolite dans ton quartier et photographie-le.","Découvre un lieu où tu n'es jamais entré.","Apprends trois faits sur un sujet inconnu.","Fais une promenade en choisissant un chemin différent.","Demande à quelqu'un une recommandation de découverte.","Crée une mini-aventure avec trois étapes autour de toi."};
            String mission=missions[new java.util.Random().nextInt(missions.length)];
            editor.setText("Ma mini-quête : "+mission+"\n\nÉtape 1 :\nÉtape 2 :\nÉtape 3 :\nMon souvenir :");
            editor.setSelection(editor.getText().length());
        });
        page.addView(quest,buttonParams());
        Button themed=button("Choisir le genre de ma prochaine mission");
        themed.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
            .setTitle("Quelle aventure te tente ?")
            .setItems(new String[]{"Curiosité","Créativité","Mouvement doux","Apprentissage","Lien humain","Observation"},(d,which)->{
                String[][] missions={
                    {"Repère trois détails que tu n'avais jamais remarqués autour de toi.","Trouve une question sur un lieu près de chez toi."},
                    {"Imagine une histoire à partir d'un objet ordinaire.","Crée quelque chose avec ce que tu as déjà sous la main."},
                    {"Pars marcher quelques minutes si tu en as envie.","Change de trajet ou découvre un nouvel endroit accessible."},
                    {"Apprends cinq mots ou trois faits sur un sujet inconnu.","Regarde un tutoriel court et teste une idée."},
                    {"Demande une recommandation à quelqu'un.","Envoie un message attentionné à une personne."},
                    {"Observe les formes et couleurs autour de toi.","Trouve un détail insolite et garde-en une trace."}
                };
                String mission=missions[which][new java.util.Random().nextInt(missions[which].length)];
                editor.setText("Ma mission • "+new String[]{"Curiosité","Créativité","Mouvement doux","Apprentissage","Lien humain","Observation"}[which]+"\n\n"+mission+"\n\nMon premier pas :\n\nCe que j'ai découvert :\n");
                editor.setSelection(editor.getText().length());
            }).show());
        page.addView(themed,buttonParams());
        Button checklist=button("Préparer une sortie ou une aventure");
        checklist.setOnClickListener(v -> {
            editor.setText("Ma destination / mon idée :\n\nÀ emporter :\n☐ Téléphone chargé\n☐ Eau\n☐ Clés\n☐ Ce dont j'ai besoin\n\nCe que j'aimerais découvrir :\n");
            editor.setSelection(editor.getText().length());
        });
        page.addView(checklist,buttonParams());
        Button custom=button("Créer ou modifier ma quête");
        custom.setOnClickListener(v -> {
            String defaults=LeafStore.read(this,"explore_quest_labels","Choisir ce que je veux découvrir\nRéaliser une première étape\nGarder une trace de mon expérience");
            EditText input=new EditText(this);
            input.setMinLines(4);
            input.setGravity(android.view.Gravity.TOP);
            input.setText(defaults);
            new android.app.AlertDialog.Builder(this).setTitle("Une étape par ligne (2 à 8)")
                .setMessage("Écris des étapes simples et réalisables. Tu pourras cocher leur progression ensuite.")
                .setView(input).setNegativeButton("Annuler",null)
                .setPositiveButton("Enregistrer",(d,w)->{
                    java.util.LinkedHashSet<String> cleaned=new java.util.LinkedHashSet<>();
                    for(String line:input.getText().toString().split("\\n")) {
                        String value=line.trim();
                        if(!value.isEmpty() && value.length()<=100 && cleaned.size()<8) cleaned.add(value);
                    }
                    if(cleaned.size()<2) {
                        Toast.makeText(this,"Il faut au moins deux étapes.",Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String draft=editor.getText().toString();
                    LeafStore.save(this,"explore_quest_labels",android.text.TextUtils.join("\n",cleaned));
                    LeafStore.save(this,"explore_quest_steps","{}");
                    buildScreen();
                    editor.setText(draft);
                    Toast.makeText(this,"Ta quête personnalisée est prête.",Toast.LENGTH_LONG).show();
                }).show();
        });
        page.addView(custom,buttonParams());
        Button timeQuest=button("Choisir une mission selon mon temps disponible");
        timeQuest.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
            .setTitle("Combien de temps as-tu envie d'y consacrer ?")
            .setItems(new String[]{"5 minutes • tout près","15 minutes • petite exploration","30 minutes • mini-aventure"},(dialog,which)->{
                String[] mission={
                    "Observe trois détails nouveaux autour de toi. Note celui qui t'intrigue le plus.",
                    "Découvre un sujet, un lieu ou une activité inconnue. Garde trois choses apprises.",
                    "Choisis une destination accessible ou un thème qui t'intéresse. Prépare trois étapes et note ton meilleur souvenir."
                };
                editor.setText("Ma mission ("+new String[]{"5","15","30"}[which]+" minutes)\n\n"+mission[which]+"\n\nMon premier pas :\n\nCe que j'ai découvert :\n\nCe que j'aimerais explorer ensuite :");
                editor.setSelection(editor.getText().length());
            }).show());
        page.addView(timeQuest,buttonParams());
        Button memory=button("Conserver le souvenir d'une découverte");
        memory.setOnClickListener(v -> {
            editor.setText("Mon carnet de découverte\\n\\nDate et lieu / sujet :\\n\\nCe qui a attiré mon attention :\\n\\nTrois choses nouvelles que j'ai remarquées :\\n1. \\n2. \\n3. \\n\\nMon moment préféré :\\n\\nCe que cette expérience m'a appris sur mes goûts :\\n\\nCe que j'aimerais explorer ensuite :");
            editor.setSelection(editor.getText().length());
        });
        page.addView(memory,buttonParams());


    }


    private void addQuestProgress(LinearLayout page) {
        TextView title=text("Mon tableau de progression",20,true,Color.WHITE);
        title.setPadding(0,dp(22),0,dp(6)); page.addView(title);
        TextView hint=text("Un parcours personnel de 2 à 8 étapes, conservé sur cet appareil.",13,false,Color.LTGRAY);
        page.addView(hint);
        String tasksRaw=LeafStore.read(this,"explore_quest_labels","Choisir ce que je veux découvrir\nRéaliser une première étape\nGarder une trace de mon expérience");
        java.util.ArrayList<String> tasks=new java.util.ArrayList<>();
        for(String line:tasksRaw.split("\\n")) {
            String clean=line.trim();
            if(!clean.isEmpty() && clean.length()<=100 && tasks.size()<8) tasks.add(clean);
        }
        if(tasks.size()<2) {
            tasks.clear();
            tasks.add("Choisir une découverte");
            tasks.add("Réaliser une étape");
        }
        String key="explore_quest_steps";
        org.json.JSONObject state;
        try { state=new org.json.JSONObject(LeafStore.read(this,key,"{}")); }
        catch(org.json.JSONException error) { state=new org.json.JSONObject(); }
        final org.json.JSONObject saved=state;
        final CheckBox[] boxes=new CheckBox[tasks.size()];
        TextView progress=text("",14,true,accent);
        for(int i=0;i<tasks.size();i++){
            final int index=i;
            CheckBox check=new CheckBox(this);
            check.setText(tasks.get(i)); check.setTextColor(Color.WHITE);
            check.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));
            check.setChecked(saved.optBoolean("step"+i,false));
            boxes[i]=check;
            check.setOnCheckedChangeListener((button,checked)->{
                try { saved.put("step"+index,checked); LeafStore.save(this,key,saved.toString()); }
                catch(org.json.JSONException ignored) { }
                updateQuestProgress(progress,boxes);
            });
            page.addView(check);
        }
        page.addView(progress);
        updateQuestProgress(progress,boxes);
        Button reset=button("Réinitialiser mon parcours");
        reset.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
            .setTitle("Recommencer ce parcours ?")
            .setMessage("Les étapes seront décochées.")
            .setNegativeButton("Annuler",null)
            .setPositiveButton("Recommencer",(d,w)->{
                for(CheckBox box:boxes) box.setChecked(false);
                LeafStore.save(this,key,"{}");
                updateQuestProgress(progress,boxes);
            }).show());
        page.addView(reset,buttonParams());
    }

    private void updateQuestProgress(TextView label, CheckBox[] boxes) {
        int done=0;
        for(CheckBox box:boxes) if(box!=null && box.isChecked()) done++;
        label.setText(done+" / "+boxes.length+" étapes terminées");
    }

    private void saveEntry() {
        String value=editor.getText().toString().trim();
        if(value.isEmpty()){editor.setError("Écris quelques mots avant d'enregistrer");return;}
        long savedId=LeafJournal.add(this,"Mission / découverte",value,scale.getProgress()+1);
        if(savedId<0){editor.setError("Impossible d'enregistrer : vérifie la longueur du texte (10 000 caractères maximum).");return;}
        editor.setText("");
        Toast.makeText(this,"Enregistré sur cet appareil",Toast.LENGTH_SHORT).show();
        refreshHistory();
    }
    private static final int REQUEST_EXPORT = 4101;
    private static final int REQUEST_IMPORT = 4102;

    private void exportData() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, "LeafExplore-backup.json");
        startActivityForResult(intent, REQUEST_EXPORT);
    }

    private void importData() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        startActivityForResult(intent, REQUEST_IMPORT);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        try {
            if (requestCode == REQUEST_EXPORT) {
                JSONArray entries = LeafJournal.read(this);
                JSONObject backup = new JSONObject();
                backup.put("app", "LeafExplore");
                backup.put("schemaVersion", 2);
                backup.put("localData", LeafStore.export(this));
                backup.put("entries", entries);
                try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                    if (out == null) throw new Exception("Impossible d'ouvrir le fichier de destination.");
                    out.write(backup.toString(2).getBytes(StandardCharsets.UTF_8));
                    out.flush();
                }
                Toast.makeText(this, "Export terminé : " + entries.length() + " entrée(s)", Toast.LENGTH_LONG).show();
            } else if (requestCode == REQUEST_IMPORT) {
                StringBuilder raw = new StringBuilder();
                try (InputStream in = getContentResolver().openInputStream(data.getData())) {
                    if (in == null) throw new Exception("Impossible de lire ce fichier.");
                    byte[] buffer = new byte[8192]; int count; int total = 0;
                    while ((count = in.read(buffer)) != -1) {
                        total += count;
                        if (total > 2 * 1024 * 1024) throw new Exception("Fichier trop volumineux (maximum 2 Mo).");
                        raw.append(new String(buffer, 0, count, StandardCharsets.UTF_8));
                    }
                }
                JSONObject backup = new JSONObject(raw.toString());
                int version = backup.optInt("schemaVersion", 0);
                if (version != 1 && version != 2) throw new Exception("Version de sauvegarde non prise en charge.");
                JSONArray entries = backup.optJSONArray("entries");
                if (entries == null) throw new Exception("Aucune liste d'entrées valide.");
                new android.app.AlertDialog.Builder(this)
                    .setTitle("Importer " + entries.length() + " entrée(s) ?")
                    .setMessage("Les entrées valides seront ajoutées. Les identifiants déjà présents seront ignorés. Rien ne sera remplacé.")
                    .setNegativeButton("Annuler", null)
                    .setPositiveButton("Importer", (dialog, which) -> {
                        int added = LeafJournal.merge(this, entries);
                        int settings = LeafStore.merge(this, backup.optJSONObject("localData"));
                        refreshHistory();
                        Toast.makeText(this, added + " entrée(s) et " + settings + " réglage(s) importé(s)", Toast.LENGTH_LONG).show();
                    }).show();
            }
        } catch (Exception error) {
            new android.app.AlertDialog.Builder(this).setTitle("Opération impossible")
                .setMessage(error.getMessage() == null ? "Le fichier n'a pas pu être traité." : error.getMessage())
                .setPositiveButton("OK", null).show();
        }
    }

    private void manageEntries() {
        JSONArray entries = LeafJournal.read(this);
        if (entries.length() == 0) {
            new android.app.AlertDialog.Builder(this).setMessage("Aucune entrée à gérer pour le moment.")
                .setPositiveButton("OK", null).show(); return;
        }
        String[] labels = new String[entries.length()];
        long[] ids = new long[entries.length()];
        for (int i = entries.length() - 1, j = 0; i >= 0; i--, j++) {
            JSONObject item = entries.optJSONObject(i);
            ids[j] = item == null ? -1L : item.optLong("id", -1L);
            String value = item == null ? "" : item.optString("text", "");
            labels[j] = value.length() > 55 ? value.substring(0, 52) + "…" : value;
        }
        new android.app.AlertDialog.Builder(this).setTitle("Choisir une entrée")
            .setItems(labels, (dialog, which) -> showEntryActions(ids[which]))
            .setNegativeButton("Fermer", null).show();
    }

    private void showEntryActions(long id) {
        JSONArray entries = LeafJournal.read(this);
        JSONObject selected = null;
        for (int i = 0; i < entries.length(); i++) {
            JSONObject item = entries.optJSONObject(i);
            if (item != null && item.optLong("id", -1L) == id) { selected = item; break; }
        }
        if (selected == null) { refreshHistory(); return; }
        final JSONObject entry = selected;
        new android.app.AlertDialog.Builder(this).setTitle("Gérer cette entrée")
            .setItems(new String[]{"Modifier le texte", "Partager vers un autre Leaf", "Supprimer"}, (dialog, which) -> {
                if (which == 0) {
                    EditText input = new EditText(this);
                    input.setText(entry.optString("text", ""));
                    input.setMinLines(3);
                    new android.app.AlertDialog.Builder(this).setTitle("Modifier")
                        .setView(input).setNegativeButton("Annuler", null)
                        .setPositiveButton("Enregistrer", (d, w) -> {
                            if (LeafJournal.update(this, id, input.getText().toString(), entry.optInt("score", 3))) {
                                refreshHistory(); Toast.makeText(this, "Entrée modifiée", Toast.LENGTH_SHORT).show();
                            } else input.setError("Le texte ne peut pas être vide");
                        }).show();
                } else if (which == 1) {
                    LeafHandoff.share(this, "LeafExplore", entry.optString("text", ""));
                } else {
                    new android.app.AlertDialog.Builder(this).setTitle("Supprimer cette entrée ?")
                        .setNegativeButton("Annuler", null)
                        .setPositiveButton("Supprimer", (d, w) -> {
                            LeafJournal.delete(this, id); refreshHistory();
                        }).show();
                }
            }).setNegativeButton("Annuler", null).show();
    }

    private void refreshHistory() {
        JSONArray data=LeafJournal.read(this);
        if (dashboard != null) dashboard.setText(LeafInsights.summary(this, data));
        StringBuilder out=new StringBuilder();
        int shown=0;
        for(int i=data.length()-1;i>=0;i--){
            JSONObject item=data.optJSONObject(i);
            if(item==null) continue;
            String kind=item.optString("kind","");
            String value=item.optString("text","");
            String searchable=(kind+" "+value+" "+item.optString("date","")).toLowerCase(java.util.Locale.getDefault());
            if(!historyFilter.isEmpty() && !searchable.contains(historyFilter)) continue;
            shown++;
            out.append("• ").append(item.optString("date")).append(" — ").append(kind).append("\n  ")
                .append(value).append("\n")
                .append("  ").append(scores[Math.max(0,Math.min(4,item.optInt("score",3)-1))]).append("\n\n");
        }
        history.setText(out.length()==0?(historyFilter.isEmpty()?"Tes premiers moments apparaîtront ici.":"Aucun résultat pour cette recherche.") : shown+" résultat(s)\n\n"+out.toString());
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