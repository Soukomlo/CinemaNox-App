package com.giresse.Cinemanox.utilitaires;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import java.util.Locale;


 // LocaleHelper — gestion des langues FR / EN.

public class LocaleHelper {

    private static final String PREF_NOM   = "CinemaNoxPrefs";
    private static final String CLE_LANGUE = "langue";
    private static final String LANGUE_DEF = "fr";


     // Applique la langue sauvegardée.

    public static Context appliquerLangue(Context contexte) {

        SharedPreferences prefs =
                contexte.getSharedPreferences(PREF_NOM, Context.MODE_PRIVATE);

        String langue = prefs.getString(CLE_LANGUE, LANGUE_DEF);

        return mettreAJourResources(contexte, langue);
    }


     // Sauvegarde et applique immédiatement la langue.

    public static Context changerLangue(Context contexte, String langue) {

        SharedPreferences prefs =
                contexte.getSharedPreferences(PREF_NOM, Context.MODE_PRIVATE);

        prefs.edit().putString(CLE_LANGUE, langue).apply();

        return mettreAJourResources(contexte, langue);
    }


     // Retourne la langue actuelle.

    public static String getLangue(Context contexte) {

        SharedPreferences prefs =
                contexte.getSharedPreferences(PREF_NOM, Context.MODE_PRIVATE);

        return prefs.getString(CLE_LANGUE, LANGUE_DEF);
    }


     // Met à jour les ressources.

    private static Context mettreAJourResources(Context contexte,
                                                String langue) {

        Locale locale = new Locale(langue);

        Locale.setDefault(locale);

        Configuration configuration =
                new Configuration(contexte.getResources().getConfiguration());

        configuration.setLocale(locale);

        return contexte.createConfigurationContext(configuration);
    }
}
