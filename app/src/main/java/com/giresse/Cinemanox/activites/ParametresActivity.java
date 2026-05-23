package com.giresse.Cinemanox.activites;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.Toast;

import com.google.android.material.appbar.MaterialToolbar;
import com.giresse.Cinemanox.R;
import com.giresse.Cinemanox.utilitaires.BaseActivite;
import com.giresse.Cinemanox.utilitaires.LocaleHelper;


 // ParametresActivity — paramètres de l'app.
 // Sauvegarde tout dans SharedPreferences.

public class ParametresActivity extends BaseActivite {

    private EditText editNom, editCleApi;
    private RadioGroup radioGroupLangue;
    private RadioButton radioFR, radioEN;
    private Switch switchNotifs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parametres);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        editNom          = findViewById(R.id.editNom);
        editCleApi       = findViewById(R.id.editCleApi);
        radioGroupLangue = findViewById(R.id.radioGroupLangue);
        radioFR          = findViewById(R.id.radioFR);
        radioEN          = findViewById(R.id.radioEN);
        switchNotifs     = findViewById(R.id.switchNotifs);

        // Charger les valeurs déjà sauvegardées
        chargerPreferences();

        // Bouton Enregistrer
        Button btnEnregistrer = findViewById(R.id.btnEnregistrer);
        btnEnregistrer.setOnClickListener(v -> enregistrer());
    }


     // Lit les SharedPreferences et remplit les champs.

    private void chargerPreferences() {
        SharedPreferences prefs = getSharedPreferences("CinemaNoxPrefs", MODE_PRIVATE);

        editNom.setText(prefs.getString("username", ""));
        editCleApi.setText(prefs.getString("cle_api", ""));
        switchNotifs.setChecked(prefs.getBoolean("notifs", false));

        // Cocher le bon bouton radio selon la langue sauvegardée
        String langue = LocaleHelper.getLangue(this);
        if (langue.equals("en")) {
            radioEN.setChecked(true);
        } else {
            radioFR.setChecked(true);
        }
    }


     // Sauvegarde tout dans SharedPreferences.
     //Si la langue a changé, recrée l'activité pour appliquer.

    private void enregistrer() {
        SharedPreferences prefs = getSharedPreferences("CinemaNoxPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editeur = prefs.edit();

        editeur.putString("username", editNom.getText().toString().trim());
        editeur.putString("cle_api",  editCleApi.getText().toString().trim());
        editeur.putBoolean("notifs",  switchNotifs.isChecked());
        editeur.apply();

        // Langue — appliquer si elle a changé
        String langueActuelle = LocaleHelper.getLangue(this);
        String nouvelleLangue = radioEN.isChecked() ? "en" : "fr";

        if (!nouvelleLangue.equals(langueActuelle)) {
            LocaleHelper.changerLangue(this, nouvelleLangue);
            // Recrée l'activité pour que l'interface se traduise
            recreate();
            return;
        }

        Toast.makeText(this, getString(R.string.parametres_sauvegardes), Toast.LENGTH_SHORT).show();
    }
}