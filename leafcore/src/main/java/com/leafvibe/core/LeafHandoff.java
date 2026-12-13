package com.leafvibe.core;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.EditText;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Explicit, local-first text exchange between Leaf applications. */
public final class LeafHandoff {
    private static final int MAX_CHARS = 10000;
    private static final int MAX_MESSAGES = 100;
    private static final String HISTORY = "leaf_exchange_history_v1";
    private LeafHandoff() {}

    public static void share(Activity activity, String source, String rawText) {
        String value = rawText == null ? "" : rawText.trim();
        if (value.isEmpty()) {
            Toast.makeText(activity, "Écris ou sélectionne un contenu avant de le partager.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (value.length() > MAX_CHARS) value = value.substring(0, MAX_CHARS);
        final String shareValue = value;
        String[][] targets = {
            {"LeafVibe", "com.leafvibe.app"},
            {"LeafSoul", "com.leafvibe.soul"},
            {"LeafPulse", "com.leafvibe.pulse"},
            {"LeafDream", "com.leafvibe.dream"},
            {"LeafExplore", "com.leafvibe.explore"}
        };
        java.util.ArrayList<String> labels = new java.util.ArrayList<>();
        java.util.ArrayList<String> packages = new java.util.ArrayList<>();
        for (String[] target : targets) {
            if (target[1].equals(activity.getPackageName())) continue;
            try {
                activity.getPackageManager().getApplicationInfo(target[1], 0);
                labels.add("Envoyer vers " + target[0]);
                packages.add(target[1]);
            } catch (android.content.pm.PackageManager.NameNotFoundException ignored) { }
        }
        labels.add("Partager avec une autre application…");
        packages.add("");
        new AlertDialog.Builder(activity)
            .setTitle("À qui transmettre ce contenu ?")
            .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                String targetPackage = packages.get(which);
                String targetName = targetPackage.isEmpty() ? "Application externe" : appName(targetPackage);
                remember(activity, source, targetName, shareValue, "envoyé");
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("text/plain");
                send.putExtra(Intent.EXTRA_SUBJECT, source + " • message Leaf");
                send.putExtra(Intent.EXTRA_TEXT, "Message depuis " + source + " :\n\n" + shareValue);
                try {
                    if (targetPackage.isEmpty()) activity.startActivity(Intent.createChooser(send, "Partager ce contenu"));
                    else {
                        send.setPackage(targetPackage);
                        activity.startActivity(send);
                    }
                } catch (Exception error) {
                    Toast.makeText(activity, "Application destinataire indisponible.", Toast.LENGTH_SHORT).show();
                }
            }).show();
    }

    public static void receive(Activity activity, Intent intent, EditText editor) {
        if (intent == null || !Intent.ACTION_SEND.equals(intent.getAction())
                || !("text/plain".equals(intent.getType()) || intent.getType() == null)
                || editor == null) return;
        CharSequence incoming = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
        if (incoming == null) return;
        String value = incoming.toString().trim();
        if (value.isEmpty()) return;
        if (value.length() > MAX_CHARS) {
            Toast.makeText(activity, "Contenu trop long : maximum 10 000 caractères.", Toast.LENGTH_LONG).show();
            intent.setAction(Intent.ACTION_VIEW);
            return;
        }
        String subject = intent.getStringExtra(Intent.EXTRA_SUBJECT);
        String sender = subject == null || subject.trim().isEmpty() ? "Une autre application" : subject.trim();
        String sourceName = sender.contains(" • ") ? sender.substring(0, sender.indexOf(" • ")).trim() : sender;
        remember(activity, sourceName, appName(activity.getPackageName()), value, "reçu");
        String preview = value.length() > 420 ? value.substring(0, 420) + "…" : value;
        final String cleanValue = value;
        new AlertDialog.Builder(activity)
            .setTitle("Nouveau contenu reçu")
            .setMessage(sender + " te transmet :\n\n" + preview + "\n\nQue souhaites-tu en faire ?")
            .setItems(new String[]{"Ajouter à la suite", "Remplacer mon brouillon", "Répondre", "Voir mes échanges", "Ignorer"},
                (dialog, which) -> {
                    if (which == 0) {
                        String current = editor.getText().toString().trim();
                        String combined = current.isEmpty() ? cleanValue : current + "\n\n— Contenu reçu —\n" + cleanValue;
                        if (combined.length() > MAX_CHARS) {
                            Toast.makeText(activity, "Ton brouillon est trop long pour ajouter ce contenu.", Toast.LENGTH_LONG).show();
                            return;
                        }
                        editor.setText(combined);
                        editor.setSelection(editor.getText().length());
                        int savedCount = saveIncomingNotes(activity, intent, sourceName, cleanValue);
                        Toast.makeText(activity, savedCount > 0
                            ? savedCount + " note(s) classée(s) et enregistrée(s) dans le carnet de cette Leaf."
                            : "Le brouillon est prêt, mais aucune note n'a pu être enregistrée.", Toast.LENGTH_LONG).show();
                    } else if (which == 1) {
                        editor.setText(cleanValue);
                        editor.setSelection(editor.getText().length());
                        int savedCount = saveIncomingNotes(activity, intent, sourceName, cleanValue);
                        Toast.makeText(activity, savedCount > 0
                            ? savedCount + " note(s) classée(s) et enregistrée(s) dans le carnet de cette Leaf."
                            : "Contenu repris dans le brouillon, mais non enregistré.", Toast.LENGTH_LONG).show();
                    } else if (which == 2) {
                        composeReply(activity, sourceName, cleanValue);
                    } else if (which == 3) {
                        showHistory(activity, editor);
                    }
                    intent.setAction(Intent.ACTION_VIEW);
                }).show();
    }

