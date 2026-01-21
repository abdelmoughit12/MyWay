package com.example.locaguide;

import static com.example.locaguide.Home.commentsList;

import android.content.Intent;
import android.graphics.Bitmap;
import android.location.Location;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.maps.model.LatLng;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CityDetails extends AppCompatActivity  {
    ImageView back;
    RecyclerView recyclerView;
    AdapterComent adapterComent;
    ImageView IMAGE,favorite;
    TextView description;
    TextView name;
    String namel,id,summary;
    LatLng placeLocation;
    Double score;
    BottomNavigationView bottomNavigationView;
    private ModelTopPlace place;
    List<ModelComent> comentsList = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_city_details);
        bottomNavigationView = findViewById(R.id.bottom);
        favorite = findViewById(R.id.favorite);
        id = getIntent().getStringExtra("idPlace");
        score = getIntent().getDoubleExtra("score",0.0); // Set score to a default value

        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.navProfile) {
                    // Check if already on the Profile page
                    if (bottomNavigationView.getSelectedItemId() != R.id.navProfile) {
                        Intent intent = new Intent(CityDetails.this, Profile.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                        startActivity(intent);
                        finish();
                        overridePendingTransition(0, 0);  // Set transition animation to null
                        return true; // Returning true indicates that the item has been selected
                    }
                } else if (itemId == R.id.navHome) {
                    // Check if already on the Home page (optional)
                    if (bottomNavigationView.getSelectedItemId() != R.id.navHome) {
                        // Do nothing or add any specific behavior
                        return true;
                    }
                }

                return false; // Returning false indicates that the item selection should be canceled
            }
        });



        // Initialize views
        back = findViewById(R.id.Back);
        IMAGE = findViewById(R.id.citydetails_image);
        description = findViewById(R.id.citydetais_description);
        name = findViewById(R.id.cityName);

        // Set back button click listener
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(CityDetails.this, Home.class));
            }
        });

        // Populate RecyclerView with comments
        try {
            recyclerView = findViewById(R.id.recyclerViewComment);
            ModelComent commentList;
            for (int i = 0; i < commentsList.size(); i++) {
                String text = commentsList.get(i).getText();
                Double rating = commentsList.get(i).getRating();
                String authorName = commentsList.get(i).getName();
                commentList = new ModelComent(text, authorName, rating);
                comentsList.add(commentList);

            }
            namel = getIntent().getStringExtra("placeName");

            // Set name and description
            name.setText(getIntent().getStringExtra("placeName"));
             summary = getIntent().getStringExtra("summary");
            IMAGE.setImageBitmap(getIntent().getParcelableExtra("image"));
            if (summary != null) {
                description.setText(summary);
            } else {
                description.setText("No description for this place");
            }

            // Initialize adapter and set it to RecyclerView
            adapterComent = new AdapterComent(comentsList);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            Intent intent = getIntent();
            if (intent != null) {
                Serializable locationSerializable = intent.getSerializableExtra("location");
                if (locationSerializable != null && locationSerializable instanceof Location) {
                    android.location.Location location = (Location) locationSerializable;
                    // Now you have the Location object, you can use its methods to retrieve latitude, longitude, etc.
                    double latitude = location.getLatitude();
                    double longitude = location.getLongitude();
                    placeLocation = new LatLng(latitude, longitude);
                }
            }
            recyclerView.setAdapter(adapterComent);


        } catch (Exception e) {
            Log.e("Exception", "problem : " + e.getMessage());
            e.printStackTrace();

        }
        Log.e("CityDetails", "id is: " + id);
        if (id != null && !id.isEmpty()) {
            Log.e("CityDetails", "id is not null or empty");
        } else {
            Log.e("CityDetails", "id is null or empty");
        }

        place = new ModelTopPlace(
                UUID.randomUUID().toString(),
                namel,
                placeLocation,
                score,
                (Bitmap) getIntent().getParcelableExtra("image"),
                summary, // Set summary to an empty string
                comentsList // Use the initialized 'comentsList'

        );
        Log.d("ModelTopPlace", "ID: " + place.getId());
        Log.d("ModelTopPlace", "Name: " + place.getName());
        Log.d("ModelTopPlace", "Location: " + place.getLocation());
        Log.d("ModelTopPlace", "Score: " + place.getScore());
// Log the image bitmap if needed
        Log.d("ModelTopPlace", "Image: " + place.getImageBitmap());
        Log.d("ModelTopPlace", "Summary: " + place.getSummary());
        Log.d("ModelTopPlace", "CommentsList: " + place.getCommentsList());

        //favorite
        favorite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    // Toggle the favorite status of the place
                    place.toggleFavorite();

                    // Update the UI based on the favorite status
                    if (place.isFavorite()) {
                        // If the place is marked as a favorite, set the favorite button's image to the filled heart icon
                        favorite.setImageResource(R.drawable.baseline_favorite_24);
                    } else {
                        place.setFavorite(false);
                        favorite.setImageResource(R.drawable.baseline_favorite_border_24);
                    }

                    // Update the favorite status in Firebase
                    updateFavoriteStatusInFirebase(place.getId(), place.isFavorite());
                } catch (Exception e) {
                    Log.e("CityDetails", "Error toggling favorite status: " + e.getMessage());
                    e.printStackTrace();
                    // Handle the exception here, such as showing a toast message to the user
                }
            }
        });


    }
    private void updateFavoriteStatusInFirebase(String placeId, boolean isFavorite) {
        try {
            if (placeId == null) {
                // Handle the case when placeId is null
                throw new NullPointerException("placeId cannot be null");
            }

            // Get the current user's ID
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

            // Get a reference to the user's favorites node in Firebase Realtime Database
            DatabaseReference userFavoritesRef = FirebaseDatabase.getInstance().getReference("user").child(userId).child("favorites");

            // Create a map to store the favorite place information
            Map<String, Object> favoritePlaceMap = new HashMap<>();
            favoritePlaceMap.put("name", place.getName());
//            favoritePlaceMap.put("location", place.getLocation());
            favoritePlaceMap.put("score", place.getScore());
//            favoritePlaceMap.put("image", convertBitmapToUrl(place.getImageBitmap())); // Convert Bitmap to byte array
//            favoritePlaceMap.put("summary", place.getSummary());

            // Convert comments list to a list of maps
//            Map<String, Object> commentsMap = new HashMap<>();
//            for (int i = 0; i < place.getCommentsList().size(); i++) {
//                ModelComent comment = place.getCommentsList().get(i);
//                String commentKey = "comment_" + i; // Generate a key based on the index
//                Map<String, Object> commentMap = new HashMap<>();
//                commentMap.put("text", comment.getText());
//                commentMap.put("authorName", comment.getName());
//                commentMap.put("rating", comment.getRating());
//                commentsMap.put(commentKey, commentMap);
//            }
//            favoritePlaceMap.put("comments", commentsMap);

            // Update the favorite status in Firebase
            if (isFavorite) {
                // If the place is marked as a favorite, add it to the user's favorites
                userFavoritesRef.child(placeId).setValue(favoritePlaceMap);
            } else {
                // If the place is not marked as a favorite, remove it from the user's favorites
                userFavoritesRef.child(placeId).removeValue();
            }
        } catch (Exception e) {
            Log.e("CityDetails", "Error updating favorite status in Firebase: " + e.getMessage());
            e.printStackTrace();

            // Handle exceptions here, e.g. notify the user
        }
    }

    private String convertBitmapToUrl(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        String base64String = Base64.encodeToString(byteArray, Base64.DEFAULT);
        String imageUrl = "data:image/png;base64," + base64String;
        return imageUrl;
    }
}