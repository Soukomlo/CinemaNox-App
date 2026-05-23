package com.giresse.Cinemanox.activites;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.giresse.Cinemanox.R;
import com.giresse.Cinemanox.adaptateurs.RechercheAdaptateur;
import com.giresse.Cinemanox.modeles.Film;
import com.giresse.Cinemanox.reseau.ClientTmdb;
import com.giresse.Cinemanox.utilitaires.BaseActivite;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RechercheActivity extends BaseActivite {

    private EditText editRecherche;

    private ProgressBar progressBar;

    private TextView textResultats;
    private TextView textAucunResultat;

    private RecyclerView recyclerResultats;

    private RechercheAdaptateur adaptateur;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private Runnable runnableSuggestion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_recherche);

        // Toolbar
        MaterialToolbar toolbar =
                findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);

        toolbar.setNavigationOnClickListener(v -> finish());

        // Vues
        editRecherche =
                findViewById(R.id.editRecherche);

        progressBar =
                findViewById(R.id.progressBar);

        textResultats =
                findViewById(R.id.textResultats);

        textAucunResultat =
                findViewById(R.id.textAucunResultat);

        recyclerResultats =
                findViewById(R.id.recyclerResultats);

        // RecyclerView
        adaptateur =
                new RechercheAdaptateur(
                        this,
                        new ArrayList<>()
                );

        adaptateur.setEcouteur(film -> {

            Intent intent =
                    new Intent(
                            this,
                            DetailActivity.class
                    );

            intent.putExtra(
                    "tmdbId",
                    film.getId()
            );

            intent.putExtra(
                    "titre",
                    film.getTitre()
            );

            intent.putExtra(
                    "synopsis",
                    film.getSynopsis()
            );

            intent.putExtra(
                    "cheminAffiche",
                    film.getCheminAffiche()
            );

            intent.putExtra(
                    "noteTmdb",
                    film.getNoteTmdb()
            );

            intent.putExtra(
                    "dateSortie",
                    film.getDateSortie()
            );

            startActivity(intent);
        });

        recyclerResultats.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerResultats.setAdapter(adaptateur);

        // Bouton recherche
        Button btnRechercher =
                findViewById(R.id.btnRechercher);

        btnRechercher.setOnClickListener(v -> {

            String requete =
                    editRecherche.getText()
                            .toString()
                            .trim();

            if (!requete.isEmpty()) {

                lancerRecherche(requete);
            }
        });

        // Recherche clavier
        editRecherche.setOnEditorActionListener(
                (v, actionId, event) -> {

                    if (actionId ==
                            EditorInfo.IME_ACTION_SEARCH) {

                        String requete =
                                editRecherche.getText()
                                        .toString()
                                        .trim();

                        if (!requete.isEmpty()) {

                            lancerRecherche(requete);
                        }

                        return true;
                    }

                    return false;
                }
        );

        // Suggestions automatiques
        editRecherche.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after
                    ) {

                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count
                    ) {

                    }

                    @Override
                    public void afterTextChanged(
                            Editable s
                    ) {

                        String texte =
                                s.toString().trim();

                        if (runnableSuggestion != null) {

                            handler.removeCallbacks(
                                    runnableSuggestion
                            );
                        }

                        if (texte.length() >= 2) {

                            runnableSuggestion =
                                    () -> lancerRecherche(texte);

                            handler.postDelayed(
                                    runnableSuggestion,
                                    300
                            );
                        }
                    }
                }
        );
    }

    private void lancerRecherche(String requete) {

        // Vérifier connexion
        if (!estConnecte()) {

            Toast.makeText(
                    this,
                    getString(R.string.pas_de_connexion),
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Vérifier clé API
        SharedPreferences prefs =
                getSharedPreferences(
                        "CinemaNoxPrefs",
                        MODE_PRIVATE
                );

        String cleApi =
                prefs.getString("cle_api", "");

        if (cleApi.isEmpty()) {

            Toast.makeText(
                    this,
                    getString(R.string.cle_api_manquante),
                    Toast.LENGTH_LONG
            ).show();

            startActivity(
                    new Intent(
                            this,
                            ParametresActivity.class
                    )
            );

            return;
        }

        // UI chargement
        progressBar.setVisibility(View.VISIBLE);

        textAucunResultat.setVisibility(View.GONE);

        textResultats.setVisibility(View.GONE);

        final String cleFinal = cleApi;

        final String requeteFinal = requete;

        executor.execute(() -> {

            List<Film> resultats =
                    ClientTmdb.rechercherFilms(
                            cleFinal,
                            requeteFinal
                    );

            handler.post(() -> {

                progressBar.setVisibility(View.GONE);

                // Aucun résultat horreur
                if (resultats == null
                        || resultats.isEmpty()) {

                    textAucunResultat.setVisibility(
                            View.VISIBLE
                    );

                    textAucunResultat.setText(
                            "Ce film ne fait pas partie des films d'horreur."
                    );

                    adaptateur.mettreAJourResultats(
                            new ArrayList<>()
                    );
                }

                // Résultats trouvés
                else {

                    textResultats.setVisibility(
                            View.VISIBLE
                    );

                    textResultats.setText(
                            "// "
                                    + resultats.size()
                                    + " résultat(s)"
                    );

                    adaptateur.mettreAJourResultats(
                            resultats
                    );
                }
            });
        });
    }

    private boolean estConnecte() {

        ConnectivityManager cm =
                (ConnectivityManager)
                        getSystemService(
                                CONNECTIVITY_SERVICE
                        );

        if (cm == null) {

            return false;
        }

        NetworkInfo info =
                cm.getActiveNetworkInfo();

        return info != null
                && info.isConnected();
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (runnableSuggestion != null) {

            handler.removeCallbacks(
                    runnableSuggestion
            );
        }

        executor.shutdown();
    }
}