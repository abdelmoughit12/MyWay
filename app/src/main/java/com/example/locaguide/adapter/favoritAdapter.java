package com.example.locaguide.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.locaguide.Model.favoritModel;
import com.example.locaguide.R;

import java.util.List;

public class favoritAdapter extends RecyclerView.Adapter<favoritAdapter.ViewHolder> {
    private List<favoritModel> favoritePlaces;
    private Context context;

    public favoritAdapter(Context context, List<favoritModel> favoritePlaces) {
        this.context = context;
        this.favoritePlaces = favoritePlaces;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.favorite_place_items, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        favoritModel favoritePlace = favoritePlaces.get(position);
        holder.textViewPlaceName.setText(favoritePlace.getName());
    }

    @Override
    public int getItemCount() {
        return favoritePlaces.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewPlaceName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewPlaceName = itemView.findViewById(R.id.textTopPlaceName);
        }
    }
}
