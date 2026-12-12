package com.leafvibe.soul;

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
import com.leafvibe.core.LeafStore;
import com.leafvibe.core.LeafInsights;
import com.leafvibe.core.LeafHandoff;
import com.leafvibe.core.LeafNavigator;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private final int navy=Color.rgb(15,27,43), accent=0xFF173B4A, panel=Color.rgb(31,52,69);
    private EditText editor;
    private SeekBar scale;
    private TextView scaleValue, history, dashboard;
    private String historyFilter = "";
    private final String[] quick={"Joie","Calme","Tristesse","Stress","Colère","Fatigue"};
    private final String[] scores={"Très légère","Légère","Moyenne","Forte","Très forte"};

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
        TextView brand=text("LeafSoul",28,true,Color.WHITE);
        LinearLayout.LayoutParams brandTextParams=new LinearLayout.LayoutParams(-2,-2);
        brandTextParams.leftMargin=dp(12);
        brandRow.addView(brand,brandTextParams);
        page.addView(brandRow);
        TextView subtitle=text("LeafMood + LeafMind",13,true,accent);
        subtitle.setPadding(0,dp(5),0,dp(18)); page.addView(subtitle);
        TextView intro=text("Accueille ce que tu ressens, sans jugement. Tu peux noter une émotion, une pensée ou un besoin.",16,false,Color.LTGRAY);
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

        TextView write=text("Moment intérieur",17,true,Color.WHITE);
        write.setPadding(0,dp(18),0,dp(8)); page.addView(write);
        editor=new EditText(this);
        editor.setHint("Qu'est-ce qui se passe en moi ? Écris librement…");
        editor.setHintTextColor(Color.GRAY);
        editor.setTextColor(Color.WHITE);
        editor.setTextSize(16);
        editor.setGravity(Gravity.TOP|Gravity.START);
        editor.setMinLines(3);
        editor.setPadding(dp(14),dp(12),dp(14),dp(12));
        editor.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        editor.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        page.addView(editor,new LinearLayout.LayoutParams(-1,-2));

        TextView ratingTitle=text("Intensité ressentie",15,true,Color.WHITE);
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

        Button save=button("Enregistrer mon moment");
        save.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        save.setOnClickListener(v -> saveEntry());
        LinearLayout.LayoutParams saveLp=buttonParams(); saveLp.topMargin=dp(18); page.addView(save,saveLp);

        TextView prompt=text("Qu'est-ce qui pourrait m'aider maintenant ?",15,true,Color.WHITE);
        prompt.setPadding(0,dp(22),0,dp(8)); page.addView(prompt);
        addSignatureTools(page);

        Button dialogue=button("Ouvrir un dialogue guidé");
        dialogue.setOnClickListener(v -> {
            String[] topics={"Faire le point sur moi","Préparer une conversation difficile","Comprendre une habitude","Faire un bilan positif"};
            String[] prompts={"Ce que je ressens en ce moment :\n\nCe qui a déclenché cela :\n\nCe dont j'aurais besoin :\n\nUne petite chose que je peux faire pour moi :","Ce que j'aimerais dire :\n\nCe que je veux faire comprendre :\n\nCe que je ne veux pas :\n\nUne phrase pour commencer calmement :","Quand cela arrive :\n\nCe qui se passe juste avant :\n\nCe que j'en retire sur le moment :\n\nCe que cela me coûte ensuite :\n\nUne alternative à tester :","Un moment agréable :\n\nUne chose dont je peux être fier :\n\nUne difficulté traversée :\n\nCe que j'aimerais garder pour demain :"};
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


        TextView privacy=text("Tes notes restent sur cet appareil. Rien n'est envoyé automatiquement.",12,false,Color.LTGRAY);
        page.addView(privacy);

        Button share=button("Partager un contenu avec un autre Leaf");
        share.setOnClickListener(v -> LeafHandoff.share(this, "LeafSoul", editor.getText().toString()));
        page.addView(share,buttonParams());
        Button exchanges=button("Consulter mes échanges Leaf");
        exchanges.setOnClickListener(v -> LeafHandoff.showHistory(this, editor));
        page.addView(exchanges,buttonParams());


        TextView linksTitle=text("Continuer avec un autre Leaf",18,true,Color.WHITE);
        linksTitle.setPadding(0,dp(24),0,dp(8)); page.addView(linksTitle);
        String[][] destinations={{"LeafPulse","com.leafvibe.pulse"},{"LeafDream","com.leafvibe.dream"},{"LeafExplore","com.leafvibe.explore"}};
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
        TextView title=text("Retrouver mon équilibre",20,true,Color.WHITE);
        title.setPadding(0,dp(22),0,dp(8)); page.addView(title);
        Button pause=button("Pause guidée • 5 sens");
        pause.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
            .setTitle("Revenir doucement au présent")
            .setMessage("Prends ton temps, sans obligation.\n\n5 choses que tu vois.\n4 choses que tu peux toucher.\n3 sons que tu entends.\n2 odeurs que tu remarques.\n1 sensation dans ton corps.\n\nPuis demande-toi : de quoi ai-je besoin maintenant ?")
            .setPositiveButton("J'ai terminé", (d,w) -> {
                editor.setText("Après cette pause, je remarque que…");
                editor.setSelection(editor.getText().length());
            }).setNegativeButton("Plus tard",null).show());
        page.addView(pause,buttonParams());
        Button state=button("Trouver un autre état d'esprit");
        state.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
            .setTitle("De quoi aurais-tu besoin ?")
            .setItems(new String[]{"M'apaiser","Retrouver de l'élan","Exprimer ce que je ressens","Me changer les idées","Me sentir relié"},(d,w)->{
                String[] starts={"Je peux ralentir et respirer quelques instants.","Je peux commencer par une toute petite action.","Ce que je ressens mérite d'être entendu.","Je peux choisir une activité douce qui me détourne un instant.","Je pourrais envoyer un message à quelqu'un de confiance."};
                editor.setText(starts[w]); editor.setSelection(editor.getText().length());
            }).show());
        page.addView(state,buttonParams());
        Button guided=button("Parcours guidé • changer doucement d’état");
        guided.setOnClickListener(v -> startStateShift());
        page.addView(guided,buttonParams());
        Button needs=button("Identifier mes besoins du moment");
        needs.setOnClickListener(v -> {
            String[] options={"Repos","Sécurité","Écoute","Lien social","Autonomie","Clarté","Reconnaissance","Mouvement","Créativité"};
            boolean[] chosen=new boolean[options.length];
            new android.app.AlertDialog.Builder(this).setTitle("Quels besoins comptent maintenant ?")
                .setMultiChoiceItems(options,chosen,(dialog,which,checked)->chosen[which]=checked)
                .setNegativeButton("Annuler",null)
                .setPositiveButton("Ajouter à mon moment",(dialog,which)->{
                    StringBuilder selected=new StringBuilder("Mes besoins : ");
                    for(int i=0;i<options.length;i++) if(chosen[i]) {
                        if(selected.length()>14) selected.append(", ");
                        selected.append(options[i].toLowerCase(java.util.Locale.getDefault()));
                    }
                    if(selected.length()>14) {
                        String current=editor.getText().toString().trim();
                        editor.setText(current.isEmpty()?selected.toString():current+"\n"+selected);
                        editor.setSelection(editor.getText().length());
                    }
                }).show();
        });
        page.addView(needs,buttonParams());
        Button review=button("Faire mon bilan personnel guidé");
        review.setOnClickListener(v -> {
            editor.setText("Mon bilan personnel\n\n1. Ce qui m'a donné de l'énergie :\n\n2. Ce qui m'en a pris :\n\n3. Une émotion souvent présente :\n\n4. Un besoin que je remarque :\n\n5. Une force ou une qualité que j'ai mobilisée :\n\n6. Une difficulté que je souhaite mieux comprendre :\n\n7. Une petite chose que je peux essayer :\n\nCe bilan est une observation personnelle, pas une évaluation ni un diagnostic.");
            editor.setSelection(editor.getText().length());
        });
        page.addView(review,buttonParams());

        Button pattern=button("Comprendre une difficulté qui revient");
        pattern.setOnClickListener(v -> {
            editor.setText("Observer une situation qui revient\\n\\n1. Dans quelle situation cela arrive-t-il ?\\n\\n2. Qu'est-ce qui se passe juste avant ?\\n\\n3. Qu'est-ce que je ressens ou remarque dans mon corps ?\\n\\n4. Quelles pensées me traversent ?\\n\\n5. Qu'est-ce que je fais ensuite ?\\n\\n6. Qu'est-ce qui m'aide, même un peu ?\\n\\n7. Qu'aimerais-je tester la prochaine fois ?\\n\\nDepuis quand cela arrive-t-il et à quelle fréquence ?\\n\\nCes observations peuvent m'aider à en parler à un professionnel si cela me gêne. Elles ne permettent pas de poser un diagnostic.");
            editor.setSelection(editor.getText().length());
        });
        page.addView(pattern,buttonParams());
        Button strengths=button("Repérer mes forces et mes ressources");
        strengths.setOnClickListener(v -> {
            String[] options={"Curiosité","Persévérance","Créativité","Écoute","Courage","Humour","Patience","Adaptabilité","Sens pratique","Générosité","Autonomie","Capacité à demander de l'aide"};
            boolean[] chosen=new boolean[options.length];
            new android.app.AlertDialog.Builder(this).setTitle("Quelles ressources reconnais-tu chez toi ?")
                .setMultiChoiceItems(options,chosen,(d,w,checked)->chosen[w]=checked)
                .setNegativeButton("Annuler",null).setPositiveButton("Ajouter à mon journal",(d,w)->{
                    StringBuilder out=new StringBuilder("Mes forces et ressources :\\n");
                    for(int i=0;i<options.length;i++) if(chosen[i]) out.append("• ").append(options[i]).append("\\n");
                    out.append("\\nUn exemple où j'ai utilisé une de ces ressources :\\n\\nUne ressource que j'aimerais développer :");
                    editor.setText(out.toString()); editor.setSelection(editor.getText().length());
                }).show();
        });
        page.addView(strengths,buttonParams());


    }

    private void startStateShift() {
        final String[] directions={"M'apaiser","Retrouver un peu d'élan","Me sentir moins seul","Clarifier mes pensées","Me changer doucement les idées"};
        final String[] actions={"Boire un verre d'eau et respirer près d'une fenêtre","Mettre une musique et bouger pendant une chanson","Envoyer un message simple à une personne de confiance","Écrire trois lignes pour vider ma tête","Faire une activité courte qui me fait du bien"};
        final int[] selected={0};
        new android.app.AlertDialog.Builder(this)
            .setTitle("Étape 1 sur 3 • Accueillir")
            .setMessage("Pas besoin de chasser ce que tu ressens.\n\nPrends quelques secondes pour nommer ton état actuel, sans te juger. Tu peux aussi passer cette étape.")
            .setNegativeButton("Fermer",null)
            .setPositiveButton("Continuer",(d,w)->new android.app.AlertDialog.Builder(this)
                .setTitle("Étape 2 sur 3 • Choisir une direction")
                .setSingleChoiceItems(directions,0,(dialog,which)->selected[0]=which)
                .setNegativeButton("Retour",null)
                .setPositiveButton("Continuer",(d2,w2)->new android.app.AlertDialog.Builder(this)
                    .setTitle("Étape 3 sur 3 • Un petit mouvement")
                    .setMessage("Piste douce :\n\n"+actions[selected[0]]+"\n\nTu peux l'adapter, choisir autre chose ou ne rien faire maintenant.")
                    .setNegativeButton("Terminer",null)
                    .setPositiveButton("Noter dans mon journal",(d3,w3)->{
                        String draft="Mon état du moment :\n\nLa direction que je choisis : "+directions[selected[0]]+"\n\nUne petite possibilité : "+actions[selected[0]]+"\n\nAprès, je remarque : ";
                        editor.setText(draft);
                        editor.setSelection(editor.getText().length());
                    }).show())
                .show())
            .show();
    }

    private void saveEntry() {
        String value=editor.getText().toString().trim();
        if(value.isEmpty()){editor.setError("Écris quelques mots avant d'enregistrer");return;}
        long savedId=LeafJournal.add(this,"Moment intérieur",value,scale.getProgress()+1);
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
        intent.putExtra(Intent.EXTRA_TITLE, "LeafSoul-backup.json");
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
                backup.put("app", "LeafSoul");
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
                    LeafHandoff.share(this, "LeafSoul", entry.optString("text", ""));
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