package com.example.locaguide;

import static android.widget.Toast.LENGTH_LONG;
import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;


import static com.google.android.gms.common.config.GservicesValue.isInitialized;
import static com.google.android.libraries.places.api.Places.initializeWithNewPlacesApiEnabled;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.libraries.places.api.Places;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.Serializable;
import java.util.Locale;

public class locationPlace extends AppCompatActivity  implements OnMapReadyCallback {
    ImageView Back;
    GoogleMap gMaps;
    TextView cityName;
    LatLng locationLatLng;
    BottomNavigationView bottomNavigationView;
    static final String API_KEY = "AIzaSyD_JSMm4O7LIjEzUcaKmQyjdOzLXUl-GPU"; // Replace with your actual API key
    private static final Locale DEVICE_LOCALE = Locale.getDefault();
    String Name;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_place);
        Back= findViewById(R.id.Back2);
        cityName = findViewById(R.id.name);
        bottomNavigationView = findViewById(R.id.bottom);
        Places.initialize(getApplicationContext(), API_KEY);
        Places.initializeWithNewPlacesApiEnabled(getApplicationContext(), API_KEY, DEVICE_LOCALE);

        Places.initialize(getApplicationContext(), "AIzaSyD_JSMm4O7LIjEzUcaKmQyjdOzLXUl-GPU");

        initializeWithNewPlacesApiEnabled( getApplicationContext(), API_KEY);
        if(isInitialized()){
            Toast.makeText(locationPlace.this,"it is isInitialized",LENGTH_LONG).show();
        };
        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.navProfile) {
                    // Check if already on the Profile page
                    if (bottomNavigationView.getSelectedItemId() != R.id.navProfile) {
                        Intent intent = new Intent(locationPlace.this, Profile.class);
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

        Name = "Default City";
        Back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(locationPlace.this, CityDetails.class));
            }
        });
        cityName.setText(getIntent().getStringExtra("name"));
        Intent intent = getIntent();
        if (intent != null) {
            Serializable locationSerializable = intent.getSerializableExtra("location");
            if (locationSerializable != null && locationSerializable instanceof Location) {
                Location location = (Location) locationSerializable;
                // Now you have the Location object, you can use its latitude and longitude
                double latitude = 35.1651957;
                        location.getLatitude();
                double longitude = -3.0853428;
                        location.getLongitude();

                 locationLatLng = new LatLng(latitude, longitude);
                Log.e(TAG, "latlng corect: ");

                // Call a method to display the location on the map
                displayLocationOnMap(locationLatLng);
            }
        }
    }

    private void displayLocationOnMap(LatLng locationLatLng) {
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(locationPlace.this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        if (locationLatLng != null) {
            googleMap.addMarker(new MarkerOptions().position(locationLatLng).title("Place Location"));
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(locationLatLng, 8)); // Adjust the zoom level as needed
        }else{
            Log.e(TAG, "latlng dont pas: ");
        }
    }

}