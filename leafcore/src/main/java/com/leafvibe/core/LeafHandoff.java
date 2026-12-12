package com.leafvibe.core;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.widget.EditText;
import android.widget.Toast;

/** Explicit, user-controlled text exchange between Leaf applications. */
public final class LeafHandoff {
    private static final int MAX_CHARS = 10000;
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
        String preview = value.length() > 420 ? value.substring(0, 420) + "…" : value;
        new AlertDialog.Builder(activity)
            .setTitle("Nouveau contenu reçu")
            .setMessage(sender + " te transmet :\n\n" + preview + "\n\nQue souhaites-tu en faire ?")
            .setNeutralButton("Ignorer", (dialog, which) -> intent.setAction(Intent.ACTION_VIEW))
            .setNegativeButton("Ajouter à la suite", (dialog, which) -> {
                String current = editor.getText().toString().trim();
                String combined = current.isEmpty() ? value : current + "\n\n— Contenu reçu —\n" + value;
                if (combined.length() > MAX_CHARS) {
                    Toast.makeText(activity, "Ton brouillon est trop long pour ajouter ce contenu.", Toast.LENGTH_LONG).show();
                    return;
                }
                editor.setText(combined);
                editor.setSelection(editor.getText().length());
                Toast.makeText(activity, "Contenu ajouté à la suite de ton brouillon.", Toast.LENGTH_LONG).show();
                intent.setAction(Intent.ACTION_VIEW);
            })
            .setPositiveButton("Remplacer mon brouillon", (dialog, which) -> {
                editor.setText(value);
                editor.setSelection(editor.getText().length());
                Toast.makeText(activity, "Contenu reçu. Tu peux le modifier puis l'enregistrer.", Toast.LENGTH_LONG).show();
                intent.setAction(Intent.ACTION_VIEW);
            }).show();
    }
}
