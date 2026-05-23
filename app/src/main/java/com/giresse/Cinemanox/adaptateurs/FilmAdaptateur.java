package com.giresse.Cinemanox.adaptateurs;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.giresse.Cinemanox.R;
import com.giresse.Cinemanox.modeles.FilmLocal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class FilmAdaptateur
        extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_SECTION = 0;
    private static final int TYPE_FILM = 1;

    private final Context contexte;
    private final List<Object> elements = new ArrayList<>();

    private OnFilmClickListener ecouteur;

    public interface OnFilmClickListener {
        void onFilmClick(FilmLocal film, int position);
        void onFilmLongClick(FilmLocal film, int position);
    }

    public void setEcouteur(OnFilmClickListener ecouteur) {
        this.ecouteur = ecouteur;
    }

    public FilmAdaptateur(Context contexte,
                          List<FilmLocal> films) {
        this.contexte = contexte;
        preparerListe(films);
    }

    public void mettreAJourFilms(List<FilmLocal> films) {
        preparerListe(films);
        notifyDataSetChanged();
    }

    private void preparerListe(List<FilmLocal> films) {

        elements.clear();

        if (films == null) return;

        Collections.sort(films,
                Comparator.comparing(FilmLocal::getStatut));

        String dernierStatut = "";

        for (FilmLocal film : films) {

            if (film == null) continue;

            String statut = film.getStatut();

            if (statut == null || statut.isEmpty()) {
                statut = "À voir";
            }

            if (!statut.equals(dernierStatut)) {
                dernierStatut = statut;
                elements.add(dernierStatut);
            }

            elements.add(film);
        }
    }

    @Override
    public int getItemViewType(int position) {

        if (elements.get(position) instanceof String) {
            return TYPE_SECTION;
        }

        return TYPE_FILM;
    }

    @Override
    public int getItemCount() {
        return elements.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        LayoutInflater inflater =
                LayoutInflater.from(contexte);

        if (viewType == TYPE_SECTION) {

            View vue = inflater.inflate(
                    R.layout.item_section,
                    parent,
                    false
            );

            return new SectionViewHolder(vue);
        }

        View vue = inflater.inflate(
                R.layout.item_film,
                parent,
                false
        );

        return new FilmViewHolder(vue);
    }

    @Override
    public void onBindViewHolder(
            @NonNull RecyclerView.ViewHolder holder,
            int position
    ) {

        if (holder instanceof SectionViewHolder) {

            String titre = (String) elements.get(position);

            ((SectionViewHolder) holder)
                    .textSection
                    .setText(titre);
        }

        else if (holder instanceof FilmViewHolder) {

            FilmLocal film =
                    (FilmLocal) elements.get(position);

            FilmViewHolder vh =
                    (FilmViewHolder) holder;

            // TITRE
            vh.textTitre.setText(film.getTitre());

            // STATUT
            vh.textStatut.setText(film.getStatut());

            // NOTE TMDB
            vh.textNoteTmdb.setText(
                    String.format("%.1f", film.getNoteTmdb())
            );

            // NOTE PERSO
            vh.ratingPerso.setRating(
                    film.getNotePerso()
            );

            // AVIS
            if (film.getAvis() != null
                    && !film.getAvis().trim().isEmpty()) {

                vh.textAvis.setVisibility(View.VISIBLE);
                vh.textAvis.setText(film.getAvis());

            } else {

                vh.textAvis.setVisibility(View.GONE);
            }

            // IMAGE
            Glide.with(contexte)
                    .load(film.getUrlAffiche())
                    .placeholder(R.drawable.ic_film_placeholder)
                    .error(R.drawable.ic_film_placeholder)
                    .into(vh.imageAffiche);

            // CLICK
            vh.itemView.setOnClickListener(v -> {
                if (ecouteur != null) {
                    ecouteur.onFilmClick(film, position);
                }
            });

            // LONG CLICK
            vh.itemView.setOnLongClickListener(v -> {

                if (ecouteur != null) {
                    ecouteur.onFilmLongClick(film, position);
                }

                return true;
            });
        }
    }

    static class SectionViewHolder
            extends RecyclerView.ViewHolder {

        TextView textSection;

        public SectionViewHolder(
                @NonNull View itemView
        ) {
            super(itemView);

            textSection =
                    itemView.findViewById(R.id.textSection);
        }
    }

    static class FilmViewHolder
            extends RecyclerView.ViewHolder {

        ImageView imageAffiche;

        TextView textTitre;
        TextView textStatut;
        TextView textNoteTmdb;
        TextView textAvis;

        RatingBar ratingPerso;

        public FilmViewHolder(
                @NonNull View itemView
        ) {
            super(itemView);

            imageAffiche =
                    itemView.findViewById(R.id.imageAffiche);

            textTitre =
                    itemView.findViewById(R.id.textTitre);

            textStatut =
                    itemView.findViewById(R.id.textStatut);

            textNoteTmdb =
                    itemView.findViewById(R.id.textNoteTmdb);

            textAvis =
                    itemView.findViewById(R.id.textAvis);

            ratingPerso =
                    itemView.findViewById(R.id.ratingPerso);
        }
    }
}