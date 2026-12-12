package com.leafvibe.dream;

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
    private final int navy=Color.rgb(15,27,43), accent=0xFF30234F, panel=Color.rgb(31,52,69);
    private EditText editor;
    private String selectedCategory="Idée libre";
    private SeekBar scale;
    private TextView scaleValue, history, dashboard;
    private String historyFilter = "";
    private final String[] quick={"Une idée à explorer","Un projet créatif","Un endroit à imaginer","Quelque chose à apprendre","Une envie personnelle"};
    private final String[] scores={"Un jour","Quand possible","Normale","Importante","Très importante"};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        selectedCategory=LeafStore.read(this,"dream_category","Idée libre");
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
        TextView brand=text("LeafDream",28,true,Color.WHITE);
        LinearLayout.LayoutParams brandTextParams=new LinearLayout.LayoutParams(-2,-2);
        brandTextParams.leftMargin=dp(12);
        brandRow.addView(brand,brandTextParams);
        page.addView(brandRow);
        TextView subtitle=text("Idées • Rêves • Créativité",13,true,accent);
        subtitle.setPadding(0,dp(5),0,dp(18)); page.addView(subtitle);
        TextView intro=text("Capture tes idées avant qu'elles ne s'envolent. Un rêve peut rester libre ou devenir un projet.",16,false,Color.LTGRAY);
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

        TextView write=text("Idée",17,true,Color.WHITE);
        write.setPadding(0,dp(18),0,dp(8)); page.addView(write);
        editor=new EditText(this);
        editor.setHint("Décris ton idée, ton envie ou ton rêve…");
        editor.setHintTextColor(Color.GRAY);
        editor.setTextColor(Color.WHITE);
        editor.setTextSize(16);
        editor.setGravity(Gravity.TOP|Gravity.START);
        editor.setMinLines(3);
        editor.setPadding(dp(14),dp(12),dp(14),dp(12));
        editor.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        editor.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        page.addView(editor,new LinearLayout.LayoutParams(-1,-2));

        TextView ratingTitle=text("Priorité de cette idée",15,true,Color.WHITE);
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

        Button save=button("Sauvegarder mon idée");
        save.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        save.setOnClickListener(v -> saveEntry());
        LinearLayout.LayoutParams saveLp=buttonParams(); saveLp.topMargin=dp(18); page.addView(save,saveLp);

        TextView prompt=text("Comment pourrais-je lui donner une première forme ?",15,true,Color.WHITE);
        prompt.setPadding(0,dp(22),0,dp(8)); page.addView(prompt);
        addSignatureTools(page);

        Button dialogue=button("Ouvrir un dialogue guidé");
        dialogue.setOnClickListener(v -> {
            String[] topics={"Transformer une idée en projet","Comparer plusieurs idées","Trouver une solution créative","Faire le bilan d'un projet"};
            String[] prompts={"Mon idée :\n\nPourquoi elle compte :\n\nÀ quoi ressemblerait une première version :\n\nTrois étapes possibles :\n1.\n2.\n3.\n\nLa prochaine action de 15 minutes :","Idée A :\n\nIdée B :\n\nCe qui m'enthousiasme le plus :\n\nCe qui est le plus simple à tester :\n\nMon choix provisoire et pourquoi :","Le problème à résoudre :\n\nTrois pistes, même imparfaites :\n1.\n2.\n3.\n\nLa piste à tester sans gros risque :\n\nComment savoir si elle fonctionne :","Ce qui a avancé :\n\nCe qui bloque :\n\nCe que j'ai appris :\n\nCe que je peux simplifier :\n\nLa prochaine étape :"};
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

        addProjectTracker(page);

        TextView privacy=text("Tes notes restent sur cet appareil. Rien n'est envoyé automatiquement.",12,false,Color.LTGRAY);
        page.addView(privacy);

        Button share=button("Partager un contenu avec un autre Leaf");
        share.setOnClickListener(v -> LeafHandoff.share(this, "LeafDream", editor.getText().toString()));
        page.addView(share,buttonParams());
        Button exchanges=button("Consulter mes échanges Leaf");
        exchanges.setOnClickListener(v -> LeafHandoff.showHistory(this, editor));
        page.addView(exchanges,buttonParams());


        TextView linksTitle=text("Continuer avec un autre Leaf",18,true,Color.WHITE);
        linksTitle.setPadding(0,dp(24),0,dp(8)); page.addView(linksTitle);
        String[][] destinations={{"LeafSoul","com.leafvibe.soul"},{"LeafPulse","com.leafvibe.pulse"},{"LeafExplore","com.leafvibe.explore"}};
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
        TextView title=text("Atelier créatif",20,true,Color.WHITE);
        title.setPadding(0,dp(22),0,dp(8)); page.addView(title);
        Button spark=button("Déclencher une idée inattendue");
        spark.setOnClickListener(v -> {
            String[] prompts={"Imagine un objet qui rendrait le quotidien plus simple.","Mélange deux univers qui n'ont rien en commun.","Raconte une histoire qui commence par une porte inconnue.","Invente une activité à faire avec trois objets autour de toi.","Dessine mentalement un lieu où tu aimerais te réfugier.","Transforme un problème banal en invention amusante."};
            String idea=prompts[new java.util.Random().nextInt(prompts.length)];
            editor.setText(idea+"\n\nMa première piste : "); editor.setSelection(editor.getText().length());
        });
        page.addView(spark,buttonParams());
        Button combine=button("Mélanger deux idées inattendues");
        combine.setOnClickListener(v -> {
            String[] nouns={"un jardin","une horloge","un nuage","un vélo","une bibliothèque","un phare","un jeu","une recette","un voyage","un animal"};
            String[] twists={"qui change de forme","qui aide les voisins","qui fonctionne sans écran","qui raconte une histoire","qui se construit avec trois objets","qui rend un lieu plus accueillant","qui transforme une contrainte en jeu"};
            java.util.Random random=new java.util.Random();
            String idea="Imagine "+nouns[random.nextInt(nouns.length)]+" "+twists[random.nextInt(twists.length)]+".";
            editor.setText("Défi d'association créative\n\n"+idea+"\n\nEt si… ?\n\nMa première version :\n\nCe qui me surprend :\n");
            editor.setSelection(editor.getText().length());
        });
        page.addView(combine,buttonParams());
        Button plan=button("Transformer mon idée en mini-projet");
        plan.setOnClickListener(v -> {
            selectedCategory="Projet";
            LeafStore.save(this,"dream_category",selectedCategory);
            editor.setText("Mon projet\n\nIdée de départ :\n\nPourquoi ce projet compte :\n\nRésultat concret souhaité :\n\nÉtape 1 — commencer petit :\n\nÉtape 2 — tester :\n\nÉtape 3 — améliorer :\n\nRessources / personnes utiles :\n\nProchaine date de revue :\n");
            editor.setSelection(editor.getText().length());
        });
        page.addView(plan,buttonParams());
        Button category=button("Organiser cette idée : "+selectedCategory);
        category.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
            .setTitle("Dans quelle collection la ranger ?")
            .setItems(new String[]{"Idée libre","Projet","Rêve","Inspiration","À apprendre","À fabriquer"},(d,w)->{
                String[] categories={"Idée libre","Projet","Rêve","Inspiration","À apprendre","À fabriquer"};
                selectedCategory=categories[w];
                LeafStore.save(this,"dream_category",selectedCategory);
                category.setText("Organiser cette idée : "+selectedCategory);
            }).show());
        page.addView(category,buttonParams());
        Button next=button("Définir ma prochaine étape de 15 minutes");
        next.setOnClickListener(v -> {
            selectedCategory="Projet";
            LeafStore.save(this,"dream_category",selectedCategory);
            editor.setText("Ma prochaine étape (15 minutes maximum)\n\nProjet / idée :\n\nLe résultat minuscule que je veux obtenir :\n\nLa toute première action :\n\nCe dont j'ai besoin :\n\nCe qui pourrait me bloquer :\n\nMa solution de repli :\n\nQuand je m'y mets :\n\nAprès ces 15 minutes, je noterai :");
            editor.setSelection(editor.getText().length());
        });
        page.addView(next,buttonParams());
        Button unblock=button("Débloquer une idée qui stagne");
        unblock.setOnClickListener(v -> {
            editor.setText("Mon idée est bloquée parce que…\n\nCe que je sais déjà :\n\nCe que je ne sais pas encore :\n\nUne version plus simple serait…\n\nUne expérience sans risque que je peux tester :\n");
            editor.setSelection(editor.getText().length());
        });
        page.addView(unblock,buttonParams());
        Button review=button("Faire le point sur mes idées de la semaine");
        review.setOnClickListener(v -> {
            editor.setText("Bilan créatif de la semaine\\n\\nL'idée qui m'a le plus attiré :\\n\\nCe que j'ai essayé ou créé :\\n\\nCe que j'ai appris, même si cela n'a pas marché :\\n\\nUne idée à garder pour plus tard :\\n\\nLe projet que je veux faire avancer :\\n\\nLa prochaine action de 15 minutes :\\n\\nCe que je peux laisser de côté sans culpabiliser :");
            editor.setSelection(editor.getText().length());
        });
        page.addView(review,buttonParams());


    }



    private JSONArray readDreamProjects() {
        try { return new JSONArray(LeafStore.read(this,"dream_projects","[]")); }
        catch(org.json.JSONException error) { return new JSONArray(); }
    }

    private void refreshDreamProjects(LinearLayout list) {
        list.removeAllViews();
        JSONArray projects=readDreamProjects();
        if(projects.length()==0) {
            TextView empty=text("Aucun projet suivi pour le moment. Ajoute une idée que tu souhaites faire avancer.",14,false,Color.LTGRAY);
            empty.setPadding(0,dp(8),0,dp(8)); list.addView(empty); return;
        }
        for(int i=0;i<projects.length();i++) {
            JSONObject item=projects.optJSONObject(i);
            if(item==null) continue;
            final String id=item.optString("id","");
            final String name=item.optString("name","Projet sans titre");
            final String step=item.optString("nextStep","");
            final boolean done=item.optBoolean("done",false);
            TextView card=text((done?"✓ Terminé • ":"○ En cours • ")+name+"\\nProchaine étape : "+(step.isEmpty()?"À définir":step),15,true,Color.WHITE);
            card.setPadding(dp(12),dp(12),dp(12),dp(12)); card.setBackgroundColor(panel);
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);
            cp.setMargins(0,dp(5),0,dp(5)); list.addView(card,cp);
            card.setOnClickListener(v->showDreamProjectActions(list,id,name,step,done));
        }
    }

    private void showDreamProjectActions(LinearLayout list,String id,String name,String step,boolean done) {
        new android.app.AlertDialog.Builder(this).setTitle(name)
            .setItems(new String[]{done?"Remettre en cours":"Marquer comme terminé","Modifier la prochaine étape","Supprimer le projet"},(dialog,which)->{
                JSONArray projects=readDreamProjects();
                JSONObject selected=null;
                for(int i=0;i<projects.length();i++) {
                    JSONObject item=projects.optJSONObject(i);
                    if(item!=null && item.optString("id","").equals(id)) { selected=item; break; }
                }
                if(selected==null) return;
                if(which==1) {
                    EditText input=new EditText(this); input.setText(step); input.setHint("Prochaine petite étape");
                    new android.app.AlertDialog.Builder(this).setTitle("Prochaine étape").setView(input)
                        .setNegativeButton("Annuler",null).setPositiveButton("Enregistrer",(d,w)->{
                            try {
                                JSONArray latest=readDreamProjects();
                                for(int i=0;i<latest.length();i++) {
                                    JSONObject current=latest.optJSONObject(i);
                                    if(current!=null && current.optString("id","").equals(id)) {
                                        current.put("nextStep",input.getText().toString().trim().substring(0,Math.min(180,input.getText().toString().trim().length())));
                                        break;
                                    }
                                }
                                LeafStore.save(this,"dream_projects",latest.toString());
                                refreshDreamProjects(list);
                            } catch(org.json.JSONException ignored) { Toast.makeText(this,"Impossible d'enregistrer cette étape.",Toast.LENGTH_SHORT).show(); }
                        }).show();
                    return;
                }
                if(which==2) {
                    JSONArray kept=new JSONArray();
                    for(int i=0;i<projects.length();i++) {
                        JSONObject current=projects.optJSONObject(i);
                        if(current!=null && !current.optString("id","").equals(id)) kept.put(current);
                    }
                    LeafStore.save(this,"dream_projects",kept.toString());
                    refreshDreamProjects(list); return;
                }
                try {
                    selected.put("done",!done);
                    LeafStore.save(this,"dream_projects",projects.toString());
                    refreshDreamProjects(list);
                } catch(org.json.JSONException ignored) { }
            }).setNegativeButton("Fermer",null).show();
    }

    private void addProjectTracker(LinearLayout page) {
        TextView title=text("Mes projets suivis",20,true,Color.WHITE);
        title.setPadding(0,dp(22),0,dp(6)); page.addView(title);
        TextView hint=text("Garde une trace de tes projets, de leur prochaine étape et de leur état. Tout reste local.",13,false,Color.LTGRAY);
        page.addView(hint);
        LinearLayout list=new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL);
        page.addView(list);
        Button add=button("Ajouter un projet à suivre");
        add.setOnClickListener(v->{
            LinearLayout fields=new LinearLayout(this); fields.setOrientation(LinearLayout.VERTICAL);
            EditText name=new EditText(this); name.setHint("Nom du projet"); fields.addView(name);
            EditText step=new EditText(this); step.setHint("Prochaine petite étape"); fields.addView(step);
            new android.app.AlertDialog.Builder(this).setTitle("Nouveau projet").setView(fields)
                .setNegativeButton("Annuler",null).setPositiveButton("Ajouter",(dialog,which)->{
                    String projectName=name.getText().toString().trim();
                    if(projectName.isEmpty()) { Toast.makeText(this,"Donne un nom au projet.",Toast.LENGTH_SHORT).show(); return; }
                    JSONArray projects=readDreamProjects();
                    if(projects.length()>=50) { Toast.makeText(this,"Limite de 50 projets suivis atteinte.",Toast.LENGTH_LONG).show(); return; }
                    JSONObject item=new JSONObject();
                    try {
                        item.put("id",java.util.UUID.randomUUID().toString());
                        item.put("name",projectName.substring(0,Math.min(100,projectName.length())));
                        String next=step.getText().toString().trim();
                        item.put("nextStep",next.substring(0,Math.min(180,next.length())));
                        item.put("done",false); item.put("createdAt",System.currentTimeMillis());
                        projects.put(item); LeafStore.save(this,"dream_projects",projects.toString());
                        refreshDreamProjects(list);
                    } catch(org.json.JSONException ignored) { Toast.makeText(this,"Impossible d'enregistrer ce projet.",Toast.LENGTH_SHORT).show(); }
                }).show();
        });
        page.addView(add,buttonParams());
        refreshDreamProjects(list);
    }

    private void saveEntry() {
        String value=editor.getText().toString().trim();
        if(value.isEmpty()){editor.setError("Écris quelques mots avant d'enregistrer");return;}
        long savedId=LeafJournal.add(this,selectedCategory,value,scale.getProgress()+1);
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
        intent.putExtra(Intent.EXTRA_TITLE, "LeafDream-backup.json");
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
                backup.put("app", "LeafDream");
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
                    LeafHandoff.share(this, "LeafDream", entry.optString("text", ""));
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