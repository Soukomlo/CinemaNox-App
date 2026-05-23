package com.giresse.Cinemanox.activites;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.giresse.Cinemanox.R;
import com.giresse.Cinemanox.adaptateurs.FilmAdaptateur;
import com.giresse.Cinemanox.modeles.FilmLocal;
import com.giresse.Cinemanox.stockage.GestionnaireFilms;
import com.giresse.Cinemanox.utilitaires.BaseActivite;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends BaseActivite {

    private RecyclerView   recyclerFilms;
    private FilmAdaptateur adaptateur;
    private TextView       textCompteur;
    private TextView       textCrypteVide;
    private List<FilmLocal> mesFilms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerFilms  = findViewById(R.id.recyclerFilms);
        textCompteur   = findViewById(R.id.textCompteur);
        textCrypteVide = findViewById(R.id.textCrypteVide);

        recyclerFilms.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton fab = findViewById(R.id.fabRechercher);
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, RechercheActivity.class)));

        chargerFilms();
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerFilms();
    }

    //  Menu

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menuParametres) {
            startActivity(new Intent(this, ParametresActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    //  Chargement

    private void chargerFilms() {
        mesFilms = GestionnaireFilms.chargerFilms(this);
        if (mesFilms == null) mesFilms = new ArrayList<>();

        if (mesFilms.isEmpty()) {
            recyclerFilms.setVisibility(View.GONE);
            textCrypteVide.setVisibility(View.VISIBLE);
            textCompteur.setText("// 0 film dans ta crypte");
        } else {
            recyclerFilms.setVisibility(View.VISIBLE);
            textCrypteVide.setVisibility(View.GONE);
            textCompteur.setText(
                    "// " + mesFilms.size() + " film(s) dans ta crypte");
        }

        if (adaptateur == null) {
            adaptateur = new FilmAdaptateur(this, mesFilms);
            adaptateur.setEcouteur(new FilmAdaptateur.OnFilmClickListener() {

                @Override
                public void onFilmClick(FilmLocal film, int position) {
                    Intent intent = new Intent(
                            MainActivity.this, DetailActivity.class);
                    intent.putExtra("tmdbId",        film.getTmdbId());
                    intent.putExtra("titre",         film.getTitre());
                    intent.putExtra("synopsis",      film.getSynopsis());
                    intent.putExtra("cheminAffiche", film.getCheminAffiche());
                    intent.putExtra("noteTmdb",      film.getNoteTmdb());
                    intent.putExtra("dateSortie",    film.getDateSortie());
                    startActivity(intent);
                }

                @Override
                public void onFilmLongClick(FilmLocal film, int position) {
                    afficherMenuContextuel(film);
                }
            });
            recyclerFilms.setAdapter(adaptateur);
        } else {
            adaptateur.mettreAJourFilms(mesFilms);
        }
    }

    //  Menu contextuel (appui long)

    private void afficherMenuContextuel(FilmLocal film) {
        String[] options = {
                getString(R.string.modifier_statut),
                getString(R.string.modifier_note),
                getString(R.string.supprimer)
        };
        new AlertDialog.Builder(this)
                .setTitle(film.getTitre())
                .setItems(options, (dialog, choix) -> {
                    switch (choix) {
                        case 0: afficherChoixStatut(film); break;
                        case 1: afficherChoixNote(film);   break;
                        case 2: confirmerSuppression(film); break;
                    }
                })
                .show();
    }

    private void afficherChoixStatut(FilmLocal film) {
        String[] statuts = {
                getString(R.string.statut_a_voir),
                getString(R.string.statut_en_cours),
                getString(R.string.statut_vu)
        };
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.modifier_statut))
                .setItems(statuts, (dialog, choix) -> {
                    film.setStatut(statuts[choix]);
                    GestionnaireFilms.mettreAJourFilm(this, film);
                    chargerFilms();
                    Toast.makeText(this, statuts[choix],
                            Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void afficherChoixNote(FilmLocal film) {
        String[] notes = {
                "★ 1", "★★ 2", "★★★ 3", "★★★★ 4", "★★★★★ 5"};
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.note_perso))
                .setItems(notes, (dialog, choix) -> {
                    film.setNotePerso(choix + 1);
                    GestionnaireFilms.mettreAJourFilm(this, film);
                    chargerFilms();
                })
                .show();
    }

    private void confirmerSuppression(FilmLocal film) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.confirmer_suppression))
                .setMessage(film.getTitre())
                .setPositiveButton(getString(R.string.oui), (d, w) -> {
                    GestionnaireFilms.supprimerFilm(
                            this, film.getTmdbId());
                    chargerFilms();
                    Toast.makeText(this,
                            getString(R.string.film_supprime),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(getString(R.string.annuler), null)
                .show();
    }
}