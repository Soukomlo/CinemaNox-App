package com.giresse.Cinemanox.modeles;


 // Film — données d'un film venant de TMDB.
 // Utilisé pour afficher les résultats de recherche.

public class Film {

    private int id;
    private String titre;
    private String synopsis;
    private String cheminAffiche;  // ex: "/abc123.jpg"
    private double noteTmdb;
    private String dateSortie;     // ex: "2018-12-14"

    public Film() {}

    public Film(int id, String titre, String synopsis,
                String cheminAffiche, double noteTmdb, String dateSortie) {
        this.id            = id;
        this.titre         = titre;
        this.synopsis      = synopsis;
        this.cheminAffiche = cheminAffiche;
        this.noteTmdb      = noteTmdb;
        this.dateSortie    = dateSortie;
    }

    // Retourne l'URL complète pour Glide
    public String getUrlAffiche() {
        if (cheminAffiche == null || cheminAffiche.isEmpty()) return "";
        return "https://image.tmdb.org/t/p/w500" + cheminAffiche;
    }

    // Retourne juste l'année depuis "2018-12-14" → "2018"
    public String getAnnee() {
        if (dateSortie != null && dateSortie.length() >= 4) {
            return dateSortie.substring(0, 4);
        }
        return "";
    }

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public String getTitre()                  { return titre; }
    public void setTitre(String titre)        { this.titre = titre; }

    public String getSynopsis()               { return synopsis; }
    public void setSynopsis(String synopsis)  { this.synopsis = synopsis; }

    public String getCheminAffiche()          { return cheminAffiche; }
    public void setCheminAffiche(String c)    { this.cheminAffiche = c; }

    public double getNoteTmdb()               { return noteTmdb; }
    public void setNoteTmdb(double n)         { this.noteTmdb = n; }

    public String getDateSortie()             { return dateSortie; }
    public void setDateSortie(String d)       { this.dateSortie = d; }
}
