package com.leafvibe.core;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public final class LeafNavigator {
    private LeafNavigator() {}
    public static void open(Context context, String packageName, String label) {
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            intent.setPackage(packageName);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception error) {
            Toast.makeText(context, label + " n'est pas encore installé.", Toast.LENGTH_SHORT).show();
        }
    }
}
