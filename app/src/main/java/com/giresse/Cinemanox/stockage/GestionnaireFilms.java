package com.giresse.Cinemanox.stockage;

import android.content.Context;

import com.giresse.Cinemanox.modeles.FilmLocal;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class GestionnaireFilms {

    private static final String NOM_FICHIER = "crypte.json";

    public static List<FilmLocal> chargerFilms(Context contexte) {
        List<FilmLocal> liste = new ArrayList<>();
        try {
            FileInputStream fis = contexte.openFileInput(NOM_FICHIER);
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(fis));
            StringBuilder sb = new StringBuilder();
            String ligne;
            while ((ligne = reader.readLine()) != null) {
                sb.append(ligne);
            }
            reader.close();

            if (sb.length() == 0) return liste;

            JSONArray tableau = new JSONArray(sb.toString());
            for (int i = 0; i < tableau.length(); i++) {
                JSONObject obj = tableau.getJSONObject(i);
                liste.add(jsonVersFilm(obj));
            }
        } catch (Exception e) {
            // Fichier pas encore créé — liste vide normale
        }
        return liste;
    }

    public static void sauvegarderFilms(Context contexte,
                                        List<FilmLocal> films) {
        try {
            JSONArray tableau = new JSONArray();
            for (FilmLocal film : films) {
                tableau.put(filmVersJson(film));
            }
            FileOutputStream fos = contexte.openFileOutput(
                    NOM_FICHIER, Context.MODE_PRIVATE);
            fos.write(tableau.toString().getBytes("UTF-8"));
            fos.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean ajouterFilm(Context contexte,
                                      FilmLocal nouveauFilm) {
        // Vérifications de sécurité
        if (nouveauFilm == null) return false;
        if (nouveauFilm.getTitre() == null ||
                nouveauFilm.getTitre().isEmpty()) return false;

        List<FilmLocal> films = chargerFilms(contexte);

        // Vérifier doublon
        for (FilmLocal f : films) {
            if (f.getTmdbId() == nouveauFilm.getTmdbId()) {
                return false;
            }
        }

        // Statut par défaut si null
        if (nouveauFilm.getStatut() == null ||
                nouveauFilm.getStatut().isEmpty()) {
            nouveauFilm.setStatut("À voir");
        }

        films.add(nouveauFilm);
        sauvegarderFilms(contexte, films);
        return true;
    }

    public static void supprimerFilm(Context contexte, int tmdbId) {
        List<FilmLocal> films = chargerFilms(contexte);
        List<FilmLocal> nouveauxFilms = new ArrayList<>();
        for (FilmLocal f : films) {
            if (f.getTmdbId() != tmdbId) {
                nouveauxFilms.add(f);
            }
        }
        sauvegarderFilms(contexte, nouveauxFilms);
    }

    public static void mettreAJourFilm(Context contexte,
                                       FilmLocal filmModifie) {
        List<FilmLocal> films = chargerFilms(contexte);
        for (int i = 0; i < films.size(); i++) {
            if (films.get(i).getTmdbId() == filmModifie.getTmdbId()) {
                films.set(i, filmModifie);
                break;
            }
        }
        sauvegarderFilms(contexte, films);
    }

    private static FilmLocal jsonVersFilm(JSONObject obj)
            throws Exception {
        FilmLocal film = new FilmLocal();
        film.setTmdbId(obj.optInt("tmdbId", 0));
        film.setTitre(obj.optString("titre", ""));
        film.setSynopsis(obj.optString("synopsis", ""));
        film.setCheminAffiche(obj.optString("cheminAffiche", ""));
        film.setNoteTmdb(obj.optDouble("noteTmdb", 0.0));
        film.setDateSortie(obj.optString("dateSortie", ""));
        film.setGenres(obj.optString("genres", ""));
        film.setStatut(obj.optString("statut", "À voir"));
        film.setNotePerso((float) obj.optDouble("notePerso", 0.0));
        film.setAvis(obj.optString("avis", ""));
        film.setDateVision(obj.optString("dateVision", ""));
        return film;
    }

    private static JSONObject filmVersJson(FilmLocal film)
            throws Exception {
        JSONObject obj = new JSONObject();
        obj.put("tmdbId",        film.getTmdbId());
        obj.put("titre",         film.getTitre() != null ?
                film.getTitre() : "");
        obj.put("synopsis",      film.getSynopsis() != null ?
                film.getSynopsis() : "");
        obj.put("cheminAffiche", film.getCheminAffiche() != null ?
                film.getCheminAffiche() : "");
        obj.put("noteTmdb",      film.getNoteTmdb());
        obj.put("dateSortie",    film.getDateSortie() != null ?
                film.getDateSortie() : "");
        obj.put("genres",        film.getGenres() != null ?
                film.getGenres() : "");
        obj.put("statut",        film.getStatut() != null ?
                film.getStatut() : "À voir");
        obj.put("notePerso",     film.getNotePerso());
        obj.put("avis",          film.getAvis() != null ?
                film.getAvis() : "");
        obj.put("dateVision",    film.getDateVision() != null ?
                film.getDateVision() : "");
        return obj;
    }
}