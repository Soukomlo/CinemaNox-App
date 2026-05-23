package com.giresse.Cinemanox.activites;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.giresse.Cinemanox.R;
import com.giresse.Cinemanox.modeles.FilmLocal;
import com.giresse.Cinemanox.reseau.ClientTmdb;
import com.giresse.Cinemanox.stockage.GestionnaireFilms;
import com.giresse.Cinemanox.utilitaires.BaseActivite;

import java.util.Calendar;
import java.util.concurrent.Executors;

public class DetailActivity extends BaseActivite {

    private ImageView imageAffiche;

    private TextView textTitre;
    private TextView textAnnee;
    private TextView textNoteTmdb;
    private TextView textGenres;
    private TextView textSynopsis;
    private TextView textDateChoisie;
    private TextView textAvisAffiche;

    private Spinner spinnerStatut;

    private RatingBar ratingBar;

    private EditText editAvis;

    private Button btnDate;
    private Button btnAjouter;

    private int    tmdbId;
    private String titre;
    private String synopsis;
    private String cheminAffiche;
    private String dateSortie;
    private double noteTmdb;
    private String dateVision = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        com.google.android.material.appbar.MaterialToolbar toolbar =
                findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Données reçues depuis RechercheActivity
        tmdbId        = getIntent().getIntExtra("tmdbId", -1);
        titre         = getIntent().getStringExtra("titre");
        synopsis      = getIntent().getStringExtra("synopsis");
        cheminAffiche = getIntent().getStringExtra("cheminAffiche");
        noteTmdb      = getIntent().getDoubleExtra("noteTmdb", 0.0);
        dateSortie    = getIntent().getStringExtra("dateSortie");

        // Liaison des vues — IDs identiques au XML
        imageAffiche    = findViewById(R.id.imageAffiche);
        textTitre       = findViewById(R.id.textTitre);
        textAnnee       = findViewById(R.id.textAnnee);
        textNoteTmdb    = findViewById(R.id.textNoteTmdb);
        textGenres      = findViewById(R.id.textGenres);
        textSynopsis    = findViewById(R.id.textSynopsis);
        spinnerStatut   = findViewById(R.id.spinnerStatut);
        ratingBar       = findViewById(R.id.ratingBar);
        editAvis        = findViewById(R.id.editAvis);
        btnDate         = findViewById(R.id.btnDate);
        btnAjouter      = findViewById(R.id.btnAjouter);
        textDateChoisie = findViewById(R.id.textDateChoisie);
        textAvisAffiche = findViewById(R.id.textAvisAffiche);

        // Couleur du hint en Java (hintTextColor non supporté en XML)
        editAvis.setHintTextColor(0xFF7A7060);

        afficherInfosBase();
        configurerSpinner();
        chargerGenres();

        btnDate.setOnClickListener(v -> ouvrirCalendrier());
        btnAjouter.setOnClickListener(v -> ajouterALaCrypte());

