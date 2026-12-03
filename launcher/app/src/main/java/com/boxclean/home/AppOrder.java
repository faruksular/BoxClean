package com.boxclean.home;

import android.content.Context;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** The user's own app order, saved on the device. Empty means the default: dock apps, then A-Z. */
final class AppOrder {
    private static final String KEY = "order";

    private AppOrder() {}

    static List<String> saved(Context context) {
        String s = context.getSharedPreferences("home", Context.MODE_PRIVATE).getString(KEY, null);
        if (s == null || s.isEmpty()) return List.of();
        return Arrays.asList(s.split(","));
    }

    static void save(Context context, List<String> order) {
        context.getSharedPreferences("home", Context.MODE_PRIVATE).edit()
                .putString(KEY, String.join(",", order)).apply();
    }

    static void reset(Context context) {
        context.getSharedPreferences("home", Context.MODE_PRIVATE).edit().remove(KEY).apply();
    }

    /** Saved apps first, in saved order; apps not saved yet (new installs) follow in their default order. */
    static List<String> apply(List<String> saved, List<String> defaults) {
        if (saved.isEmpty()) return defaults;
        List<String> out = new ArrayList<>();
        for (String pkg : saved) if (defaults.contains(pkg) && !out.contains(pkg)) out.add(pkg);
        for (String pkg : defaults) if (!out.contains(pkg)) out.add(pkg);
        return out;
    }

    /** The list with pkg moved by delta places, or null if it cannot move that way. */
    static List<String> move(List<String> all, String pkg, int delta) {
        int from = all.indexOf(pkg), to = from + delta;
        if (from < 0 || to < 0 || to >= all.size()) return null;
        List<String> out = new ArrayList<>(all);
        out.remove(from);
        out.add(to, pkg);
        return out;
    }
}
