package com.giresse.Cinemanox.activites;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import com.giresse.Cinemanox.R;
import com.giresse.Cinemanox.utilitaires.BaseActivite;


 // SplashActivity — affiche l'image Cinema Nox plein écran.
 // Navigation automatique vers MainActivity après 3 secondes.


public class SplashActivity extends BaseActivite {

    private static final int DUREE = 3000;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable allerMain = this::ouvrirMain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Navigation automatique après 3 secondes
        handler.postDelayed(allerMain, DUREE);

        // Tap → navigation immédiate
        findViewById(R.id.imageSplash).setOnClickListener(v -> {
            handler.removeCallbacks(allerMain);
            ouvrirMain();
        });
    }

    private void ouvrirMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(allerMain);
    }
}
