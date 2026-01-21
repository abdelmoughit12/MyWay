package com.example.locaguide;

import android.os.Parcel;
import android.os.Parcelable;

public class ModelComent implements Parcelable {
    private String authorName;
    private String text;
    private double rating;

    public ModelComent(String name, String text, double rating) {
        this.authorName = name;
        this.text = text;
        this.rating = rating;
    }

    public String getName() {
        return authorName;
    }

    public void setName(String name) {
        this.authorName = name;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    protected ModelComent(Parcel in) {
        authorName = in.readString();
        text = in.readString();
        rating = in.readDouble();
    }

    public static final Parcelable.Creator<ModelComent> CREATOR = new Parcelable.Creator<ModelComent>() {
        @Override
        public ModelComent createFromParcel(Parcel in) {
            return new ModelComent(in);
        }

        @Override
        public ModelComent[] newArray(int size) {
            return new ModelComent[size];
        }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(authorName);
        dest.writeString(text);
        dest.writeDouble(rating);
    }

    @Override
    public int describeContents() {
        return 0;
    }
}
