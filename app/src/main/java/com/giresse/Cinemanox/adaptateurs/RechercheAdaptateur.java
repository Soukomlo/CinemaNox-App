package com.giresse.Cinemanox.adaptateurs;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.giresse.Cinemanox.R;
import com.giresse.Cinemanox.modeles.Film;

import java.util.List;


// RechercheAdaptateur — affiche les résultats de recherche TMDB.
// Même principe que FilmAdaptateur mais pour les objets Film (pas FilmLocal).

public class RechercheAdaptateur extends RecyclerView.Adapter<RechercheAdaptateur.ResultatViewHolder> {

    private List<Film> resultats;
    private Context contexte;

    // Interface pour écouter le clic sur un résultat
    public interface OnResultatClickListener {
        void onResultatClick(Film film);
    }

    private OnResultatClickListener ecouteur;

    public RechercheAdaptateur(Context contexte, List<Film> resultats) {
        this.contexte  = contexte;
        this.resultats = resultats;
    }

    public void setEcouteur(OnResultatClickListener ecouteur) {
        this.ecouteur = ecouteur;
    }

    @NonNull
    @Override
    public ResultatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vue = LayoutInflater.from(contexte).inflate(R.layout.item_resultat, parent, false);
        return new ResultatViewHolder(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultatViewHolder holder, int position) {
        Film film = resultats.get(position);

        // Titre
        holder.textTitre.setText(film.getTitre());

        // Année — on affiche juste les 4 premiers caractères de la date
        String annee = film.getAnnee();
        holder.textAnnee.setText(annee.isEmpty() ? "" : "· " + annee);

        // Note TMDB arrondie
        holder.textNote.setText(String.format("%.1f", film.getNoteTmdb()));

        // Affiche via Glide
        Glide.with(contexte)
                .load(film.getUrlAffiche())
                .placeholder(R.drawable.ic_film_placeholder)
                .error(R.drawable.ic_film_placeholder)
                .into(holder.imageAffiche);

        // Clic → ouvrir le détail
        holder.itemView.setOnClickListener(v -> {
            if (ecouteur != null) {
                ecouteur.onResultatClick(film);
            }
        });
    }

    @Override
    public int getItemCount() {
        return resultats.size();
    }

    // Remplace toute la liste et rafraîchit
    public void mettreAJourResultats(List<Film> nouveauxResultats) {
        this.resultats = nouveauxResultats;
        notifyDataSetChanged();
    }

    static class ResultatViewHolder extends RecyclerView.ViewHolder {
        ImageView imageAffiche;
        TextView  textTitre;
        TextView  textAnnee;
        TextView  textNote;

        ResultatViewHolder(@NonNull View itemView) {
            super(itemView);
            imageAffiche = itemView.findViewById(R.id.imageResultat);
            textTitre    = itemView.findViewById(R.id.textTitreResultat);
            textAnnee    = itemView.findViewById(R.id.textAnneeResultat);
            textNote     = itemView.findViewById(R.id.textNoteResultat);
        }
    }
}