    /** Saves each structured LeafVibe field as its own categorized entry in the destination APK. */
    private static int saveIncomingNotes(Activity activity, Intent intent, String sourceName, String fallback) {
        String[][] fields = {
            {"Question", "leaf_question"},
            {"Réponse", "leaf_answer"},
            {"Détails / reformulation", "leaf_detail"},
            {"Exemples concrets", "leaf_examples"}
        };
        int saved = 0;
        for (String[] field : fields) {
            String value = intent.getStringExtra(field[1]);
            if (value != null && !value.trim().isEmpty()) {
                if (LeafJournal.add(activity, field[0] + " • " + sourceName, value.trim(), 3) >= 0L) saved++;
            }
        }
        if (saved == 0 && !fallback.trim().isEmpty()
                && LeafJournal.add(activity, "Contenu reçu • " + sourceName, fallback, 3) >= 0L) saved++;
        return saved;
    }

    private static void composeReply(Activity activity, String recipient, String receivedText) {
        EditText reply = new EditText(activity);
        reply.setHint("Écris ta réponse…");
        reply.setMinLines(3);
        reply.setMaxLines(8);
        new AlertDialog.Builder(activity)
            .setTitle("Répondre à " + recipient)
            .setMessage("Ton message sera envoyé uniquement après validation.")
            .setView(reply)
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Envoyer", (dialog, which) -> {
                String value = reply.getText().toString().trim();
                if (value.isEmpty()) {
                    Toast.makeText(activity, "Écris une réponse avant de l'envoyer.", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (value.length() > MAX_CHARS) {
                    Toast.makeText(activity, "Réponse limitée à 10 000 caractères.", Toast.LENGTH_SHORT).show();
                    return;
                }
                String target = packageFor(recipient);
                remember(activity, appName(activity.getPackageName()), recipient, value, "réponse envoyée");
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("text/plain");
                send.putExtra(Intent.EXTRA_SUBJECT, appName(activity.getPackageName()) + " • réponse Leaf");
                send.putExtra(Intent.EXTRA_TEXT, "Réponse depuis " + appName(activity.getPackageName()) + " :\n\n" + value);
                try {
                    if (target == null) activity.startActivity(Intent.createChooser(send, "Envoyer la réponse"));
                    else {
                        send.setPackage(target);
                        activity.startActivity(send);
                    }
                } catch (Exception error) {
                    Toast.makeText(activity, "Impossible d'ouvrir l'application destinataire.", Toast.LENGTH_LONG).show();
                }
            }).show();
    }

    /** Displays the last 100 locally stored sent and received messages. */
    public static void showHistory(Activity activity, EditText editor) {
        JSONArray messages = history(activity);
        if (messages.length() == 0) {
            new AlertDialog.Builder(activity).setTitle("Mes échanges Leaf")
                .setMessage("Aucun échange enregistré sur cet appareil pour le moment.")
                .setPositiveButton("OK", null).show();
            return;
        }
        int count = Math.min(30, messages.length());
        String[] labels = new String[count];
        JSONObject[] selected = new JSONObject[count];
        for (int i = 0; i < count; i++) {
            JSONObject item = messages.optJSONObject(messages.length() - 1 - i);
            selected[i] = item;
            String body = item == null ? "" : item.optString("text", "");
            if (body.length() > 52) body = body.substring(0, 49) + "…";
            labels[i] = (item == null ? "" : item.optString("direction", "") + " • "
                + item.optString("peer", "") + "\n") + body;
        }
        new AlertDialog.Builder(activity).setTitle("Mes échanges Leaf • derniers messages")
            .setItems(labels, (dialog, which) -> {
                JSONObject item = selected[which];
                if (item != null && editor != null) {
                    editor.setText(item.optString("text", ""));
                    editor.setSelection(editor.getText().length());
                    Toast.makeText(activity, "Message repris dans ton brouillon.", Toast.LENGTH_SHORT).show();
                }
            }).setNegativeButton("Fermer", null).show();
    }

    private static synchronized void remember(Activity activity, String from, String peer, String text, String direction) {
        JSONArray items = history(activity);
        JSONObject item = new JSONObject();
        try {
            item.put("from", from == null ? "" : from);
            item.put("peer", peer == null ? "" : peer);
            item.put("text", text);
            item.put("direction", direction);
            item.put("time", System.currentTimeMillis());
            items.put(item);
            while (items.length() > MAX_MESSAGES) items.remove(0);
            LeafSecurePreferences.open(activity, HISTORY)
                .edit().putString("messages", items.toString()).apply();
        } catch (JSONException ignored) { }
    }

