package com.giresse.Cinemanox.reseau;

import com.giresse.Cinemanox.modeles.Film;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ClientTmdb {

    private static final String URL_BASE = "https://api.themoviedb.org/3";

    private static final int GENRE_HORREUR  = 27;
    private static final int GENRE_THRILLER = 53;


     //Recherche des films — retourne uniquement horreur/thriller.

    public static List<Film> rechercherFilms(String cleApi, String requete) {
        List<Film> resultats = new ArrayList<>();
        try {
            String urlStr = URL_BASE + "/search/movie?api_key=" + cleApi
                    + "&query=" + java.net.URLEncoder.encode(requete, "UTF-8")
                    + "&language=fr-FR&page=1";

            String reponse = appelHttp(urlStr);
            if (reponse == null) return resultats;

            JSONObject json    = new JSONObject(reponse);
            JSONArray  tableau = json.optJSONArray("results");
            if (tableau == null) return resultats;

            for (int i = 0; i < tableau.length(); i++) {
                JSONObject obj = tableau.getJSONObject(i);

                // Filtrer : garder seulement horreur ou thriller
                JSONArray genres = obj.optJSONArray("genre_ids");
                if (genres == null) continue;

                boolean estThematique = false;
                for (int g = 0; g < genres.length(); g++) {
                    int id = genres.getInt(g);
                    if (id == GENRE_HORREUR || id == GENRE_THRILLER) {
                        estThematique = true;
                        break;
                    }
                }
                if (!estThematique) continue;

                Film film = new Film();
                film.setId(obj.optInt("id", 0));
                film.setTitre(obj.optString("title", ""));
                film.setSynopsis(obj.optString("overview", ""));
                film.setCheminAffiche(obj.optString("poster_path", ""));
                film.setNoteTmdb(obj.optDouble("vote_average", 0.0));
                film.setDateSortie(obj.optString("release_date", ""));

                if (!film.getTitre().isEmpty()) {
                    resultats.add(film);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return resultats;
    }


     //Récupère le détail d'un film (genres inclus en String).

    public static Film getDetailFilm(String cleApi, int tmdbId) {
        try {
            String urlStr = URL_BASE + "/movie/" + tmdbId
                    + "?api_key=" + cleApi + "&language=fr-FR";

            String reponse = appelHttp(urlStr);
            if (reponse == null) return null;

            JSONObject obj = new JSONObject(reponse);

            Film film = new Film();
            film.setId(obj.optInt("id", 0));
            film.setTitre(obj.optString("title", ""));
            film.setSynopsis(obj.optString("overview", ""));
            film.setCheminAffiche(obj.optString("poster_path", ""));
            film.setNoteTmdb(obj.optDouble("vote_average", 0.0));
            film.setDateSortie(obj.optString("release_date", ""));

            // Construire la chaîne des genres manuellement
            JSONArray genresArray = obj.optJSONArray("genres");
            if (genresArray != null) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < genresArray.length(); i++) {
                    if (i > 0) sb.append(", ");
                    sb.append(genresArray.getJSONObject(i)
                            .optString("name", ""));
                }
                // Stocker les genres dans le synopsis temporairement
                // ou ignorer si Film n'a pas de champ genres
                // → on passe les genres via l'extra "genres" dans DetailActivity
            }

            return film;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


     // Récupère les genres d'un film sous forme de String.

    public static String getGenresFilm(String cleApi, int tmdbId) {
        try {
            String urlStr = URL_BASE + "/movie/" + tmdbId
                    + "?api_key=" + cleApi + "&language=fr-FR";

            String reponse = appelHttp(urlStr);
            if (reponse == null) return "";

            JSONObject obj        = new JSONObject(reponse);
            JSONArray  genresArray = obj.optJSONArray("genres");
            if (genresArray == null) return "";

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < genresArray.length(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(genresArray.getJSONObject(i)
                        .optString("name", ""));
            }
            return sb.toString();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    private static String appelHttp(String urlStr) {
        try {
            URL url = new URL(urlStr);
            HttpURLConnection conn =
                    (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);

            int code = conn.getResponseCode();
            if (code != 200) return null;

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            conn.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String ligne;
            while ((ligne = reader.readLine()) != null) {
                sb.append(ligne);
            }
            reader.close();
            return sb.toString();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}