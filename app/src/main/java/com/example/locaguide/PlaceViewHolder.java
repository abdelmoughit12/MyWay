package com.example.locaguide;

import android.support.annotation.NonNull;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

public class PlaceViewHolder extends RecyclerView.ViewHolder {
    TextView placeNameTextView;

    public PlaceViewHolder(@NonNull View itemView) {
        super(itemView);
        placeNameTextView = itemView.findViewById(R.id.recyclerViewTopPlaces);
    }
}
