package com.leafvibe.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final String[] NAMES={"LeafSoul","LeafPulse","LeafDream","LeafExplore"};
    private static final String[] KEYS={"soul","pulse","dream","explore"};
    private static final String[] SUBS={"Émotions, besoins et fonctionnement","Énergie, rythme et habitudes","Idées, envies et projets","Découvertes, aptitudes et expériences"};
    private static final int[] COLORS={0xFF173B4A,0xFF123D2B,0xFF30234F,0xFF263B63};
    private static final int[] ICONS={R.drawable.icon_soul,R.drawable.icon_pulse,R.drawable.icon_dream,R.drawable.icon_explore};
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private SharedPreferences securePrefs;
    private LinearLayout root, content;
    private EditText note;
    private TextView status, assistant;
    private int current=0;
    private String[] prompts={
      "Qu'est-ce que je ressens ? De quoi ai-je besoin ? Qu'est-ce qui pourrait m'aider maintenant ?",
      "Comment est mon énergie ? Qu'est-ce qui me fatigue ou me ressource ? Quelle petite action est réaliste ?",
      "Qu'est-ce que j'aimerais imaginer, créer ou essayer ? Quelle idée mérite un premier pas ?",
      "Qu'est-ce que j'aimerais découvrir ? Quelles activités ou aptitudes ai-je envie d'explorer ?"
    };
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xFF0F1B2B);getWindow().setNavigationBarColor(0xFF0F1B2B);try{migrateLegacyPreferences();showHome();handleIncomingLeafMessage(getIntent());}catch(Exception e){base("Coffre sécurisé indisponible","LeafVibe n'a pas pu ouvrir son stockage chiffré. Aucune donnée ne sera enregistrée en clair. Vérifie le verrouillage Android puis redémarre l'application.");}}
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);handleIncomingLeafMessage(intent);}
    private void handleIncomingLeafMessage(Intent intent){
      if(intent==null||!Intent.ACTION_SEND.equals(intent.getAction()))return;
      CharSequence incoming=intent.getCharSequenceExtra(Intent.EXTRA_TEXT);if(incoming==null||incoming.toString().trim().isEmpty())return;
      String body=incoming.toString().trim();if(body.length()>10000)body=body.substring(0,10000);
      String subject=intent.getStringExtra(Intent.EXTRA_SUBJECT);String sender=subject==null?"Une application Leaf":subject.split(" • ",2)[0].trim();
      String record="Message reçu de "+sender+"\n\n"+body;
      SharedPreferences prefs=securePreferences();String history=prefs.getString("leaf_inbox_history","");history=history+"\n\n——————————\n"+record;if(history.length()>30000)history=history.substring(history.length()-30000);
      prefs.edit().putString("leaf_inbox_history",history).putString("pending_leaf_reply",record).apply();
      String preview=body.length()>900?body.substring(0,900)+"…":body;
      new AlertDialog.Builder(this).setTitle("Réponse reçue dans LeafVibe").setMessage(sender+" t'a répondu :\n\n"+preview+"\n\nTu peux transmettre ce retour à Lama pour poursuivre l'échange.").setNegativeButton("Plus tard",null).setPositiveButton("Continuer avec Lama",(d,w)->showCouncil()).show();
      intent.setAction(Intent.ACTION_VIEW);
    }
    /** All LeafVibe settings and notebooks are encrypted at rest with an Android Keystore-backed AES-256 key. Fail closed: never fall back to plaintext preferences. */
    private SharedPreferences securePreferences(){
      if(securePrefs!=null)return securePrefs;
      try{
        MasterKey key=new MasterKey.Builder(getApplicationContext())
          .setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build();
        securePrefs=EncryptedSharedPreferences.create(
          getApplicationContext(),"leafvibe_encrypted_v1",key,
          EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
          EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
        return securePrefs;
      }catch(Exception e){
        throw new IllegalStateException("Le coffre chiffré LeafVibe est indisponible. Aucune donnée ne sera enregistrée en clair.",e);
      }
    }
    /** One-time migration from the previous plaintext Activity preferences. Clear plaintext only after encrypted commit succeeds. */
    private void migrateLegacyPreferences(){
      SharedPreferences legacy=super.getPreferences(0);
      if(!securePreferences().getBoolean("_encrypted_migration_v1",false)){
        SharedPreferences.Editor encrypted=securePreferences().edit();
        for(java.util.Map.Entry<String,?> entry:legacy.getAll().entrySet()){
          String key=entry.getKey();Object value=entry.getValue();
          if(value instanceof String)encrypted.putString(key,(String)value);
          else if(value instanceof Boolean)encrypted.putBoolean(key,(Boolean)value);
          else if(value instanceof Integer)encrypted.putInt(key,(Integer)value);
          else if(value instanceof Long)encrypted.putLong(key,(Long)value);
          else if(value instanceof Float)encrypted.putFloat(key,(Float)value);
        }
        if(!encrypted.putBoolean("_encrypted_migration_v1",true).commit())
          throw new IllegalStateException("Migration du coffre chiffré non confirmée.");
      }
      if(!legacy.getAll().isEmpty()&&!legacy.edit().clear().commit())
        throw new IllegalStateException("Nettoyage de l'ancien stockage non chiffré impossible.");
    }
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF26384B));return b;}
    private void base(String title,String subtitle){root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(22),dp(20),dp(28));root.setBackgroundColor(0xFF0F1B2B);ScrollView sc=new ScrollView(this);sc.addView(root);setContentView(sc);TextView h=text(title,27,Color.WHITE,true);root.addView(h);TextView sub=text(subtitle,14,0xFFB7C7D5,false);sub.setPadding(0,dp(5),0,dp(18));root.addView(sub);}
    private void showHome(){
      base("LeafVibe","Ton espace central : quatre pages qui peuvent dialoguer entre elles.");
      TextView intro=text("Choisis un espace pour faire le point, écrire une note, puis demander une synthèse commune.",15,Color.WHITE,false);intro.setPadding(0,0,0,dp(16));root.addView(intro);
      for(int i=0;i<4;i++){final int index=i;LinearLayout card=new LinearLayout(this);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(dp(14),dp(12),dp(14),dp(12));card.setBackground(bg(COLORS[i],18));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=dp(10);root.addView(card,cp);ImageView icon=new ImageView(this);icon.setImageResource(ICONS[i]);card.addView(icon,new LinearLayout.LayoutParams(dp(54),dp(54)));LinearLayout labels=new LinearLayout(this);labels.setOrientation(1);labels.setPadding(dp(12),0,0,0);labels.addView(text(NAMES[i],20,Color.WHITE,true));labels.addView(text(SUBS[i],12,0xFFE0E7EE,false));card.addView(labels,new LinearLayout.LayoutParams(0,-2,1));Button open=button("Ouvrir");card.addView(open);open.setOnClickListener(v->showPage(index));card.setOnClickListener(v->showPage(index));}
      Button summary=button("Faire le bilan des quatre espaces");root.addView(summary);summary.setOnClickListener(v->showSummary());
      Button council=button("Conversation commune : les quatre Leaf se répondent");root.addView(council);council.setOnClickListener(v->showCouncil());
      Button llama=button("Configurer Llama / choisir le réseau");root.addView(llama);llama.setOnClickListener(v->configureLlama());
      Button testLlama=button("Tester la connexion à Lama");root.addView(testLlama);testLlama.setOnClickListener(v->testLlamaConnection());
      Button classify=button("Classer automatiquement un contenu dans les Leaf");root.addView(classify);classify.setOnClickListener(v->showClassifier());
      Button inbox=button("Boîte de réception : réponses des Leaf");root.addView(inbox);inbox.setOnClickListener(v->showLeafInbox());
      TextView privacy=text("Notes conservées localement sur ce téléphone. Aucun transfert sans action de ta part.",12,0xFF9EADBA,false);privacy.setPadding(0,dp(16),0,0);root.addView(privacy);
    }
    private String lastQuestion="", lastAnswer="", lastDetail="", lastExamples="";
    private Spinner promptPicker, noteTypePicker;
    private static final String[] NOTE_TYPES={"Question","Réponse","Détails / reformulation","Exemples concrets"};
    private String promptFor(int index,String mode){
      String role=new String[]{
        "Tu es LeafSoul. Aide à clarifier émotions, besoins et vécu sans diagnostic.",
        "Tu es LeafPulse. Aide à comprendre énergie, rythme, habitudes et actions quotidiennes réalistes.",
        "Tu es LeafDream. Aide à développer idées, créativité, envies et projets.",
        "Tu es LeafExplore. Aide à apprendre, découvrir, comparer et explorer des sujets."
      }[index];
      String detail;
      if("Comprendre en profondeur".equals(mode)) detail="Analyse étape par étape. Distingue faits, hypothèses et inconnues. Explique les causes possibles, les limites et les points à vérifier.";
      else if("Obtenir des exemples du quotidien".equals(mode)) detail="Donne au moins trois exemples concrets de la vie quotidienne et explique comment passer progressivement de la situation actuelle à la situation souhaitée.";
      else if("Reformuler simplement".equals(mode)) detail="Reformule avec des mots simples, puis donne une version précise et structurée. Explique chaque terme important.";
      else if("Construire un plan d'action".equals(mode)) detail="Propose un plan progressif, réaliste et détaillé avec petites étapes, obstacles possibles et critères pour constater les progrès.";
      else detail="Réponds clairement et précisément. Structure la réponse avec une conclusion et indique ce qui reste incertain.";
      return role+" "+detail+" Réponds en français, avec pédagogie, sans inventer de faits. Si le sujet nécessite des sources récentes ou une expertise médicale/juridique/financière, signale les limites et les vérifications nécessaires.";
    }
    private void saveTypedNote(int index,String type,String question,String answer,String body,String detail,String examples){
      try{
        JSONArray all=readNotes(index);JSONObject item=new JSONObject();
        item.put("title",type+" • "+new java.text.SimpleDateFormat("dd/MM HH:mm",java.util.Locale.FRANCE).format(new java.util.Date()));
        item.put("type",type);item.put("question",question);item.put("answer",answer);
        item.put("detail",detail==null?"":detail);item.put("examples",examples==null?"":examples);
        item.put("body",body==null?"":body);item.put("updatedAt",System.currentTimeMillis());
        all.put(item);securePreferences().edit().putString(notesKey(index),all.toString()).apply();
        Toast.makeText(this,"Note « "+type+" » enregistrée dans "+NAMES[index],Toast.LENGTH_SHORT).show();
      }catch(Exception e){Toast.makeText(this,"Impossible d'enregistrer cette note.",Toast.LENGTH_SHORT).show();}
    }
    private void transmitToInstalledLeaf(String content,String type,String question,String answer,String detail,String examples){
      String[][] targets={{"LeafSoul","com.leafvibe.soul"},{"LeafPulse","com.leafvibe.pulse"},{"LeafDream","com.leafvibe.dream"},{"LeafExplore","com.leafvibe.explore"}};
      java.util.ArrayList<String> labels=new java.util.ArrayList<>();java.util.ArrayList<String> packages=new java.util.ArrayList<>();
      for(String[] target:targets){try{getPackageManager().getApplicationInfo(target[1],0);labels.add(target[0]);packages.add(target[1]);}catch(Exception ignored){}}
      if(labels.isEmpty()){Toast.makeText(this,"Aucune autre application Leaf compatible n'est installée.",Toast.LENGTH_LONG).show();return;}
      boolean[] checked=new boolean[labels.size()];
      new AlertDialog.Builder(this).setTitle("Choisis une ou plusieurs destinations")
        .setMultiChoiceItems(labels.toArray(new String[0]),checked,(d,which,isChecked)->checked[which]=isChecked)
        .setNegativeButton("Annuler",null).setPositiveButton("Continuer",(d,w)->{
          java.util.ArrayList<Integer> selected=new java.util.ArrayList<>();java.util.ArrayList<String> names=new java.util.ArrayList<>();
          for(int i=0;i<checked.length;i++)if(checked[i]){selected.add(i);names.add(labels.get(i));}
          if(selected.isEmpty()){Toast.makeText(this,"Sélectionne au moins une application.",Toast.LENGTH_SHORT).show();return;}
          new AlertDialog.Builder(this).setTitle("Confirmer les transferts")
            .setMessage("Destinations : "+names+"\\nChaque application recevra le même contenu. Vérifie qu'il ne contient pas d'information que tu ne souhaites pas partager.")
            .setNegativeButton("Annuler",null).setPositiveButton("Transférer",(dialog,w2)->{
              int sent=0;
              for(Integer index:selected){
                Intent send=new Intent(Intent.ACTION_SEND);send.setType("text/plain");send.setPackage(packages.get(index));
                send.putExtra(Intent.EXTRA_SUBJECT,"LeafVibe • "+type);
                send.putExtra(Intent.EXTRA_TEXT,content);
                send.putExtra("leaf_question",question==null?"":question);
                send.putExtra("leaf_answer",answer==null?"":answer);
                send.putExtra("leaf_detail",detail==null?"":detail);
                send.putExtra("leaf_examples",examples==null?"":examples);
                try{startActivity(send);sent++;}catch(Exception e){Toast.makeText(this,"Transfert impossible vers "+labels.get(index)+".",Toast.LENGTH_LONG).show();}
              }
              if(sent>0)Toast.makeText(this,sent+" application(s) Leaf ouverte(s) pour recevoir le contenu.",Toast.LENGTH_LONG).show();
            }).show();
        }).show();
    }
    private void showPage(int index){
      current=index;base(NAMES[index],SUBS[index]);
      LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);ImageView icon=new ImageView(this);icon.setImageResource(ICONS[index]);top.addView(icon,new LinearLayout.LayoutParams(dp(52),dp(52)));root.addView(top);
      String[] presets={"Réponse claire et précise","Comprendre en profondeur","Reformuler simplement","Obtenir des exemples du quotidien","Construire un plan d'action"};
      promptPicker=new Spinner(this);promptPicker.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,presets));
      root.addView(text("2. Ta question",16,Color.WHITE,true));
      note=new EditText(this);note.setTextColor(Color.WHITE);note.setHintTextColor(0xFF8999A8);note.setHint(prompts[index]);note.setGravity(Gravity.TOP|Gravity.START);note.setMinLines(4);note.setPadding(dp(12),dp(12),dp(12),dp(12));note.setBackground(bg(0xFF1F3445,12));note.setText(securePreferences().getString("note_"+KEYS[index],""));root.addView(note,new LinearLayout.LayoutParams(-1,-2));
      LinearLayout discussionActions=new LinearLayout(this);discussionActions.setOrientation(0);discussionActions.setGravity(Gravity.CENTER_VERTICAL);root.addView(discussionActions,new LinearLayout.LayoutParams(-1,-2));
      Button ask=button("Démarrer la discussion");discussionActions.addView(ask,new LinearLayout.LayoutParams(0,-2,1));
      Button reset=button("Reset");LinearLayout.LayoutParams resetParams=new LinearLayout.LayoutParams(-2,-2);resetParams.leftMargin=dp(8);discussionActions.addView(reset,resetParams);
      assistant=text("La discussion est en pause. Rien n'est envoyé à Lama avant « Démarrer la discussion ». ",14,0xFFDCE7EF,false);
      reset.setOnClickListener(v->{lastQuestion="";lastAnswer="";lastDetail="";lastExamples="";note.setText("");assistant.setText("Discussion réinitialisée. Lama ne sera sollicité qu'au prochain démarrage.");});
      ask.setOnClickListener(v->{
        String question=note.getText().toString().trim();if(question.isEmpty()){note.setError("Écris ta question.");return;}
        lastQuestion=question;lastAnswer="";assistant.setText("Llama prépare une réponse…");String mode=String.valueOf(promptPicker.getSelectedItem());
        ask.setEnabled(false);
        worker.execute(()->{try{String answer=callLlama(promptFor(index,mode),question);lastAnswer=answer;runOnUiThread(()->{assistant.setText(answer);ask.setEnabled(true);});}
          catch(Exception e){runOnUiThread(()->{assistant.setText("Llama est indisponible : "+e.getMessage()+"\\nVérifie le moteur local et sa configuration.");ask.setEnabled(true);});}});
      });
      root.addView(assistant);assistant.setPadding(dp(12),dp(12),dp(12),dp(12));assistant.setBackground(bg(0xFF1B2A3A,12));root.addView(assistant);
      root.addView(text("3. Enregistrer le type de note",16,Color.WHITE,true));
      noteTypePicker=new Spinner(this);noteTypePicker.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,NOTE_TYPES));root.addView(noteTypePicker);
      EditText extra=new EditText(this);extra.setTextColor(Color.WHITE);extra.setHintTextColor(0xFF8999A8);extra.setHint("Détails, reformulation ou exemples complémentaires…");extra.setMinLines(3);extra.setGravity(Gravity.TOP);extra.setBackground(bg(0xFF1F3445,12));root.addView(extra);
      Button save=button("Enregistrer dans le carnet de l'APK Leaf");root.addView(save);save.setOnClickListener(v->{
        String q=note.getText().toString().trim(),answer=lastAnswer,type=String.valueOf(noteTypePicker.getSelectedItem()),more=extra.getText().toString().trim();
        String selectedBody;
        if("Question".equals(type))selectedBody=q;
        else if("Réponse".equals(type))selectedBody=answer;
        else if("Détails / reformulation".equals(type))selectedBody=!more.isEmpty()?more:(!lastDetail.isEmpty()?lastDetail:answer);
        else selectedBody=!lastExamples.isEmpty()?lastExamples:more;
        if(selectedBody==null||selectedBody.trim().isEmpty()){Toast.makeText(this,"Aucun contenu pour ce type. Pose la question ou demande d'abord la réponse, les détails ou les exemples.",Toast.LENGTH_SHORT).show();return;}
        saveTypedNote(index,type,q,answer,selectedBody,lastDetail,lastExamples);
      });
      Button edit=button("Modifier le contenu avant enregistrement / partage");root.addView(edit);edit.setOnClickListener(v->{EditText editor=new EditText(this);editor.setMinLines(5);editor.setGravity(Gravity.TOP);editor.setText(lastAnswer.isEmpty()?note.getText().toString():lastAnswer);new AlertDialog.Builder(this).setTitle("Modifier le contenu").setView(editor).setNegativeButton("Annuler",null).setPositiveButton("Garder",(d,w)->{lastAnswer=editor.getText().toString();assistant.setText(lastAnswer);}).show();});
      Button detail=button("Relancer avec une demande plus détaillée");root.addView(detail);detail.setOnClickListener(v->{String q=note.getText().toString().trim();if(q.isEmpty())return;lastQuestion=q;assistant.setText("Llama approfondit la réponse…");worker.execute(()->{try{String answer=callLlama(promptFor(index,"Comprendre en profondeur")+" Développe davantage la réponse précédente si elle existe : "+lastAnswer,q+"\\n\\nJe souhaite une explication plus détaillée, avec étapes, limites et points à vérifier.");lastAnswer=answer;lastDetail=answer;runOnUiThread(()->assistant.setText(answer));}catch(Exception e){runOnUiThread(()->assistant.setText("Nouvelle demande impossible : "+e.getMessage()));}});});
      Button examples=button("Demander des exemples de la vie quotidienne");root.addView(examples);examples.setOnClickListener(v->{String q=note.getText().toString().trim();if(q.isEmpty())return;worker.execute(()->{try{String answer=callLlama(promptFor(index,"Obtenir des exemples du quotidien"),q+"\\n\\nDonne des exemples applicables et explique le passage progressif de l'état actuel à l'état souhaité.");lastExamples=answer;lastAnswer=answer;runOnUiThread(()->assistant.setText(answer));}catch(Exception e){runOnUiThread(()->assistant.setText("Demande impossible : "+e.getMessage()));}});});
      Button share=button("Partager le contenu");root.addView(share);share.setOnClickListener(v->{String content="Question :\\n"+note.getText()+"\\n\\nRéponse :\\n"+lastAnswer+"\\n\\nDétails :\\n"+extra.getText();if(content.trim().length()<20){Toast.makeText(this,"Ajoute une question ou une réponse avant de partager.",Toast.LENGTH_SHORT).show();return;}Intent send=new Intent(Intent.ACTION_SEND);send.setType("text/plain");send.putExtra(Intent.EXTRA_TEXT,content);startActivity(Intent.createChooser(send,"Partager avec…"));});
      Button transfer=button("Transférer vers une application Leaf installée");root.addView(transfer);transfer.setOnClickListener(v->transmitToInstalledLeaf("Question :\\n"+note.getText()+"\\n\\nRéponse :\\n"+lastAnswer+"\\n\\nDétails :\\n"+extra.getText()+"\\n\\nExemples :\\n"+lastExamples,String.valueOf(noteTypePicker.getSelectedItem()),note.getText().toString(),lastAnswer,extra.getText().toString(),lastExamples));
      Button notebook=button("Carnet de notes — retrouver, modifier et supprimer");root.addView(notebook);notebook.setOnClickListener(v->showNotebook(index));
      root.addView(text("Guide de réponse — choisir le prompt avant de démarrer",16,Color.WHITE,true));
      root.addView(promptPicker);
      Button back=button("← Retour à LeafVibe");root.addView(back);back.setOnClickListener(v->showHome());
    }
    private String notesKey(int index){return "notes_"+KEYS[index];}
    private JSONArray readNotes(int index){
      try{return new JSONArray(securePreferences().getString(notesKey(index),"[]"));}
      catch(Exception e){return new JSONArray();}
    }
    private void showNotebook(int index){
      base("Carnet — "+NAMES[index],"Notes personnelles propres à cet espace. Elles restent enregistrées sur ce téléphone.");
      Button add=button("+ Nouvelle note");root.addView(add);add.setOnClickListener(v->editNotebookNote(index,-1,null));
      JSONArray notes=readNotes(index);
      if(notes.length()==0)root.addView(text("Aucune note pour le moment. Crée ta première note.",14,0xFFB7C7D5,false));
      for(int i=0;i<notes.length();i++){
        JSONObject item=notes.optJSONObject(i);if(item==null)continue;final int pos=i;
        String title=item.optString("title","Note sans titre"),body=item.optString("body","");
        LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(10),dp(8),dp(10),dp(8));card.setBackground(bg(0xFF1B2A3A,12));
        LinearLayout.LayoutParams cardParams=new LinearLayout.LayoutParams(-1,-2);cardParams.bottomMargin=dp(10);root.addView(card,cardParams);
        TextView heading=text(title,15,Color.WHITE,true);card.addView(heading);
        TextView preview=text(body.length()>180?body.substring(0,177)+"…":body,13,0xFFDCE7EF,false);preview.setPadding(0,dp(5),0,dp(8));card.addView(preview);
        LinearLayout actions=new LinearLayout(this);actions.setOrientation(LinearLayout.HORIZONTAL);actions.setGravity(Gravity.CENTER_VERTICAL);card.addView(actions);
        Button editNote=button("Modifier");actions.addView(editNote,new LinearLayout.LayoutParams(0,-2,1));editNote.setOnClickListener(v->editNotebookNote(index,pos,item));
        Button shareNoteButton=button("Partager");LinearLayout.LayoutParams shareParams=new LinearLayout.LayoutParams(0,-2,1);shareParams.leftMargin=dp(4);actions.addView(shareNoteButton,shareParams);
        shareNoteButton.setOnClickListener(v->{if(body.trim().isEmpty()){Toast.makeText(this,"Cette note est vide.",Toast.LENGTH_SHORT).show();return;}Intent send=new Intent(Intent.ACTION_SEND);send.setType("text/plain");send.putExtra(Intent.EXTRA_SUBJECT,"LeafVibe • "+title);send.putExtra(Intent.EXTRA_TEXT,body);startActivity(Intent.createChooser(send,"Partager cette note"));});
        Button transferNote=button("Transférer");LinearLayout.LayoutParams transferParams=new LinearLayout.LayoutParams(0,-2,1);transferParams.leftMargin=dp(4);actions.addView(transferNote,transferParams);
        transferNote.setOnClickListener(v->{String type=item.optString("type","Note");String q=item.optString("question",""),answer=item.optString("answer","");String detail=item.optString("detail",""),examples=item.optString("examples","");transmitToInstalledLeaf(body,type,q,answer,detail,examples);});
        Button deleteNote=button("Supprimer");LinearLayout.LayoutParams deleteParams=new LinearLayout.LayoutParams(0,-2,1);deleteParams.leftMargin=dp(4);actions.addView(deleteNote,deleteParams);
        deleteNote.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Supprimer cette note ?").setMessage(title+"\\nCette suppression est définitive.").setNegativeButton("Annuler",null).setPositiveButton("Supprimer",(d,w)->{JSONArray currentNotes=readNotes(index);JSONArray updated=new JSONArray();for(int n=0;n<currentNotes.length();n++)if(n!=pos)updated.put(currentNotes.opt(n));securePreferences().edit().putString(notesKey(index),updated.toString()).apply();showNotebook(index);}).show());
      }
      Button back=button("← Retour à "+NAMES[index]);root.addView(back);back.setOnClickListener(v->showPage(index));
    }
    private void editNotebookNote(int index,int position,JSONObject existing){
      LinearLayout form=new LinearLayout(this);form.setOrientation(1);form.setPadding(dp(8),dp(4),dp(8),dp(4));
      EditText title=new EditText(this);title.setSingleLine(true);title.setHint("Titre de la note");title.setText(existing==null?"":existing.optString("title",""));form.addView(title);
      EditText body=new EditText(this);body.setHint("Écris ta note ici…");body.setGravity(Gravity.TOP);body.setMinLines(6);body.setText(existing==null?"":existing.optString("body",""));form.addView(body);
      new AlertDialog.Builder(this).setTitle(existing==null?"Nouvelle note": "Modifier la note").setView(form).setNegativeButton("Annuler",null).setPositiveButton("Enregistrer",(d,w)->{
        String t=title.getText().toString().trim(),b=body.getText().toString().trim();if(t.isEmpty()&&b.isEmpty()){Toast.makeText(this,"Note vide : rien à enregistrer.",Toast.LENGTH_SHORT).show();return;}
        if(t.isEmpty())t="Note du "+new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm",java.util.Locale.FRANCE).format(new java.util.Date());
        JSONArray notes=readNotes(index),updated=new JSONArray();JSONObject saved=new JSONObject();try{saved=existing==null?new JSONObject():new JSONObject(existing.toString());saved.put("title",t);saved.put("body",b);saved.put("updatedAt",System.currentTimeMillis());}catch(Exception ignored){}
        for(int n=0;n<notes.length();n++){if(n==position)updated.put(saved);else updated.put(notes.opt(n));}
        if(position<0)updated.put(saved);
        securePreferences().edit().putString(notesKey(index),updated.toString()).apply();showNotebook(index);
      }).show();
    }
    private void shareNote(int from,String value){
      String clean=value.trim();if(clean.isEmpty()){Toast.makeText(this,"Écris une note avant de la transmettre.",Toast.LENGTH_SHORT).show();return;}
      String[] choices=new String[3];int k=0;for(int i=0;i<4;i++)if(i!=from)choices[k++]=NAMES[i];
      new AlertDialog.Builder(this).setTitle("Choisir une destination").setItems(choices,(d,w)->{
        int target=w>=from?w+1:w;
        new AlertDialog.Builder(this).setTitle("Confirmer le transfert sécurisé")
          .setMessage("De : "+NAMES[from]+"\\nVers : "+NAMES[target]+"\\n\\nAperçu :\\n"+(clean.length()>500?clean.substring(0,500)+"…":clean)+"\\n\\nCopie locale uniquement, sans envoi réseau. Confirmer ?")
          .setNegativeButton("Annuler",null).setPositiveButton("Confirmer",(dialog,which)->{
            String marker="[Transmis depuis "+NAMES[from]+"]\\n"+clean;
            String old=securePreferences().getString("note_"+KEYS[target],"");
            if(old.contains(marker)){Toast.makeText(this,"Contenu déjà présent dans "+NAMES[target]+".",Toast.LENGTH_SHORT).show();return;}
            securePreferences().edit().putString("note_"+KEYS[target],old+(old.isEmpty()?"":"\\n\\n")+marker)
              .putString("transfer_log",securePreferences().getString("transfer_log","")+"\\n"+System.currentTimeMillis()+"|"+NAMES[from]+"|"+NAMES[target]).apply();
            new AlertDialog.Builder(this).setTitle("Transfert effectué").setMessage("Copie ajoutée dans "+NAMES[target]+". L'original reste dans "+NAMES[from]+".").setPositiveButton("OK",null).show();
          }).show();
      }).show();
    }
    private void showSummary(){base("Bilan LeafVibe","Synthèse des notes locales — aucun diagnostic.");StringBuilder all=new StringBuilder();for(int i=0;i<4;i++){String n=securePreferences().getString("note_"+KEYS[i],"").trim();TextView t=text(NAMES[i]+"\n"+(n.isEmpty()?"Aucune note enregistrée.":n),14,Color.WHITE,false);t.setPadding(dp(12),dp(12),dp(12),dp(12));t.setBackground(bg(COLORS[i],12));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(10);root.addView(t,p);if(!n.isEmpty())all.append(NAMES[i]).append(": ").append(n).append("\n\n");}
      Button ask=button("Demander une conclusion à Llama");root.addView(ask);ask.setOnClickListener(v->{if(all.length()==0){Toast.makeText(this,"Ajoute d'abord une note dans au moins une page.",Toast.LENGTH_SHORT).show();return;}askLlama("À partir de ces notes volontairement partagées, prépare une synthèse prudente : besoins exprimés, ressources, points à clarifier, pistes utiles et pistes non prioritaires pour le moment. Cite les incertitudes. N'invente rien, ne diagnostique pas.\n\n"+all);});
      assistant=text("",14,0xFFDCE7EF,false);assistant.setPadding(dp(12),dp(12),dp(12),dp(12));assistant.setBackground(bg(0xFF1B2A3A,12));root.addView(assistant);Button back=button("← Accueil");root.addView(back);back.setOnClickListener(v->showHome());}
    private void showLeafInbox(){
      String history=securePreferences().getString("leaf_inbox_history","");
      if(history.trim().isEmpty()){new AlertDialog.Builder(this).setTitle("Boîte de réception Leaf").setMessage("Aucun message reçu pour le moment. Depuis LeafSoul, LeafPulse, LeafDream ou LeafExplore, utilise « Répondre » pour renvoyer un message à LeafVibe.").setPositiveButton("OK",null).show();return;}
      new AlertDialog.Builder(this).setTitle("Messages reçus des Leaf").setMessage(history).setNeutralButton("Effacer l'historique",(d,w)->securePreferences().edit().remove("leaf_inbox_history").apply()).setPositiveButton("Fermer",null).show();
    }
    private void showCouncil(){
      base("Discussion avec Lama","Écris naturellement dans un seul champ. Lama répond, complète l'analyse et suggère les Leaf adaptées.");
      TextView explain=text("Tu n'as plus besoin de remplir cinq champs. Décris simplement ta demande. Tu peux préciser le format souhaité, ou utiliser les boutons après la réponse.",14,Color.WHITE,false);root.addView(explain);
      EditText question=new EditText(this);question.setTextColor(Color.WHITE);question.setHintTextColor(0xFF8999A8);question.setHint("Écris ta question ou explique ce que tu souhaites faire…");question.setMinLines(4);question.setGravity(Gravity.TOP|Gravity.START);question.setPadding(dp(12),dp(12),dp(12),dp(12));question.setBackground(bg(0xFF1F3445,12));root.addView(question,new LinearLayout.LayoutParams(-1,-2));
      Spinner mode=new Spinner(this);mode.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Réponse normale","Explication détaillée","Exemples concrets","Plan d'action","Schéma / organigramme","Analyse et orientation vers les Leaf"}));root.addView(text("Option facultative : type de réponse",15,Color.WHITE,true));root.addView(mode);
      TextView status=text("Prêt. Lama sera sollicité uniquement lorsque tu appuieras sur Envoyer.",12,0xFF9EADBA,false);root.addView(status);
      TextView transcript=text(securePreferences().getString("council_history",""),14,0xFFDCE7EF,false);transcript.setPadding(dp(12),dp(12),dp(12),dp(12));transcript.setBackground(bg(0xFF1B2A3A,12));root.addView(transcript);
      Button start=button("Envoyer à Lama");root.addView(start);
      final String[] lastPrompt={securePreferences().getString("council_last_prompt","")};
      final String[] lastAnswer={securePreferences().getString("council_last_answer","")};
      final String[] lastComplete={""};
      start.setOnClickListener(v->{
        String raw=question.getText().toString().trim();if(raw.isEmpty()){question.setError("Écris ta question.");return;}
        String selected=String.valueOf(mode.getSelectedItem());
        runCouncilRequest(raw,selected,false,question,status,transcript,start,lastPrompt,lastAnswer,lastComplete);
      });
      LinearLayout actions=new LinearLayout(this);actions.setOrientation(1);root.addView(actions);
      Button detail=button("Approfondir la dernière réponse");actions.addView(detail);detail.setOnClickListener(v->{if(lastPrompt[0].isEmpty()||lastAnswer[0].isEmpty()){status.setText("Envoie d'abord une question à Lama.");return;}runCouncilRequest("Approfondis ta réponse précédente avec davantage d'explications, d'étapes et de limites : "+lastPrompt[0],"Explication détaillée",true,question,status,transcript,start,lastPrompt,lastAnswer,lastComplete);});
      Button examples=button("Donner des exemples concrets");actions.addView(examples);examples.setOnClickListener(v->{if(lastPrompt[0].isEmpty()){status.setText("Envoie d'abord une question à Lama.");return;}runCouncilRequest("Donne des exemples concrets et applicables pour : "+lastPrompt[0],"Exemples concrets",true,question,status,transcript,start,lastPrompt,lastAnswer,lastComplete);});
      Button plan=button("Créer un plan d'action");actions.addView(plan);plan.setOnClickListener(v->{if(lastPrompt[0].isEmpty()){status.setText("Envoie d'abord une question à Lama.");return;}runCouncilRequest("Transforme notre échange en plan d'action progressif, avec étapes et vérifications : "+lastPrompt[0],"Plan d'action",true,question,status,transcript,start,lastPrompt,lastAnswer,lastComplete);});
      Button diagram=button("Proposer un schéma");actions.addView(diagram);diagram.setOnClickListener(v->{if(lastPrompt[0].isEmpty()){status.setText("Envoie d'abord une question à Lama.");return;}runCouncilRequest("Représente la réponse sous forme de diagramme Mermaid, avec une courte explication : "+lastPrompt[0],"Schéma / organigramme",true,question,status,transcript,start,lastPrompt,lastAnswer,lastComplete);});
      Button transfer=button("Transférer la réponse vers une ou plusieurs Leaf");actions.addView(transfer);transfer.setOnClickListener(v->{if(lastComplete[0].isEmpty()){status.setText("Aucune réponse à transférer pour le moment.");return;}transmitToInstalledLeaf(lastComplete[0],"Réponse de Lama",lastPrompt[0],lastAnswer[0],"","");});
      Button clear=button("Effacer l'historique commun");actions.addView(clear);clear.setOnClickListener(v->{securePreferences().edit().remove("council_history").remove("council_last_prompt").remove("council_last_answer").apply();lastPrompt[0]="";lastAnswer[0]="";lastComplete[0]="";transcript.setText("Historique effacé.");status.setText("Nouvelle discussion prête.");});
      Button back=button("← Retour à LeafVibe");actions.addView(back);back.setOnClickListener(v->showHome());
      if(!lastAnswer[0].isEmpty())lastComplete[0]="Question : "+lastPrompt[0]+"\n\nRéponse de Lama :\n"+lastAnswer[0];
    }
    private void runCouncilRequest(String userText,String mode,boolean followUp,EditText question,TextView status,TextView transcript,Button start,String[] lastPrompt,String[] lastAnswer,String[] lastComplete){
      if(userText==null||userText.trim().isEmpty())return;
      try {
        android.net.Uri endpointUri=android.net.Uri.parse(getConfiguredEndpoint());
        if(isLoopbackHost(endpointUri.getHost()) && checkSelfPermission("com.termux.permission.RUN_COMMAND")!=android.content.pm.PackageManager.PERMISSION_GRANTED) {
          status.setText("Autorisation Android nécessaire : accepte « Exécuter des commandes dans Termux », puis appuie de nouveau sur Envoyer.");
          requestPermissions(new String[]{"com.termux.permission.RUN_COMMAND"},7401);
          return;
        }
      } catch(Exception configError) {
        status.setText("Configuration de Lama invalide : "+configError.getMessage());
        return;
      }
      start.setEnabled(false);status.setText("Connexion au moteur et génération de la réponse…");transcript.setText("Lama réfléchit à ta demande. La réponse apparaîtra ici.");
      worker.execute(()->{
        try{
          ensureLlamaReadyForDiscussion();
          String system="Tu es Lama, assistant conversationnel et coordinateur de LeafVibe. Tu dois toujours répondre directement à la demande en français, avec un contenu utile et suffisamment détaillé. Tu disposes de quatre applications de destination : LeafSoul pour émotions, besoins et vécu ; LeafPulse pour énergie, rythme, habitudes et organisation ; LeafDream pour idées, créativité et projets ; LeafExplore pour apprentissage, découverte, recherche et comparaison. Tu n'as pas accès automatiquement aux données de ces applications : ne prétends jamais les avoir consultées. Identifie la ou les destinations pertinentes et explique pourquoi. Termine par une ligne DESTINATIONS: suivie uniquement des noms exacts séparés par des virgules. Si l'utilisateur demande un schéma, produis un diagramme Mermaid dans un bloc de code et explique-le. N'affirme pas avoir fait une recherche Internet si tu n'as pas accès à une source.";
          String history=securePreferences().getString("council_history","");
          if(history.length()>9000)history=history.substring(history.length()-9000);
          String instruction=(followUp?"Poursuis la conversation précédente.\n":"Nouvelle question.\n")+"Historique récent :\n"+history+"\nDemande actuelle :\n"+userText+"\n\nFormat demandé : "+mode+"\nRéponds maintenant directement à l'utilisateur. Ajoute une section « Analyse et orientation » et termine par DESTINATIONS: [LeafSoul, LeafPulse, LeafDream et/ou LeafExplore].";
          String answer=callLlama(system,instruction);
          if(answer==null||answer.trim().isEmpty())throw new IOException("Le moteur a renvoyé une réponse vide.");
          String record="TOI : "+userText+"\n\nLAMA :\n"+answer+"\n\n——————————\n";
          String newHistory=history+record;if(newHistory.length()>16000)newHistory=newHistory.substring(newHistory.length()-16000);
          final String historyForUi=newHistory;
          String newPrompt=followUp?lastPrompt[0]:userText;
          securePreferences().edit().putString("council_history",newHistory).putString("council_last_prompt",newPrompt).putString("council_last_answer",answer).apply();
          String complete="Question : "+newPrompt+"\n\nRéponse de Lama :\n"+answer;
          runOnUiThread(()->{
            lastPrompt[0]=newPrompt;lastAnswer[0]=answer;lastComplete[0]=complete;
            transcript.setText(historyForUi);status.setText("Réponse reçue de Lama. Tu peux poursuivre, demander un schéma ou transférer.");
            start.setEnabled(true);
            java.util.ArrayList<String> targets=new java.util.ArrayList<>();
            String lower=answer.toLowerCase(java.util.Locale.ROOT);
            for(int i=0;i<NAMES.length;i++)if(lower.contains(NAMES[i].toLowerCase(java.util.Locale.ROOT)))targets.add(KEYS[i]);
            if(!targets.isEmpty()){
              String[] names=new String[targets.size()];for(int i=0;i<targets.size();i++)names[i]=NAMES[java.util.Arrays.asList(KEYS).indexOf(targets.get(i))];
              new AlertDialog.Builder(this).setTitle("Suggestions de Lama").setMessage(answer+"\n\nApplications proposées : "+java.util.Arrays.toString(names)+".").setNegativeButton("Continuer la discussion",null).setPositiveButton("Choisir les destinations",(d,w)->transmitToInstalledLeaf(complete,"Réponse de Lama",newPrompt,answer,"","")).show();
            }
          });
        }catch(Exception e){runOnUiThread(()->{status.setText("Échec de la réponse : "+e.getMessage());transcript.setText("Lama n'a pas répondu. Vérifie le serveur, l'adresse configurée et le journal Termux.");start.setEnabled(true);});}
      });
    }
    private void showClassifier(){
      base("Tri intelligent Leaf","Décris ou colle un texte. LeafVibe déterminera la ou les applications adaptées.");
      TextView explain=text("Le classement peut envoyer un même contenu vers plusieurs espaces s'il touche plusieurs sujets. Rien n'est envoyé avant la validation du résultat.",14,Color.WHITE,false);root.addView(explain);
      EditText source=new EditText(this);source.setTextColor(Color.WHITE);source.setHintTextColor(0xFF8999A8);source.setHint("Colle une idée, une note, un lien décrit, une découverte ou un projet…");source.setMinLines(5);source.setGravity(Gravity.TOP);source.setPadding(dp(12),dp(12),dp(12),dp(12));source.setBackground(bg(0xFF1F3445,12));root.addView(source,new LinearLayout.LayoutParams(-1,-2));
      TextView result=text("",14,0xFFDCE7EF,false);result.setPadding(dp(12),dp(12),dp(12),dp(12));result.setBackground(bg(0xFF1B2A3A,12));root.addView(result);
      Button sort=button("Analyser et proposer le classement");root.addView(sort);sort.setOnClickListener(v->{
        String value=source.getText().toString().trim();if(value.isEmpty()){Toast.makeText(this,"Ajoute d'abord un contenu à classer.",Toast.LENGTH_SHORT).show();return;}
        sort.setEnabled(false);result.setText("Analyse du contenu et recherche des Leaf adaptées…");
        worker.execute(()->{
          try{
            String instruction="Tu es le routeur de contenus de l'écosystème Leaf. Classe le contenu uniquement dans les applications pertinentes. LeafSoul = émotions, vécu personnel, besoins, introspection. LeafPulse = énergie, rythme, routines, habitudes, objectifs quotidiens et suivi. LeafDream = imagination, créativité, idées, envies, projets à inventer ou créer. LeafExplore = découvertes, apprentissages, centres d'intérêt, lieux, expériences, ressources et choses à explorer. Un contenu peut aller dans plusieurs applications si c'est réellement pertinent. Ne force jamais un classement. Réponds STRICTEMENT avec un objet JSON valide, sans markdown, de la forme {\"apps\":[\"soul\",\"pulse\"],\"reason\":\"raison courte\"}. Les seules valeurs autorisées sont soul, pulse, dream, explore. Si aucune ne convient, apps doit être [].";
            String raw=callLlama(instruction,"Classe ce contenu :\\n"+value);
            int a=raw.indexOf('{'),z=raw.lastIndexOf('}');if(a<0||z<a)throw new IOException("Réponse de classement non structurée : "+raw);
            JSONObject json=new JSONObject(raw.substring(a,z+1));JSONArray apps=json.optJSONArray("apps");if(apps==null)throw new IOException("La réponse ne contient pas la liste des applications.");
            java.util.LinkedHashSet<String> targets=new java.util.LinkedHashSet<>();for(int i=0;i<apps.length();i++){String key=apps.optString(i,"");for(String allowed:KEYS)if(allowed.equals(key))targets.add(key);}
            String reason=json.optString("reason","Classement proposé par LeafVibe.");
            StringBuilder report=new StringBuilder("Classement proposé :\\n");
            if(targets.isEmpty())report.append("Aucune application Leaf actuelle ne correspond clairement. Aucun enregistrement effectué.\\n");
            else for(String key:targets){int idx=java.util.Arrays.asList(KEYS).indexOf(key);report.append("• ").append(NAMES[idx]).append("\\n");}
            report.append("\\nAucun contenu n'est encore transféré.");
            report.append("\\n\\nPourquoi : ").append(reason);
            String shown=report.toString();runOnUiThread(()->{
              result.setText(shown);sort.setEnabled(true);
              if(!targets.isEmpty()){
                StringBuilder destinations=new StringBuilder();for(String key:targets){if(destinations.length()>0)destinations.append(", ");destinations.append(NAMES[java.util.Arrays.asList(KEYS).indexOf(key)]);}
                new AlertDialog.Builder(this).setTitle("Confirmer le classement")
                  .setMessage("Destination(s) : "+destinations+"\\n\\nAperçu :\\n"+(value.length()>500?value.substring(0,500)+"…":value)+"\\n\\nCopie dans les notes locales uniquement. Aucun transfert réseau. Confirmer ?")
                  .setNegativeButton("Annuler",null).setPositiveButton("Confirmer",(dialog,which)->{
                    String log=securePreferences().getString("transfer_log","");
                    android.content.SharedPreferences.Editor edit=securePreferences().edit();
                    for(String key:targets){
                      int idx=java.util.Arrays.asList(KEYS).indexOf(key);String marker="[Classé depuis LeafVibe]\\n"+value;
                      String existing=securePreferences().getString("note_"+key,"");
                      if(!existing.contains(marker))edit.putString("note_"+key,existing+(existing.isEmpty()?"":"\\n\\n")+marker);
                      log+=(log.isEmpty()?"":"\\n")+System.currentTimeMillis()+"|LeafVibe|"+NAMES[idx];
                    }
                    edit.putString("transfer_log",log).apply();result.setText(shown+"\\n\\nTransfert confirmé et enregistré.");
                  }).show();
              }
            });
          }catch(Exception e){runOnUiThread(()->{result.setText("Le classement automatique n'a pas abouti. Vérifie le serveur Llama et réessaie.\\n"+e.getMessage());sort.setEnabled(true);});}
        });
      });
      Button back=button("← Retour à LeafVibe");root.addView(back);back.setOnClickListener(v->showHome());
    }
    /** Start the on-device Termux llama-server only when the four-Leaf discussion is explicitly launched. */
    private void ensureLlamaReadyForDiscussion() throws Exception {
      String endpoint=getConfiguredEndpoint();
      android.net.Uri uri=android.net.Uri.parse(endpoint);
      String host=uri.getHost();
      boolean local=isLoopbackHost(host);
      if(isLlamaHealthy(endpoint))return;
      if(!local)throw new IOException("Le serveur distant n'est pas joignable. Vérifie le PC et son réseau.");
      if(checkSelfPermission("com.termux.permission.RUN_COMMAND")!=android.content.pm.PackageManager.PERMISSION_GRANTED) {
        throw new IOException("Autorise LeafVibe à exécuter des commandes dans Termux : Paramètres Android > Applications > LeafVibe > Autorisations > Autorisations supplémentaires > « Exécuter des commandes dans Termux ». Vérifie aussi allow-external-apps=true dans Termux.");
      }
      Intent command=new Intent("com.termux.RUN_COMMAND");
      command.setClassName("com.termux","com.termux.app.RunCommandService");
      command.putExtra("com.termux.RUN_COMMAND_PATH","/data/data/com.termux/files/home/bin/leaf-lama-start.sh");
      command.putExtra("com.termux.RUN_COMMAND_WORKDIR","/data/data/com.termux/files/home");
      command.putExtra("com.termux.RUN_COMMAND_BACKGROUND",true);
      command.putExtra("com.termux.RUN_COMMAND_COMMAND_LABEL","Démarrer Lama pour LeafVibe");
      command.putExtra("com.termux.RUN_COMMAND_COMMAND_DESCRIPTION","Démarre llama.cpp local uniquement à la demande.");
      try { startService(command); }
      catch(Exception e) { throw new IOException("Termux n'a pas accepté la commande. Vérifie Termux, RUN_COMMAND et allow-external-apps=true.",e); }
      long deadline=System.currentTimeMillis()+90000L;
      while(System.currentTimeMillis()<deadline) {
        if(isLlamaHealthy(endpoint))return;
        Thread.sleep(1000L);
      }
      throw new IOException("Lama n'a pas répondu après 90 secondes. Ouvre Termux et consulte ~/leaf-lama.log.");
    }
    private boolean isLlamaHealthy(String endpoint) {
      HttpURLConnection connection=null;
      try {
        android.net.Uri uri=android.net.Uri.parse(endpoint);
        android.net.Uri health=uri.buildUpon().encodedPath("/health").clearQuery().fragment(null).build();
        connection=openLlamaConnection(health.toString());
        connection.setRequestMethod("GET");connection.setConnectTimeout(1500);connection.setReadTimeout(1500);
        int code=connection.getResponseCode();
        return code>=200&&code<300;
      } catch(Exception ignored) { return false; }
      finally { if(connection!=null)connection.disconnect(); }
    }
    /** Explicit connection check only: GET /health does not start a chat or generate a reply. */
    private void testLlamaConnection(){
      new AlertDialog.Builder(this).setTitle("Test réel de Lama").setMessage("Ce test envoie une vraie question au modèle et vérifie qu'une réponse est générée, pas seulement que le serveur est joignable.").setNegativeButton("Annuler",null).setPositiveButton("Tester maintenant",(d,w)->{
        worker.execute(()->{
          String message;
          try{
            ensureLlamaReadyForDiscussion();
            String answer=callLlama("Tu es Lama, assistant de LeafVibe. Réponds brièvement en français.","Réponds exactement : « Lama fonctionne et peut répondre dans LeafVibe. »");
            if(answer==null||answer.trim().isEmpty())throw new IOException("Réponse vide du modèle.");
            message="TEST COMPLET RÉUSSI\n\nLe serveur a reçu une question et le modèle a généré cette réponse :\n\n"+answer+"\n\nTu peux maintenant ouvrir la discussion commune.";
          }catch(Exception e){message="TEST DE GÉNÉRATION ÉCHOUÉ\n\n"+e.getMessage()+"\n\nVérifie l'adresse configurée et le journal ~/leaf-lama.log dans Termux.";}
          final String result=message;
          runOnUiThread(()->new AlertDialog.Builder(this).setTitle("Test réel de Lama").setMessage(result).setPositiveButton("OK",null).show());
        });
      }).show();
    }

    private String callLlama(String system,String prompt)throws Exception{
      String endpoint=getConfiguredEndpoint();
      HttpURLConnection c=openLlamaConnection(endpoint);
      try{
        c.setRequestMethod("POST");c.setConnectTimeout(7000);c.setReadTimeout(90000);c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");
        JSONObject body=new JSONObject();body.put("model","local");JSONArray messages=new JSONArray();
        messages.put(new JSONObject().put("role","system").put("content",system+" Réponds en français."));
        messages.put(new JSONObject().put("role","user").put("content",prompt));body.put("messages",messages);body.put("temperature",0.55);
        try(OutputStream out=c.getOutputStream()){out.write(body.toString().getBytes(StandardCharsets.UTF_8));}
        int code=c.getResponseCode();InputStream in=code<400?c.getInputStream():c.getErrorStream();ByteArrayOutputStream bytes=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)bytes.write(buf,0,n);
        JSONObject response=new JSONObject(new String(bytes.toByteArray(),StandardCharsets.UTF_8));
        if(code>=400)throw new IOException("HTTP "+code+" : "+response.optString("error",response.toString()));
        return response.getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content","Réponse vide.");
      }finally{c.disconnect();}
    }
    private boolean isLoopbackHost(String host) {
      if(host==null)return false;
      String value=host.replace("[","").replace("]","");
      return "localhost".equalsIgnoreCase(value)||"127.0.0.1".equals(value)||"::1".equals(value);
    }
    /** HTTP on a remote endpoint is accepted only for a literal private/link-local IP on a trusted LAN. */
    private boolean isPrivateLanHost(String host) {
      if(host==null)return false;
      String value=host.replace("[","").replace("]","");
      if(!(value.matches("[0-9.]+")||value.contains(":")))return false;
      try {
        java.net.InetAddress address=java.net.InetAddress.getByName(value);
        return address.isSiteLocalAddress()||address.isLinkLocalAddress();
      } catch(Exception ignored) { return false; }
    }
    private boolean isAllowedLlamaEndpoint(String endpoint) {
      if(endpoint==null||endpoint.trim().isEmpty())return false;
      android.net.Uri uri=android.net.Uri.parse(endpoint.trim());
      String scheme=uri.getScheme(),host=uri.getHost();
      if(host==null||uri.getUserInfo()!=null||uri.getFragment()!=null)return false;
      if("https".equalsIgnoreCase(scheme))return true;
      return "http".equalsIgnoreCase(scheme)&&(isLoopbackHost(host)||isPrivateLanHost(host));
    }
    private String getConfiguredEndpoint() throws IOException {
      String endpoint=securePreferences().getString("llama_url","").trim();
      if(endpoint.isEmpty()) endpoint="http://127.0.0.1:8080";
      if(!isAllowedLlamaEndpoint(endpoint))
        throw new IOException("Adresse refusée. Utilise HTTPS, localhost, ou une adresse IP privée du réseau local (192.168.x.x, 10.x.x.x ou 172.16 à 172.31.x.x).");
      android.net.Uri parsed=android.net.Uri.parse(endpoint);
      String path=parsed.getEncodedPath();
      if(path==null||path.isEmpty()||"/".equals(path)||"/health".equals(path)||"/v1".equals(path))
        endpoint=parsed.buildUpon().encodedPath("/v1/chat/completions").build().toString();
      else if(path.endsWith("/"))
        endpoint=parsed.buildUpon().encodedPath(path.substring(0,path.length()-1)).build().toString();
      return endpoint;
    }
    private HttpURLConnection openLlamaConnection(String endpoint) throws IOException {
      URL url=new URL(endpoint);
      // Loopback addresses target a server running on this same phone (for example Termux).
      // Do not bind these requests to Wi-Fi or cellular Network.openConnection().
      android.net.Uri uri=android.net.Uri.parse(endpoint);
      String host=uri.getHost();
      if ("localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host) || "::1".equals(host)) {
        return (HttpURLConnection) url.openConnection();
      }
      String mode=securePreferences().getString("network_mode","wifi");
      if("manual".equals(mode)) return (HttpURLConnection)url.openConnection();
      ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
      if(cm==null) throw new IOException("Gestionnaire réseau Android indisponible.");
      int transport="mobile".equals(mode)?NetworkCapabilities.TRANSPORT_CELLULAR:NetworkCapabilities.TRANSPORT_WIFI;
      for(Network network:cm.getAllNetworks()){
        NetworkCapabilities caps=cm.getNetworkCapabilities(network);
        if(caps!=null&&caps.hasTransport(transport)) return (HttpURLConnection)network.openConnection(url);
      }
      throw new IOException("Aucun réseau "+("mobile".equals(mode)?"mobile":"Wi-Fi")+" disponible. Active ce réseau dans les réglages Android puis réessaie.");
    }
    private void configureLlama(){
      LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(8),dp(4),dp(8),dp(4));
      TextView info=text("Pour Termux sur ce téléphone, saisis simplement http://127.0.0.1:8080. LeafVibe ajoute automatiquement /v1/chat/completions. Autorise aussi « Exécuter des commandes dans Termux » dans les autorisations Android de LeafVibe et active allow-external-apps=true dans ~/.termux/termux.properties. Pour un serveur sur PC, saisis son IP privée et le port 8080. N'expose jamais le serveur sur Internet.",13,0xFF334455,false);panel.addView(info);
      RadioGroup modes=new RadioGroup(this);modes.setOrientation(RadioGroup.VERTICAL);
      RadioButton wifi=new RadioButton(this);wifi.setText("Wi-Fi — privilégier le Wi-Fi");wifi.setId(View.generateViewId());modes.addView(wifi);
      RadioButton mobile=new RadioButton(this);mobile.setText("Données mobiles — autoriser le réseau mobile");mobile.setId(View.generateViewId());modes.addView(mobile);
      RadioButton manual=new RadioButton(this);manual.setText("Adresse personnalisée — serveur local ou distant");manual.setId(View.generateViewId());modes.addView(manual);panel.addView(modes);
      EditText url=new EditText(this);url.setSingleLine(true);url.setHint("https://serveur.example/v1/chat/completions");url.setText(securePreferences().getString("llama_url",""));panel.addView(url);
      String saved=securePreferences().getString("network_mode","wifi");modes.check("mobile".equals(saved)?mobile.getId():"manual".equals(saved)?manual.getId():wifi.getId());
      url.setEnabled(true);
      new AlertDialog.Builder(this).setTitle("Connexion IA LeafVibe").setView(panel).setNegativeButton("Annuler",null).setPositiveButton("Enregistrer",(d,w)->{
        int selected=modes.getCheckedRadioButtonId();String mode=selected==mobile.getId()?"mobile":selected==manual.getId()?"manual":"wifi";
        String endpoint=url.getText().toString().trim();
        android.net.Uri parsed=android.net.Uri.parse(endpoint);String scheme=parsed.getScheme(),host=parsed.getHost();
          if(!isAllowedLlamaEndpoint(endpoint)){Toast.makeText(this,"Adresse refusée : utilise HTTPS, localhost ou une IP privée du réseau local (pas d'adresse Internet en HTTP).",Toast.LENGTH_LONG).show();return;}
        android.content.SharedPreferences.Editor edit=securePreferences().edit().putString("network_mode",mode);
        edit.putString("llama_url",endpoint);
        edit.apply();
        Toast.makeText(this,"Préférence de connexion enregistrée.",Toast.LENGTH_SHORT).show();
      }).show();
    }
    private void askLlama(String prompt){if(assistant!=null)assistant.setText("Llama : connexion en cours…");worker.execute(()->{String result;HttpURLConnection c=null;try{String endpoint=getConfiguredEndpoint();JSONObject body=new JSONObject();body.put("model","local");JSONArray messages=new JSONArray();messages.put(new JSONObject().put("role","system").put("content","Tu es l'assistant local de LeafVibe. Réponds en français, avec prudence et bienveillance. Ne pose jamais de diagnostic médical. Sépare faits, hypothèses et suggestions."));messages.put(new JSONObject().put("role","user").put("content",prompt));body.put("messages",messages);body.put("temperature",0.4);c=openLlamaConnection(endpoint);c.setRequestMethod("POST");c.setConnectTimeout(5000);c.setReadTimeout(60000);c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");try(OutputStream out=c.getOutputStream()){out.write(body.toString().getBytes(StandardCharsets.UTF_8));}int code=c.getResponseCode();InputStream in=code<400?c.getInputStream():c.getErrorStream();ByteArrayOutputStream bytes=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)bytes.write(buf,0,n);JSONObject response=new JSONObject(new String(bytes.toByteArray(),StandardCharsets.UTF_8));result=code>=400?"Erreur serveur "+code+": "+response.optString("error",response.toString()):response.getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content","Réponse vide.");}catch(Exception e){result="Llama n'est pas joignable. Vérifie que le serveur llama.cpp est démarré, que l'adresse est correcte et que le téléphone peut y accéder. Détail : "+e.getMessage();}finally{if(c!=null)c.disconnect();}final String answer=result;runOnUiThread(()->{if(assistant!=null)assistant.setText(answer);else new AlertDialog.Builder(this).setTitle("Réponse Llama").setMessage(answer).setPositiveButton("OK",null).show();});});}
    @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults){
      super.onRequestPermissionsResult(requestCode,permissions,grantResults);
      if(requestCode==7401){
        boolean granted=grantResults.length>0&&grantResults[0]==android.content.pm.PackageManager.PERMISSION_GRANTED;
        Toast.makeText(this,granted?"Autorisation Termux accordée. Appuie de nouveau sur Envoyer.":"Autorisation Termux non accordée. Vérifie les autorisations Android de LeafVibe.",Toast.LENGTH_LONG).show();
      }
    }
    @Override protected void onDestroy(){super.onDestroy();worker.shutdownNow();}
}
