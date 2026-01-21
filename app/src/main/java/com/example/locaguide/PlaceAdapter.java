package com.example.locaguide;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PlaceAdapter extends RecyclerView.Adapter<PlaceAdapter.PlaceViewHolder> {
    private static List<ModelTopPlace> placeList;
    private OnItemClickListener mListener;

    public interface OnItemClickListener {
        void onItemClick(ModelTopPlace place);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        mListener = listener;
    }

    public PlaceAdapter(List<ModelTopPlace> placeList) {
        this.placeList = placeList;
    }

    @NonNull
    @Override
    public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_top_place, parent, false);
        return new PlaceViewHolder(view, mListener);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        ModelTopPlace place = placeList.get(position);
        holder.placeNameTextView.setText(place.getName());
        holder.placeScoreTextView.setText(String.valueOf(place.getScore()));

        // Set the rating value based on the score of the place
        float ratingValue = (float) (place.getScore() / 28) * 5;
        holder.rating.setRating(ratingValue);

        Bitmap bitmap = place.getImageBitmap();
        if (bitmap != null) {
            holder.placeImageView.setImageBitmap(bitmap);
            holder.placeImageView.setTag(bitmap);
        } else {
            holder.placeImageView.setImageResource(R.drawable.bitmap);
        }
    }

    @Override
    public int getItemCount() {
        return placeList.size();
    }

    public static class PlaceViewHolder extends RecyclerView.ViewHolder {
        TextView placeNameTextView;
        TextView placeScoreTextView;
        ImageView placeImageView;
        RatingBar rating;


            public PlaceViewHolder(@NonNull View itemView, final OnItemClickListener listener) {
                super(itemView);
                placeNameTextView = itemView.findViewById(R.id.textTopPlaceName);
                placeScoreTextView = itemView.findViewById(R.id.textTopPlacescor);
                placeImageView = itemView.findViewById(R.id.imageTopPlace);
                rating = itemView.findViewById(R.id.ratingTopPlace);

                itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Log.d("ClickListener", "Item clicked!");
                        try {
                            if (listener != null) {
                                int position = getAdapterPosition();
                                if (position != RecyclerView.NO_POSITION) {
                                    ModelTopPlace place = placeList.get(position);

                                    // Récupérer le contexte à partir de la vue
                                    Context context = itemView.getContext();

                                    // Créer un intent pour lancer l'activité CityDetails
                                    Intent intent = new Intent(context, CityDetails.class);
                                    intent.putExtra("rating", place.getRating());
                                    intent.putExtra("placeName", place.getName());
                                    intent.putExtra("summary", place.getSummary());
                                    intent.putExtra("image", place.getImageBitmap());

                                    // Démarrer l'activité avec l'intent
                                    context.startActivity(intent);
                                }
                            }else{
                                Log.e("nulll", "null " );

                            }
                        } catch (Exception e) {
                            Log.e("passage", "Failed to go " + e.getMessage());
                        }
                    }
                });
            }
        }
    }
