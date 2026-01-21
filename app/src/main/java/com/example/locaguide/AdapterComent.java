package com.example.locaguide;

import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView; // Assuming you want to display an image for the author (optional)
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AdapterComent extends RecyclerView.Adapter<AdapterComent.PlaceViewHolder> {

    private static List<ModelComent> comentList; // Corrected casing
    private float maxScore; // Maximum score for rating

    public AdapterComent(List<ModelComent>  model) {
        if (comentList != null) {
            // Utilisez commentsList en toute sécurité ici
            int size = comentList.size();
        } else {
            Log.e(TAG, "comment list Adapter empty" );
        }

        this.comentList = model;
        this.maxScore = calculateMaxScore(); // Calculate the maximum score

    }

    @NonNull
    @Override
    public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.comment, parent, false);
        return new PlaceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        ModelComent coment = comentList.get(position);
        holder.comentName.setText(coment.getName()); // Assuming `getName()` exists for author name
        holder.comentText.setText(coment.getText());

        // Set the rating value based on the score of the place
        // Assuming `getMaxScore()` exists
        float ratingValue = (float) (coment.getRating() / maxScore) * 5; // Assuming `getMaxScore()` exists
        holder.rating.setRating(ratingValue);


    }

    @Override
    public int getItemCount() {
        return comentList.size();
    }

    public static class PlaceViewHolder extends RecyclerView.ViewHolder { // Corrected class name
        TextView comentName;
        TextView comentText;
        RatingBar rating;

        public PlaceViewHolder(@NonNull View itemView) {
            super(itemView);
            comentName = itemView.findViewById(R.id.NameUserComent);
            comentText = itemView.findViewById(R.id.CommentText);
            rating = itemView.findViewById(R.id.ratingComment);
            rating.setNumStars(5); // Set the maximum number of stars to 5

        }
    }
    private float calculateMaxScore() {
        float max = Float.MIN_VALUE;
        for (ModelComent comment : comentList) {
            if (comment.getRating() > max) {
                max = (float) comment.getRating();
            }
        }
        return max;
    }

}

