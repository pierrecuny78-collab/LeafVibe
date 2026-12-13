package com.leafvibe.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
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
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xFF0F1B2B);getWindow().setNavigationBarColor(0xFF0F1B2B);showHome();}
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
      Button llama=button("Configurer / tester Llama local");root.addView(llama);llama.setOnClickListener(v->configureLlama());
      Button classify=button("Classer automatiquement un contenu dans les Leaf");root.addView(classify);classify.setOnClickListener(v->showClassifier());
      TextView privacy=text("Notes conservées localement sur ce téléphone. Aucun transfert sans action de ta part.",12,0xFF9EADBA,false);privacy.setPadding(0,dp(16),0,0);root.addView(privacy);
    }
    private void showPage(int index){
      current=index;base(NAMES[index],SUBS[index]);
      LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);ImageView icon=new ImageView(this);icon.setImageResource(ICONS[index]);top.addView(icon,new LinearLayout.LayoutParams(dp(52),dp(52)));root.addView(top);
      TextView guide=text("Actions principales pour faire le point",18,Color.WHITE,true);guide.setPadding(0,dp(16),0,dp(8));root.addView(guide);
      String[] quick;
      if(index==0)quick=new String[]{"Identifier mon émotion","Repérer mes besoins","Comprendre une situation","Trouver une petite aide"};
      else if(index==1)quick=new String[]{"Faire le point sur mon énergie","Repérer ce qui me ressource","Choisir une petite action","Préparer une pause"};
      else if(index==2)quick=new String[]{"Déposer une idée","Clarifier un projet","Imaginer une possibilité","Définir un premier pas"};
      else quick=new String[]{"Choisir une découverte","Explorer un centre d'intérêt","Repérer une aptitude","Préparer une expérience"};
      for(String q:quick){Button b=button(q);root.addView(b);b.setOnClickListener(v->{note.append((note.length()>0?"\n\n":"")+q+"\n");note.requestFocus();});}
      Button notebook=button("Carnet de notes — créer, retrouver et modifier");root.addView(notebook);notebook.setOnClickListener(v->showNotebook(index));
      TextView label=text("Ma note — écris ou dicte avec le clavier vocal",16,Color.WHITE,true);label.setPadding(0,dp(18),0,dp(8));root.addView(label);
      note=new EditText(this);note.setTextColor(Color.WHITE);note.setHintTextColor(0xFF8999A8);note.setHint(prompts[index]);note.setGravity(Gravity.TOP|Gravity.START);note.setMinLines(4);note.setPadding(dp(12),dp(12),dp(12),dp(12));note.setBackground(bg(0xFF1F3445,12));note.setText(getPreferences(0).getString("note_"+KEYS[index],""));root.addView(note,new LinearLayout.LayoutParams(-1,-2));
      Button save=button("Enregistrer ma note");root.addView(save);save.setOnClickListener(v->{getPreferences(0).edit().putString("note_"+KEYS[index],note.getText().toString()).apply();Toast.makeText(this,"Note enregistrée sur cet appareil",Toast.LENGTH_SHORT).show();});
      Button ask=button("Demander à Llama d'analyser cette note");root.addView(ask);ask.setOnClickListener(v->{getPreferences(0).edit().putString("note_"+KEYS[index],note.getText().toString()).apply();askLlama("Analyse cette note dans le contexte de "+NAMES[index]+". Distingue faits, ressentis, hypothèses et questions ouvertes. Ne pose aucun diagnostic. Propose des pistes facultatives.\n\n"+note.getText());});
      Button go=button("Transmettre cette note à un autre espace");root.addView(go);go.setOnClickListener(v->shareNote(index,note.getText().toString()));
      assistant=text("",14,0xFFDCE7EF,false);assistant.setPadding(dp(12),dp(12),dp(12),dp(12));assistant.setBackground(bg(0xFF1B2A3A,12));root.addView(assistant);
      Button back=button("← Retour à LeafVibe");root.addView(back);back.setOnClickListener(v->showHome());
    }
    private String notesKey(int index){return "notes_"+KEYS[index];}
    private JSONArray readNotes(int index){
      try{return new JSONArray(getPreferences(0).getString(notesKey(index),"[]"));}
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
        Button entry=button(title+"\\n"+(body.length()>90?body.substring(0,90)+"…":body));root.addView(entry);entry.setOnClickListener(v->editNotebookNote(index,pos,item));
        entry.setOnLongClickListener(v->{new AlertDialog.Builder(this).setTitle("Supprimer cette note ?").setMessage(title).setNegativeButton("Annuler",null).setPositiveButton("Supprimer",(d,w)->{JSONArray currentNotes=readNotes(index);JSONArray updated=new JSONArray();for(int n=0;n<currentNotes.length();n++)if(n!=pos)updated.put(currentNotes.opt(n));getPreferences(0).edit().putString(notesKey(index),updated.toString()).apply();showNotebook(index);}).show();return true;});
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
        JSONArray notes=readNotes(index),updated=new JSONArray();JSONObject saved=new JSONObject();try{saved.put("title",t);saved.put("body",b);saved.put("updatedAt",System.currentTimeMillis());}catch(Exception ignored){}
        for(int n=0;n<notes.length();n++){if(n==position)updated.put(saved);else updated.put(notes.opt(n));}
        if(position<0)updated.put(saved);
        getPreferences(0).edit().putString(notesKey(index),updated.toString()).apply();showNotebook(index);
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
            String old=getPreferences(0).getString("note_"+KEYS[target],"");
            if(old.contains(marker)){Toast.makeText(this,"Contenu déjà présent dans "+NAMES[target]+".",Toast.LENGTH_SHORT).show();return;}
            getPreferences(0).edit().putString("note_"+KEYS[target],old+(old.isEmpty()?"":"\\n\\n")+marker)
              .putString("transfer_log",getPreferences(0).getString("transfer_log","")+"\\n"+System.currentTimeMillis()+"|"+NAMES[from]+"|"+NAMES[target]).apply();
            new AlertDialog.Builder(this).setTitle("Transfert effectué").setMessage("Copie ajoutée dans "+NAMES[target]+". L'original reste dans "+NAMES[from]+".").setPositiveButton("OK",null).show();
          }).show();
      }).show();
    }
    private void showSummary(){base("Bilan LeafVibe","Synthèse des notes locales — aucun diagnostic.");StringBuilder all=new StringBuilder();for(int i=0;i<4;i++){String n=getPreferences(0).getString("note_"+KEYS[i],"").trim();TextView t=text(NAMES[i]+"\n"+(n.isEmpty()?"Aucune note enregistrée.":n),14,Color.WHITE,false);t.setPadding(dp(12),dp(12),dp(12),dp(12));t.setBackground(bg(COLORS[i],12));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(10);root.addView(t,p);if(!n.isEmpty())all.append(NAMES[i]).append(": ").append(n).append("\n\n");}
      Button ask=button("Demander une conclusion à Llama");root.addView(ask);ask.setOnClickListener(v->{if(all.length()==0){Toast.makeText(this,"Ajoute d'abord une note dans au moins une page.",Toast.LENGTH_SHORT).show();return;}askLlama("À partir de ces notes volontairement partagées, prépare une synthèse prudente : besoins exprimés, ressources, points à clarifier, pistes utiles et pistes non prioritaires pour le moment. Cite les incertitudes. N'invente rien, ne diagnostique pas.\n\n"+all);});
      assistant=text("",14,0xFFDCE7EF,false);assistant.setPadding(dp(12),dp(12),dp(12),dp(12));assistant.setBackground(bg(0xFF1B2A3A,12));root.addView(assistant);Button back=button("← Accueil");root.addView(back);back.setOnClickListener(v->showHome());}
    private void showCouncil(){
      base("Conversation commune","Les quatre assistants échangent à tour de rôle avec le même contexte.");
      TextView explain=text("Écris un sujet ou une situation. LeafSoul, LeafPulse, LeafDream et LeafExplore répondront chacun à leur tour. Tu peux conserver l'échange dans l'historique partagé.",14,Color.WHITE,false);root.addView(explain);
      EditText topic=new EditText(this);topic.setTextColor(Color.WHITE);topic.setHintTextColor(0xFF8999A8);topic.setHint("Quel sujet veux-tu leur soumettre ?");topic.setMinLines(3);topic.setGravity(Gravity.TOP);topic.setBackground(bg(0xFF1F3445,12));root.addView(topic,new LinearLayout.LayoutParams(-1,-2));
      TextView transcript=text(getPreferences(0).getString("council_history",""),14,0xFFDCE7EF,false);transcript.setPadding(dp(12),dp(12),dp(12),dp(12));transcript.setBackground(bg(0xFF1B2A3A,12));root.addView(transcript);
      Button start=button("Lancer une discussion à quatre");root.addView(start);start.setOnClickListener(v->{String subject=topic.getText().toString().trim();if(subject.isEmpty()){Toast.makeText(this,"Écris d'abord un sujet.",Toast.LENGTH_SHORT).show();return;}start.setEnabled(false);transcript.setText("Les quatre Leaf préparent leurs réponses…");runCouncil(subject,transcript,start);});
      Button clear=button("Effacer l'historique commun");root.addView(clear);clear.setOnClickListener(v->{getPreferences(0).edit().remove("council_history").apply();transcript.setText("Historique effacé.");});
      Button back=button("← Retour à LeafVibe");root.addView(back);back.setOnClickListener(v->showHome());
    }
    private void runCouncil(String subject,TextView output,Button start){
      worker.execute(()->{
        String history=getPreferences(0).getString("council_history","");
        StringBuilder round=new StringBuilder("Sujet : ").append(subject).append("\\n\\n");
        String[] roles={
          "Tu es LeafSoul : concentre-toi sur les émotions exprimées, les besoins et le vécu, sans diagnostic.",
          "Tu es LeafPulse : examine le rythme, l'énergie, les habitudes et les contraintes concrètes.",
          "Tu es LeafDream : explore les idées, les envies, les possibilités créatives et les projets.",
          "Tu es LeafExplore : propose des pistes d'exploration, expériences simples et prochaines étapes."
        };
        String[] names={"LeafSoul","LeafPulse","LeafDream","LeafExplore"};
        for(int i=0;i<4;i++){
          try{
            String context=history.length()>5000?history.substring(history.length()-5000):history;
            String prompt="Sujet de la discussion : "+subject+"\\n\\nHistorique récent :\\n"+context+"\\n\\nÉchanges de ce tour :\\n"+round+"\\nRéponds en tant que "+names[i]+". Réagis aux éléments déjà apportés par les autres, complète sans répéter, pose au plus une question utile et termine par une suggestion concrète. Reste prudent et bienveillant. Ne pose aucun diagnostic.";
            String answer=callLlama(roles[i],prompt);
            round.append(names[i]).append(" : ").append(answer).append("\\n\\n");
            final String partial=round.toString();
            runOnUiThread(()->output.setText(partial));
          }catch(Exception e){
            round.append(names[i]).append(" : indisponible (").append(e.getMessage()).append(").\\n\\n");
          }
        }
        String complete=history+round.toString()+"\\n——————————\\n";
        getPreferences(0).edit().putString("council_history",complete).apply();
        runOnUiThread(()->{output.setText(complete);start.setEnabled(true);});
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
                    String log=getPreferences(0).getString("transfer_log","");
                    android.content.SharedPreferences.Editor edit=getPreferences(0).edit();
                    for(String key:targets){
                      int idx=java.util.Arrays.asList(KEYS).indexOf(key);String marker="[Classé depuis LeafVibe]\\n"+value;
                      String existing=getPreferences(0).getString("note_"+key,"");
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
    private String callLlama(String system,String prompt)throws Exception{
      String endpoint=getPreferences(0).getString("llama_url","http://127.0.0.1:8080/v1/chat/completions");
      HttpURLConnection c=(HttpURLConnection)new URL(endpoint).openConnection();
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
    private void configureLlama(){
      LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(8),dp(4),dp(8),dp(4));
      TextView info=text("Choisis comment LeafVibe accède au moteur IA. Android utilise le réseau actif (Wi-Fi ou données mobiles). Pour un serveur distant, renseigne son adresse HTTPS.",13,0xFF334455,false);panel.addView(info);
      RadioGroup modes=new RadioGroup(this);modes.setOrientation(RadioGroup.VERTICAL);
      RadioButton wifi=new RadioButton(this);wifi.setText("Wi-Fi — privilégier le Wi-Fi");wifi.setId(View.generateViewId());modes.addView(wifi);
      RadioButton mobile=new RadioButton(this);mobile.setText("Données mobiles — autoriser le réseau mobile");mobile.setId(View.generateViewId());modes.addView(mobile);
      RadioButton manual=new RadioButton(this);manual.setText("Adresse personnalisée — serveur local ou distant");manual.setId(View.generateViewId());modes.addView(manual);panel.addView(modes);
      EditText url=new EditText(this);url.setSingleLine(true);url.setHint("https://serveur.example/v1/chat/completions");url.setText(getPreferences(0).getString("llama_url","http://127.0.0.1:8080/v1/chat/completions"));panel.addView(url);
      String saved=getPreferences(0).getString("network_mode","wifi");modes.check("mobile".equals(saved)?mobile.getId():"manual".equals(saved)?manual.getId():wifi.getId());
      modes.setOnCheckedChangeListener((g,id)->url.setEnabled(id==manual.getId()));
      url.setEnabled("manual".equals(saved));
      new AlertDialog.Builder(this).setTitle("Connexion IA LeafVibe").setView(panel).setNegativeButton("Annuler",null).setPositiveButton("Enregistrer",(d,w)->{
        int selected=modes.getCheckedRadioButtonId();String mode=selected==mobile.getId()?"mobile":selected==manual.getId()?"manual":"wifi";
        String endpoint=url.getText().toString().trim();
        if("manual".equals(mode)){
          android.net.Uri parsed=android.net.Uri.parse(endpoint);String scheme=parsed.getScheme(),host=parsed.getHost();
          boolean https="https".equalsIgnoreCase(scheme);
          boolean localHttp="http".equalsIgnoreCase(scheme)&&host!=null&&(host.equals("localhost")||host.equals("127.0.0.1")||host.startsWith("192.168.")||host.startsWith("10.")||host.matches("172\\.(1[6-9]|2[0-9]|3[01])\\..*"));
          if(host==null||(!https&&!localHttp)){Toast.makeText(this,"Adresse refusée : utilise HTTPS, ou HTTP uniquement sur ton réseau local.",Toast.LENGTH_LONG).show();return;}
        }
        android.content.SharedPreferences.Editor edit=getPreferences(0).edit().putString("network_mode",mode);
        if("manual".equals(mode))edit.putString("llama_url",endpoint);
        edit.apply();
        Toast.makeText(this,"Préférence de connexion enregistrée.",Toast.LENGTH_SHORT).show();
      }).show();
    }
    private void askLlama(String prompt){if(assistant!=null)assistant.setText("Llama : connexion en cours…");String endpoint=getPreferences(0).getString("llama_url","http://127.0.0.1:8080/v1/chat/completions");worker.execute(()->{String result;HttpURLConnection c=null;try{JSONObject body=new JSONObject();body.put("model","local");JSONArray messages=new JSONArray();messages.put(new JSONObject().put("role","system").put("content","Tu es l'assistant local de LeafVibe. Réponds en français, avec prudence et bienveillance. Ne pose jamais de diagnostic médical. Sépare faits, hypothèses et suggestions."));messages.put(new JSONObject().put("role","user").put("content",prompt));body.put("messages",messages);body.put("temperature",0.4);c=(HttpURLConnection)new URL(endpoint).openConnection();c.setRequestMethod("POST");c.setConnectTimeout(5000);c.setReadTimeout(60000);c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");try(OutputStream out=c.getOutputStream()){out.write(body.toString().getBytes(StandardCharsets.UTF_8));}int code=c.getResponseCode();InputStream in=code<400?c.getInputStream():c.getErrorStream();ByteArrayOutputStream bytes=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)bytes.write(buf,0,n);JSONObject response=new JSONObject(new String(bytes.toByteArray(),StandardCharsets.UTF_8));result=code>=400?"Erreur serveur "+code+": "+response.optString("error",response.toString()):response.getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content","Réponse vide.");}catch(Exception e){result="Llama n'est pas joignable. Vérifie que le serveur llama.cpp est démarré, que l'adresse est correcte et que le téléphone peut y accéder. Détail : "+e.getMessage();}finally{if(c!=null)c.disconnect();}final String answer=result;runOnUiThread(()->{if(assistant!=null)assistant.setText(answer);else new AlertDialog.Builder(this).setTitle("Réponse Llama").setMessage(answer).setPositiveButton("OK",null).show();});});}
    @Override protected void onDestroy(){super.onDestroy();worker.shutdownNow();}
}
