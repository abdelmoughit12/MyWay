package com.example.locaguide;

import android.graphics.Bitmap;
import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.android.gms.maps.model.LatLng;

import java.util.ArrayList;
import java.util.List;

public class ModelTopPlace implements Comparable<ModelTopPlace>, Parcelable  {
    private  String id;
    private String name;
    private LatLng location;
    private double score;
    private Bitmap imageBitmap; // Nouveau champ pour stocker l'image sous forme de Bitmap
    private String summary;
    private double rating;
    List<ModelComent> commentsList = new ArrayList<>();
    private boolean isFavorite; // New field to indicate if the place is a favorite or not



    public ModelTopPlace(String id, String name, LatLng location, double score, Bitmap imageBitmap, String summary, List<ModelComent> commentsList) {
       this.id = id;
        this.name = name;
        this.location = location;
        this.score = score;
        this.imageBitmap = imageBitmap;
        this.summary = summary;
        this.rating = rating;
        this.commentsList = commentsList;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LatLng getLocation() {
        return location;
    }

    public void setLocation(LatLng location) {
        this.location = location;
    }

    public double getScore() {
        return score;
    }

    public Bitmap getImageBitmap() {
        return imageBitmap;
    }

    public void setImageBitmap(Bitmap imageBitmap) {
        this.imageBitmap = imageBitmap;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public List<ModelComent> getCommentsList() {
        return commentsList;
    }

    public void setCommentsList(List<ModelComent> commentsList) {
        this.commentsList = commentsList;
    }

    public void setScore(double score) {
        this.score = Double.parseDouble(String.format("%.2f", score));
    }


    @Override
    public int compareTo(ModelTopPlace other) {
        return Double.compare(other.getScore(), this.getScore());
    }

    public void toggleFavorite() {
        isFavorite = !isFavorite;
    }
    protected ModelTopPlace(Parcel in) {
        id = in.readString();
        name = in.readString();
        location = in.readParcelable(LatLng.class.getClassLoader());
        score = in.readDouble();
        imageBitmap = in.readParcelable(Bitmap.class.getClassLoader());
        summary = in.readString();
        commentsList = in.createTypedArrayList(ModelComent.CREATOR);
    }

    public static final Creator<ModelTopPlace> CREATOR = new Creator<ModelTopPlace>() {
        @Override
        public ModelTopPlace createFromParcel(Parcel in) {
            return new ModelTopPlace(in);
        }

        @Override
        public ModelTopPlace[] newArray(int size) {
            return new ModelTopPlace[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(name);
        dest.writeParcelable(location, flags);
        dest.writeDouble(score);
        dest.writeParcelable(imageBitmap, flags);
        dest.writeString(summary);
        dest.writeTypedList(commentsList);
    }

}
