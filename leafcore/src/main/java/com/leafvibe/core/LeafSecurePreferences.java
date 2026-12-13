package com.leafvibe.core;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

/** Android Keystore-backed encrypted storage with one-time migration from legacy plaintext preferences. */
public final class LeafSecurePreferences {
    private LeafSecurePreferences() {}

    public static synchronized SharedPreferences open(Context context, String legacyName) {
        try {
            Context app = context.getApplicationContext();
            MasterKey masterKey = new MasterKey.Builder(app)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build();
            String secureName = legacyName + "_encrypted_v1";
            SharedPreferences secure = EncryptedSharedPreferences.create(
                app, secureName, masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
            SharedPreferences legacy = app.getSharedPreferences(legacyName, Context.MODE_PRIVATE);
            String migrationKey = "__leaf_encrypted_migration_v1";
            if (!secure.getBoolean(migrationKey, false)) {
                SharedPreferences.Editor editor = secure.edit();
                for (java.util.Map.Entry<String, ?> entry : legacy.getAll().entrySet()) {
                    String key = entry.getKey();
                    if (migrationKey.equals(key)) continue;
                    Object value = entry.getValue();
                    if (value instanceof String) editor.putString(key, (String) value);
                    else if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
                    else if (value instanceof Integer) editor.putInt(key, (Integer) value);
                    else if (value instanceof Long) editor.putLong(key, (Long) value);
                    else if (value instanceof Float) editor.putFloat(key, (Float) value);
                }
                if (!editor.putBoolean(migrationKey, true).commit()
                        || !secure.getBoolean(migrationKey, false)) {
                    throw new IllegalStateException("Migration chiffrée non confirmée.");
                }
                if (!legacy.edit().clear().commit()) {
                    throw new IllegalStateException("Impossible de nettoyer l'ancien stockage non chiffré.");
                }
            }
            return secure;
        } catch (Exception error) {
            throw new IllegalStateException(
                "Le stockage chiffré Leaf est indisponible. Aucun repli en clair n'est autorisé.", error);
        }
    }
}
