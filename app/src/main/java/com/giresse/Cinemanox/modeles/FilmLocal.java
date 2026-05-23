package com.giresse.Cinemanox.modeles;


 // FilmLocal — un film ajouté à la crypte par l'utilisateur.
 // Contient les infos TMDB + les infos personnelles (statut, note, avis).
 // Stocké en JSON dans un fichier interne.

public class FilmLocal {

    // Données TMDB
    private int tmdbId;
    private String titre;
    private String synopsis;
    private String cheminAffiche;
    private double noteTmdb;
    private String dateSortie;
    private String genres;

    // Données personnelles de l'utilisateur
    private String statut;      // "À voir", "En cours", "Vu"
    private float notePerso;    // 0 à 5 étoiles
    private String avis;        // commentaire libre
    private String dateVision;  // date à laquelle il l'a vu

    public FilmLocal() {}

    // Constructeur depuis un Film (résultat de recherche)
    public FilmLocal(Film film) {
        this.tmdbId        = film.getId();
        this.titre         = film.getTitre();
        this.synopsis      = film.getSynopsis();
        this.cheminAffiche = film.getCheminAffiche();
        this.noteTmdb      = film.getNoteTmdb();
        this.dateSortie    = film.getDateSortie();
        this.genres        = "";
        this.statut        = "À voir";
        this.notePerso     = 0f;
        this.avis          = "";
        this.dateVision    = "";
    }

    // URL complète pour Glide
    public String getUrlAffiche() {
        if (cheminAffiche == null || cheminAffiche.isEmpty()) return "";
        return "https://image.tmdb.org/t/p/w500" + cheminAffiche;
    }

    public String getAnnee() {
        if (dateSortie != null && dateSortie.length() >= 4) return dateSortie.substring(0, 4);
        return "";
    }

    public int getTmdbId()                  { return tmdbId; }
    public void setTmdbId(int id)           { this.tmdbId = id; }

    public String getTitre()                { return titre; }
    public void setTitre(String t)          { this.titre = t; }

    public String getSynopsis()             { return synopsis; }
    public void setSynopsis(String s)       { this.synopsis = s; }

    public String getCheminAffiche()        { return cheminAffiche; }
    public void setCheminAffiche(String c)  { this.cheminAffiche = c; }

    public double getNoteTmdb()             { return noteTmdb; }
    public void setNoteTmdb(double n)       { this.noteTmdb = n; }

    public String getDateSortie()           { return dateSortie; }
    public void setDateSortie(String d)     { this.dateSortie = d; }

    public String getGenres()               { return genres; }
    public void setGenres(String g)         { this.genres = g; }

    public String getStatut()               { return statut; }
    public void setStatut(String s)         { this.statut = s; }

    public float getNotePerso()             { return notePerso; }
    public void setNotePerso(float n)       { this.notePerso = n; }

    public String getAvis()                 { return avis; }
    public void setAvis(String a)           { this.avis = a; }

    public String getDateVision()           { return dateVision; }
    public void setDateVision(String d)     { this.dateVision = d; }
}
