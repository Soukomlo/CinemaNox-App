package com.giresse.Cinemanox.utilitaires;

import android.content.Context;
import androidx.appcompat.app.AppCompatActivity;


 // BaseActivite — toutes les activités de Cinema Nox héritent de celle-ci.
 // Son rôle : appliquer la langue sauvegardée avant que chaque écran s'affiche.

public class BaseActivite extends AppCompatActivity {

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.appliquerLangue(base));
    }
}