        // Afficher la zone avis dès que l'utilisateur met une note
        ratingBar.setOnRatingBarChangeListener((bar, rating, fromUser) -> {
            if (fromUser) {
                textAvisAffiche.setVisibility(View.VISIBLE);
            }
        });
    }

    private void afficherInfosBase() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(titre != null ? titre : "");
        }

        textTitre.setText(titre != null ? titre : "");

        if (dateSortie != null && dateSortie.length() >= 4) {
            textAnnee.setText(dateSortie.substring(0, 4));
        }

        textNoteTmdb.setText(String.format("%.1f / 10", noteTmdb));
        textSynopsis.setText(synopsis != null ? synopsis : "");

        String urlAffiche = (cheminAffiche != null && !cheminAffiche.isEmpty())
                ? "https://image.tmdb.org/t/p/w500" + cheminAffiche : "";

        Glide.with(this)
                .load(urlAffiche)
                .placeholder(R.drawable.ic_film_placeholder)
                .error(R.drawable.ic_film_placeholder)
                .into(imageAffiche);
    }

    private void configurerSpinner() {
        String[] statuts = {
                getString(R.string.statut_a_voir),
                getString(R.string.statut_en_cours),
                getString(R.string.statut_vu)
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuts
        );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        spinnerStatut.setAdapter(adapter);
    }

    private void ouvrirCalendrier() {
        Calendar cal = Calendar.getInstance();
        int annee = cal.get(Calendar.YEAR);
        int mois  = cal.get(Calendar.MONTH);
        int jour  = cal.get(Calendar.DAY_OF_MONTH);

        new DatePickerDialog(this, (view, a, m, j) -> {
            dateVision = String.format("%02d/%02d/%d", j, m + 1, a);
            textDateChoisie.setText(dateVision);
            textDateChoisie.setVisibility(View.VISIBLE);
        }, annee, mois, jour).show();
    }

    private void ajouterALaCrypte() {
        String avisUtilisateur = editAvis.getText().toString().trim();

        FilmLocal film = new FilmLocal();
        film.setTmdbId(tmdbId);
        film.setTitre(titre);
        film.setSynopsis(synopsis);
        film.setCheminAffiche(cheminAffiche);
        film.setNoteTmdb(noteTmdb);
        film.setDateSortie(dateSortie);
        film.setGenres(textGenres.getText().toString());
        film.setStatut(spinnerStatut.getSelectedItem().toString());
        film.setNotePerso(ratingBar.getRating());
        film.setAvis(avisUtilisateur);
        film.setDateVision(dateVision);

        boolean ajoute = GestionnaireFilms.ajouterFilm(this, film);

        if (ajoute) {
            // Afficher l'avis s'il a été saisi
            if (!avisUtilisateur.isEmpty()) {
                textAvisAffiche.setVisibility(View.VISIBLE);
                textAvisAffiche.setText("Ton avis :\n\n" + avisUtilisateur);
            }

            Toast.makeText(this,
                    getString(R.string.film_ajoute),
                    Toast.LENGTH_SHORT).show();

            finish();

        } else {
            Toast.makeText(this,
                    getString(R.string.film_deja_present),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void chargerGenres() {

        SharedPreferences prefs =
                getSharedPreferences(
                        "CinemaNoxPrefs",
                        MODE_PRIVATE
                );

        String cleApi =
                prefs.getString("cle_api", "");

        if (cleApi.isEmpty() || tmdbId == -1) {
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {

            com.giresse.Cinemanox.modeles.Film detail =
                    ClientTmdb.getDetailFilm(cleApi, tmdbId);

            runOnUiThread(() -> {

                // TEMPORAIRE
                // On évite le crash tant que getGenres() n'existe pas

                textGenres.setText("Genres indisponibles");
            });
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle etat) {
        super.onSaveInstanceState(etat);
        etat.putInt("notePerso",   (int) ratingBar.getRating());
        etat.putString("avis",     editAvis.getText().toString());
        etat.putString("dateVision", dateVision);
        etat.putInt("statutIndex", spinnerStatut.getSelectedItemPosition());
    }

    @Override
    protected void onRestoreInstanceState(Bundle etat) {
        super.onRestoreInstanceState(etat);

        ratingBar.setRating(etat.getInt("notePerso", 0));
        editAvis.setText(etat.getString("avis", ""));
        dateVision = etat.getString("dateVision", "");
        spinnerStatut.setSelection(etat.getInt("statutIndex", 0));

        if (!dateVision.isEmpty()) {
            textDateChoisie.setText(dateVision);
            textDateChoisie.setVisibility(View.VISIBLE);
        }

        String avis = etat.getString("avis", "");
        if (!avis.isEmpty()) {
            textAvisAffiche.setVisibility(View.VISIBLE);
            textAvisAffiche.setText("Ton avis :\n\n" + avis);
        }
    }
}