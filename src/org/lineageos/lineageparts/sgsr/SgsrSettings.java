/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.lineageparts.sgsr;

import android.app.GameManager;
import android.app.GameModeConfiguration;
import android.app.GameModeInfo;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.SwitchPreferenceCompat;

import org.lineageos.lineageparts.R;
import org.lineageos.lineageparts.SettingsPreferenceFragment;

import java.util.Comparator;
import java.util.List;

public class SgsrSettings extends SettingsPreferenceFragment {
    private static final String KEY_ENABLED = "sgsr_enabled";
    private static final String KEY_GAMES = "sgsr_games";
    private static final String NATIVE = "1.0";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.sgsr_settings);

        final SwitchPreferenceCompat enabled = findPreference(KEY_ENABLED);
        enabled.setOnPreferenceChangeListener((preference, value) -> {
            Sgsr.setEnabled((Boolean) value);
            return true;
        });
        addGames(findPreference(KEY_GAMES));
    }

    @Override
    public void onResume() {
        super.onResume();
        // The quick settings tile may have changed it.
        this.<SwitchPreferenceCompat>findPreference(KEY_ENABLED).setChecked(Sgsr.isEnabled());
    }

    private void addGames(PreferenceCategory category) {
        final Context context = getPrefContext();
        final PackageManager pm = context.getPackageManager();
        final GameManager gameManager = context.getSystemService(GameManager.class);
        final List<ApplicationInfo> games = pm.getInstalledApplications(0);
        games.removeIf(app -> app.category != ApplicationInfo.CATEGORY_GAME);
        games.sort(Comparator.comparing(app -> app.loadLabel(pm).toString(),
                String.CASE_INSENSITIVE_ORDER));

        for (ApplicationInfo app : games) {
            final ListPreference preference = new ListPreference(context);
            preference.setKey(app.packageName);
            preference.setPersistent(false);
            preference.setTitle(app.loadLabel(pm));
            preference.setIcon(app.loadIcon(pm));
            preference.setEntries(R.array.sgsr_scale_entries);
            preference.setEntryValues(R.array.sgsr_scale_values);
            preference.setValue(getScale(gameManager, app.packageName));
            preference.setSummaryProvider(ListPreference.SimpleSummaryProvider.getInstance());
            preference.setOnPreferenceChangeListener((p, value) -> {
                setScale(gameManager, app.packageName, (String) value);
                return true;
            });
            category.addPreference(preference);
        }

        if (games.isEmpty()) {
            final Preference empty = new Preference(context);
            empty.setSummary(R.string.sgsr_no_games);
            empty.setSelectable(false);
            category.addPreference(empty);
        }
    }

    private static String getScale(GameManager gameManager, String packageName) {
        final GameModeInfo info = gameManager.getGameModeInfo(packageName);
        if (info == null || info.getActiveGameMode() != GameManager.GAME_MODE_CUSTOM) {
            return NATIVE;
        }
        final GameModeConfiguration config =
                info.getGameModeConfiguration(GameManager.GAME_MODE_CUSTOM);
        if (config == null || config.getScalingFactor() <= 0) {
            return NATIVE;
        }
        return Float.toString(config.getScalingFactor());
    }

    private static void setScale(GameManager gameManager, String packageName, String value) {
        if (NATIVE.equals(value)) {
            gameManager.setGameMode(packageName, GameManager.GAME_MODE_STANDARD);
            return;
        }
        gameManager.updateCustomGameModeConfiguration(packageName,
                new GameModeConfiguration.Builder()
                        .setScalingFactor(Float.parseFloat(value))
                        .build());
        gameManager.setGameMode(packageName, GameManager.GAME_MODE_CUSTOM);
    }
}
