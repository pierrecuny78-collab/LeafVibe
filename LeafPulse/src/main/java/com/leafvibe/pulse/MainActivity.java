package com.leafvibe.pulse;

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
    private final int navy=Color.rgb(15,27,43), accent=0xFF123D2B, panel=Color.rgb(31,52,69);
    private EditText editor;
    private SeekBar scale;
    private TextView scaleValue, history, dashboard;
    private String historyFilter = "";
    private final String[] quick={"Marcher 5 minutes","Boire un verre d'eau","M'étirer doucement","Mettre une musique","Ranger un petit espace","Prendre l'air"};
    private final String[] scores={"À plat","Faible","Moyenne","Bonne","Pleine"};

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
        TextView brand=text("LeafPulse",28,true,Color.WHITE);
        LinearLayout.LayoutParams brandTextParams=new LinearLayout.LayoutParams(-2,-2);
        brandTextParams.leftMargin=dp(12);
        brandRow.addView(brand,brandTextParams);
        page.addView(brandRow);
        TextView subtitle=text("LeafMotion + LeafAlive",13,true,accent);
        subtitle.setPadding(0,dp(5),0,dp(18)); page.addView(subtitle);
        TextView intro=text("Choisis un petit mouvement réaliste. Le but n'est pas la performance, mais de retrouver ton propre rythme.",16,false,Color.LTGRAY);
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

        TextView write=text("Action du jour",17,true,Color.WHITE);
        write.setPadding(0,dp(18),0,dp(8)); page.addView(write);
        editor=new EditText(this);
        editor.setHint("Quelle petite action veux-tu essayer ou noter ?");
        editor.setHintTextColor(Color.GRAY);
        editor.setTextColor(Color.WHITE);
        editor.setTextSize(16);
        editor.setGravity(Gravity.TOP|Gravity.START);
        editor.setMinLines(3);
        editor.setPadding(dp(14),dp(12),dp(14),dp(12));
        editor.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        editor.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        page.addView(editor,new LinearLayout.LayoutParams(-1,-2));

        TextView ratingTitle=text("Mon énergie maintenant",15,true,Color.WHITE);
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

        Button save=button("Enregistrer mon action");
        save.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        save.setOnClickListener(v -> saveEntry());
        LinearLayout.LayoutParams saveLp=buttonParams(); saveLp.topMargin=dp(18); page.addView(save,saveLp);

        TextView prompt=text("Quelle est la plus petite première étape ?",15,true,Color.WHITE);
        prompt.setPadding(0,dp(22),0,dp(8)); page.addView(prompt);
        addSignatureTools(page);

        Button dialogue=button("Ouvrir un dialogue guidé");
        dialogue.setOnClickListener(v -> {
            String[] topics={"Démarrer une action de 5 minutes","Débloquer ma procrastination","Construire une routine réaliste","Faire le point sur mon énergie"};
            String[] prompts={"L'action que je repousse :\n\nLa toute première étape :\n\nCe dont j'ai besoin :\n\nJe commence pendant 5 minutes à :\n\nAprès, je déciderai de la suite.","Ce qui me bloque :\n\nEst-ce trop flou, trop long ou inconfortable ?\n\nLa version la plus facile de cette tâche :\n\nMon premier geste maintenant :","Moment de la journée :\n\nHabitude minuscule :\n\nDéclencheur (après quoi ?) :\n\nVersion de secours les jours difficiles :\n\nComment je suivrai mes essais :","Mon énergie de 1 à 5 :\n\nCe qui me fatigue :\n\nCe qui me recharge :\n\nUne pause utile :\n\nUne action adaptée à mon énergie :"};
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

        addDailyRoutine(page);

        TextView privacy=text("Tes notes restent sur cet appareil. Rien n'est envoyé automatiquement.",12,false,Color.LTGRAY);
        page.addView(privacy);

        Button share=button("Partager un contenu avec un autre Leaf");
        share.setOnClickListener(v -> LeafHandoff.share(this, "LeafPulse", editor.getText().toString()));
        page.addView(share,buttonParams());
        Button exchanges=button("Consulter mes échanges Leaf");
        exchanges.setOnClickListener(v -> LeafHandoff.showHistory(this, editor));
        page.addView(exchanges,buttonParams());


        TextView linksTitle=text("Continuer avec un autre Leaf",18,true,Color.WHITE);
        linksTitle.setPadding(0,dp(24),0,dp(8)); page.addView(linksTitle);
        String[][] destinations={{"LeafSoul","com.leafvibe.soul"},{"LeafDream","com.leafvibe.dream"},{"LeafExplore","com.leafvibe.explore"}};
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
        TextView title=text("Passer à l'action, à mon rythme",20,true,Color.WHITE);
        title.setPadding(0,dp(22),0,dp(8)); page.addView(title);
        Button random=button("Trouver une micro-action adaptée à mon énergie");
        random.setOnClickListener(v -> {
            int level=scale==null?2:scale.getProgress();
            String[][] ideas={
                {"M'asseoir confortablement et relâcher les épaules","Boire quelques gorgées d'eau","Ouvrir la fenêtre et respirer tranquillement","Faire une pause sans écran pendant une minute"},
                {"Ranger un seul objet à portée de main","M'étirer doucement pendant trente secondes","Préparer ce dont j'aurai besoin ensuite","Marcher quelques pas à mon rythme"},
                {"Marcher cinq minutes et regarder autour de moi","Lancer une musique et bouger librement","Ranger une petite surface pendant trois minutes","Prendre l'air quelques instants"},
                {"Faire une courte marche de dix minutes","Avancer sur une tâche pendant cinq minutes","Préparer une activité qui me fait envie","Faire quelques mouvements ou étirements"},
                {"Commencer une tâche importante pendant dix minutes","Sortir marcher ou découvrir un nouvel endroit","Créer quelque chose pendant quelques minutes","Planifier une activité motivante et réaliste"}
            };
            String[] choices=ideas[Math.max(0,Math.min(4,level))];
            String idea=choices[new java.util.Random().nextInt(choices.length)];
            editor.setText(idea); editor.setSelection(editor.getText().length());
            Toast.makeText(this,"Suggestion selon ton énergie : "+idea,Toast.LENGTH_LONG).show();
        });
        page.addView(random,buttonParams());
        Button timer=button("Choisir la durée de ma pause");
        timer.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
            .setTitle("De combien de temps as-tu besoin ?")
            .setItems(new String[]{"1 minute • souffler","2 minutes • faire une coupure","5 minutes • décrocher un instant"},(d,which)->startPauseTimer(new int[]{1,2,5}[which]))
            .show());
        page.addView(timer,buttonParams());
        Button antiScroll=button("Sortir du défilement automatique");
        antiScroll.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
            .setTitle("Reprendre la main sur mon attention")
            .setMessage("1. Pose le téléphone hors de portée.\\n\\n2. Demande-toi ce que tu cherchais en l'ouvrant.\\n\\n3. Choisis une seule action de 2 minutes.\\n\\n4. Lance-la avant de reprendre ton téléphone.\\n\\nPas de culpabilité : tu peux recommencer autant de fois que nécessaire.")
            .setNegativeButton("Plus tard",null)
            .setPositiveButton("Choisir mon action",(d,w)->{
                String[] choices={"Ranger un objet","Boire un verre d'eau","Ouvrir mon document ou mon projet","Faire quelques pas","Écrire la prochaine petite étape"};
                new android.app.AlertDialog.Builder(this).setTitle("Ma première action")
                    .setItems(choices,(d2,which)->{
                        editor.setText("Je quitte le défilement pour 2 minutes.\\n\\nMon action : "+choices[which]+"\\n\\nAprès ces deux minutes, je décide librement de la suite.");
                        editor.setSelection(editor.getText().length());
                    }).show();
            }).show());
        page.addView(antiScroll,buttonParams());

    }


    private void startPauseTimer(int minutes) {
        final long duration=minutes*60000L;
        final TextView clock=text(String.format(java.util.Locale.getDefault(),"%02d:00",minutes),38,true,Color.WHITE);
        clock.setGravity(Gravity.CENTER);
        final android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this)
            .setTitle("Une pause pour toi").setView(clock)
            .setNegativeButton("Fermer",null).create();
        final android.os.CountDownTimer[] timerRef=new android.os.CountDownTimer[1];
        dialog.setOnShowListener(x -> {
            timerRef[0]=new android.os.CountDownTimer(duration,1000){
                public void onTick(long left){if(dialog.isShowing())clock.setText(String.format(java.util.Locale.getDefault(),"%02d:%02d",left/60000,(left/1000)%60));}
                public void onFinish(){if(dialog.isShowing())clock.setText("Tu as pris ce temps pour toi.");}
            }.start();
        });
        dialog.setOnDismissListener(x -> { if(timerRef[0]!=null) timerRef[0].cancel(); });
        dialog.show();
    }

    private void addDailyRoutine(LinearLayout page) {
        TextView title=text("Ma routine douce du jour",20,true,Color.WHITE);
        title.setPadding(0,dp(22),0,dp(6)); page.addView(title);
        TextView hint=text("Personnalise tes petites actions. Elles sont conservées sur cet appareil.",13,false,Color.LTGRAY);
        page.addView(hint);
        String tasksRaw=LeafStore.read(this,"pulse_custom_tasks","Boire de l'eau\nBouger quelques minutes\nFaire une vraie pause\nPrendre l'air\nPréparer demain");
        java.util.ArrayList<String> tasks=new java.util.ArrayList<>();
        for(String line:tasksRaw.split("\\n")) {
            String clean=line.trim();
            if(!clean.isEmpty() && clean.length()<=80 && !tasks.contains(clean) && tasks.size()<10) tasks.add(clean);
        }
        if(tasks.isEmpty()) tasks.add("Choisir une petite action");
        String day=new java.text.SimpleDateFormat("yyyyMMdd",java.util.Locale.US).format(new java.util.Date());
        String key="pulse_routine_"+day;
        org.json.JSONObject state;
        try { state=new org.json.JSONObject(LeafStore.read(this,key,"{}")); }
        catch(org.json.JSONException error) { state=new org.json.JSONObject(); }
        final org.json.JSONObject saved=state;
        final java.util.ArrayList<String> taskList=tasks;
        final LinearLayout list=new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        final TextView progress=text("",14,true,accent);
        final CheckBox[] boxes=new CheckBox[taskList.size()];
        for(int i=0;i<taskList.size();i++){
            final String task=taskList.get(i);
            final int index=i;
            CheckBox check=new CheckBox(this);
            check.setText(task); check.setTextColor(Color.WHITE);
            check.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));
            check.setChecked(saved.optBoolean(task,false));
            boxes[i]=check;
            check.setOnCheckedChangeListener((button,checked)->{
                try { saved.put(task,checked); LeafStore.save(this,key,saved.toString()); }
                catch(org.json.JSONException ignored) { }
                updateRoutineProgress(progress,boxes);
            });
            list.addView(check);
        }
        page.addView(list);
        page.addView(progress);
        updateRoutineProgress(progress,boxes);
        Button customize=button("Personnaliser mes actions");
        customize.setOnClickListener(v -> {
            EditText input=new EditText(this);
            input.setMinLines(5);
            input.setGravity(android.view.Gravity.TOP);
            input.setText(tasksRaw);
            new android.app.AlertDialog.Builder(this).setTitle("Une action par ligne (10 maximum)")
                .setMessage("Les cases cochées sont liées au nom de chaque action.")
                .setView(input).setNegativeButton("Annuler",null)
                .setPositiveButton("Enregistrer",(d,w)->{
                    String raw=input.getText().toString();
                    java.util.LinkedHashSet<String> cleaned=new java.util.LinkedHashSet<>();
                    for(String line:raw.split("\\n")) {
                        String value=line.trim();
                        if(!value.isEmpty() && value.length()<=80 && cleaned.size()<10) cleaned.add(value);
                    }
                    if(cleaned.isEmpty()) {
                        Toast.makeText(this,"Ajoute au moins une action.",Toast.LENGTH_SHORT).show();
                        return;
                    }
                    LeafStore.save(this,"pulse_custom_tasks",android.text.TextUtils.join("\n",cleaned));
                    String draft=editor.getText().toString();
                    buildScreen();
                    editor.setText(draft);
                    Toast.makeText(this,"Ta routine personnalisée est prête.",Toast.LENGTH_LONG).show();
                }).show();
        });
        page.addView(customize,buttonParams());
    }

    private void updateRoutineProgress(TextView label, CheckBox[] boxes) {
        int done=0;
        for(CheckBox box:boxes) if(box!=null && box.isChecked()) done++;
        label.setText(done+" / "+boxes.length+" actions cochées aujourd'hui");
    }

    private void saveEntry() {
        String value=editor.getText().toString().trim();
        if(value.isEmpty()){editor.setError("Écris quelques mots avant d'enregistrer");return;}
        long savedId=LeafJournal.add(this,"Action du jour",value,scale.getProgress()+1);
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
        intent.putExtra(Intent.EXTRA_TITLE, "LeafPulse-backup.json");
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
                backup.put("app", "LeafPulse");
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
                    LeafHandoff.share(this, "LeafPulse", entry.optString("text", ""));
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