    private static JSONArray history(Activity activity) {
        String raw = LeafSecurePreferences.open(activity, HISTORY).getString("messages", "[]");
        try { return new JSONArray(raw); }
        catch (JSONException ignored) { return new JSONArray(); }
    }

    private static String appName(String packageName) {
        if ("com.leafvibe.app".equals(packageName)) return "LeafVibe";
        if ("com.leafvibe.soul".equals(packageName)) return "LeafSoul";
        if ("com.leafvibe.pulse".equals(packageName)) return "LeafPulse";
        if ("com.leafvibe.dream".equals(packageName)) return "LeafDream";
        if ("com.leafvibe.explore".equals(packageName)) return "LeafExplore";
        return packageName == null ? "Leaf" : packageName;
    }

    private static String packageFor(String name) {
        if ("LeafVibe".equalsIgnoreCase(name)) return "com.leafvibe.app";
        if ("LeafSoul".equalsIgnoreCase(name)) return "com.leafvibe.soul";
        if ("LeafPulse".equalsIgnoreCase(name)) return "com.leafvibe.pulse";
        if ("LeafDream".equalsIgnoreCase(name)) return "com.leafvibe.dream";
        if ("LeafExplore".equalsIgnoreCase(name)) return "com.leafvibe.explore";
        return null;
    }

    /** Run a guided conversation one question at a time, then append its recap to the draft. */
    public static void startGuided(Activity activity, EditText destination, String title,
                                   String[] topics, String[][] questions) {
        if (activity == null || destination == null || topics == null || questions == null
                || topics.length == 0 || topics.length != questions.length) return;
        new AlertDialog.Builder(activity).setTitle(title)
            .setItems(topics, (dialog, selected) -> {
                if (selected < 0 || selected >= questions.length || questions[selected] == null
                        || questions[selected].length == 0) return;
                new GuidedSession(activity, destination, topics[selected], questions[selected]).show(0);
            }).setNegativeButton("Annuler", null).show();
    }

    private static final class GuidedSession {
        final Activity activity;
        final EditText destination;
        final String topic;
        final String[] questions;
        final String[] answers;
        GuidedSession(Activity a, EditText d, String t, String[] q) {
            activity=a; destination=d; topic=t; questions=q; answers=new String[q.length];
        }
        void show(int step) {
            android.widget.LinearLayout panel=new android.widget.LinearLayout(activity);
            panel.setOrientation(android.widget.LinearLayout.VERTICAL);
            int pad=(int)(18*activity.getResources().getDisplayMetrics().density);
            panel.setPadding(pad,pad/2,pad,0);
            android.widget.TextView progress=new android.widget.TextView(activity);
            progress.setText("Question "+(step+1)+" sur "+questions.length+" • "+topic);
            panel.addView(progress);
            android.widget.TextView prompt=new android.widget.TextView(activity);
            prompt.setText(questions[step]); prompt.setPadding(0,pad/2,0,pad/2); panel.addView(prompt);
            EditText answer=new EditText(activity);
            answer.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            answer.setMinLines(3); answer.setMaxLines(6);
            answer.setGravity(android.view.Gravity.TOP|android.view.Gravity.START);
            answer.setHint("Ta réponse (tu peux aussi passer)");
            answer.setText(answers[step]==null?"":answers[step]); panel.addView(answer);
            new AlertDialog.Builder(activity).setTitle("Dialogue guidé").setView(panel)
                .setNegativeButton(step==0?"Annuler":"Précédent",(d,w)->{
                    answers[step]=answer.getText().toString().trim();
                    if(step>0) show(step-1);
                })
                .setNeutralButton("Passer",(d,w)->{answers[step]=""; next(step);})
                .setPositiveButton(step==questions.length-1?"Terminer":"Suivant",(d,w)->{
                    answers[step]=answer.getText().toString().trim(); next(step);
                }).show();
        }
        void next(int step) {
            if(step+1<questions.length){show(step+1);return;}
            StringBuilder recap=new StringBuilder("Dialogue guidé • ").append(topic).append("\\n");
            int count=0;
            for(int i=0;i<questions.length;i++) if(answers[i]!=null&&!answers[i].trim().isEmpty()){
                recap.append("\\n").append(i+1).append(". ").append(questions[i])
                    .append("\\n").append(answers[i]).append("\\n"); count++;
            }
            if(count==0){Toast.makeText(activity,"Aucune réponse enregistrée.",Toast.LENGTH_SHORT).show();return;}
            String current=destination.getText().toString().trim();
            String result=current.isEmpty()?recap.toString():current+"\\n\\n——————————\\n"+recap;
            if(result.length()>20000){Toast.makeText(activity,"Brouillon trop long. Enregistre-le avant d'ajouter ce bilan.",Toast.LENGTH_LONG).show();return;}
            destination.setText(result); destination.setSelection(destination.getText().length());
            destination.requestFocus();
            Toast.makeText(activity,"Dialogue ajouté au brouillon : tu peux le modifier et l'enregistrer.",Toast.LENGTH_LONG).show();
        }
    }

}
