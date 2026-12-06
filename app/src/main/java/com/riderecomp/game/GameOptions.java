package com.riderecomp.game;

// SPDX-License-Identifier: GPL-2.0-or-later
// Copyright (C) 2026 ElfoMagico97

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.Map;

/** Choices made in the new menu, stored as strings. Defaults are registered by the pages that use each key. */
final class GameOptions {
    private static final String PREFS = "ride_menu";
    private static final Map<String, String> DEFAULTS = new HashMap<>();

    private GameOptions() {
    }

    static void defaultOf(String key, String value) {
        DEFAULTS.put(key, value);
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String get(Context context, String key) {
        String fallback = DEFAULTS.containsKey(key) ? DEFAULTS.get(key) : "";
        return prefs(context).getString(key, fallback);
    }

    static void set(Context context, String key, String value) {
        prefs(context).edit().putString(key, value).apply();
    }

    static boolean flag(Context context, String key, boolean byDefault) {
        return prefs(context).getBoolean(key, byDefault);
    }

    static void setFlag(Context context, String key, boolean value) {
        prefs(context).edit().putBoolean(key, value).apply();
    }
}
