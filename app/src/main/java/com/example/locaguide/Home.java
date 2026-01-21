package com.example.locaguide;

import static android.widget.Toast.LENGTH_LONG;
import static android.widget.Toast.LENGTH_SHORT;
import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;
import static com.google.android.gms.common.config.GservicesValue.isInitialized;
import static com.google.android.libraries.places.api.Places.initializeWithNewPlacesApiEnabled;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.PhotoMetadata;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.model.RectangularBounds;
import com.google.android.libraries.places.api.model.Review;
import com.google.android.libraries.places.api.net.FetchPhotoRequest;
import com.google.android.libraries.places.api.net.FetchPlaceRequest;
import com.google.android.libraries.places.api.net.FetchPlaceResponse;
import com.google.android.libraries.places.api.net.PlacesClient;
import com.google.android.libraries.places.api.net.SearchByTextRequest;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class Home extends AppCompatActivity implements OnMapReadyCallback,DownloadImageListener {

    BottomNavigationView bottomNavigationView;
    private GoogleMap myMap;
    private String selectedPlaceId;
    private double scorePlace;
    private SearchView mapSearch;
    private Button topPlace;
    String summary;
    Bitmap img;
    private List<PhotoMetadata> getImageResourceId;
    LatLng topLing;
    static final String API_KEY = "AIzaSyD_JSMm4O7LIjEzUcaKmQyjdOzLXUl-GPU"; // Replace with your actual API key
    private static final Locale DEVICE_LOCALE = Locale.getDefault(); // Using device's locale for responses
    ImageView PC;
    private PlacesClient placesClient;
    private final int FINE_PERMISSION_CODE = 1;
    Location currentLocation;
    ImageView myloc;
    String toplocation;
    FusedLocationProviderClient fusedLocationProviderClient;
    private AutocompleteSupportFragment autocompleteFragment;
    static RecyclerView recyclerView;
    static PlaceAdapter placeAdapter;
    List<ModelTopPlace> placeList = new ArrayList<>();
    LinearLayout bottomSheetLayout;
    List<Review> reviews;
    public static List<ModelComent> commentsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Places.initialize(getApplicationContext(), API_KEY);
        Places.initializeWithNewPlacesApiEnabled(getApplicationContext(), API_KEY, DEVICE_LOCALE);
         bottomSheetLayout = findViewById(R.id.bottom_sheet);
        bottomNavigationView = findViewById(R.id.bottom);
        topPlace = findViewById(R.id.topPlace);
        myloc = findViewById(R.id.ic_gps);
        checkUserLoginStatus();
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
        Places.initialize(getApplicationContext(), "AIzaSyD_JSMm4O7LIjEzUcaKmQyjdOzLXUl-GPU");

        initializeWithNewPlacesApiEnabled( getApplicationContext(), API_KEY);
        if(isInitialized()){
            Toast.makeText(Home.this,"it is isInitialized",LENGTH_LONG).show();
        };


        placesClient = Places.createClient(this);
        autocompleteFragment = (AutocompleteSupportFragment) getSupportFragmentManager().findFragmentById(R.id.autocomplete_fragment);

        assert autocompleteFragment != null;
        autocompleteFragment.setPlaceFields(Arrays.asList(Place.Field.ID, Place.Field.NAME, Place.Field.LAT_LNG,Place.Field.ADDRESS_COMPONENTS,Place.Field.RATING,Place.Field.TYPES, Place.Field.PLUS_CODE));
        getLastLocation();

        autocompleteFragment.setOnPlaceSelectedListener(new PlaceSelectionListener() {
            @Override
            public void onPlaceSelected(@NonNull Place place) {

                selectedPlaceId = place.getId();
                 performLocationSearch(place.getName());
                performLocationSearch(Objects.requireNonNull(place.getAddressComponents()).toString());
            }

            @Override
            public void onError(@NonNull Status status) {
                Toast.makeText(Home.this, "Error: " + status.getStatusMessage(), LENGTH_SHORT).show();
            }
        });
        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.navProfile) {
                    // Check if already on the Profile page
                    if (bottomNavigationView.getSelectedItemId() != R.id.navProfile) {
                        Intent intent = new Intent(Home.this, Profile.class);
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
                } else if (itemId == R.id.navfavorite) {
                    Intent intent = new Intent(Home.this, favorite.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    startActivity(intent);
                    finish();
                    overridePendingTransition(0, 0);  // Set transition animation to null
                    return true;
                }else if (itemId == R.id.navchat) {
                    Intent intent = new Intent(Home.this, chat.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    startActivity(intent);
                    finish();
                    overridePendingTransition(0, 0);  // Set transition animation to null
                    return true;
                }

                return false; // Returning false indicates that the item selection should be canceled
            }
        });
        topPlace.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Assuming topLing is the location or criteria for fetching places
                getTopTouristPlaces(topLing);
                // Changer la visibilité pour la rendre visible
                bottomSheetLayout.setVisibility(View.VISIBLE);
            }
        });
        recyclerView = findViewById(R.id.recyclerViewTopPlaces);
        //get my location
        myloc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            getLastLocation();
            }
        });
    }

    private void getLastLocation() {
        // Check if location permissions are granted
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Request location permissions if not granted
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, FINE_PERMISSION_CODE);
            return;
        }

        // Attempt to fetch the last known location
        fusedLocationProviderClient.getLastLocation().addOnSuccessListener(this, new OnSuccessListener<Location>() {
            @Override
            public void onSuccess(Location location) {
                // Check if a valid location was obtained
                if (location != null) {
                    // Location obtained successfully
                    currentLocation = location;
                    LatLng mylatLng = new LatLng(location.getLatitude(), location.getLongitude());

                    topLing = mylatLng;
                    // Proceed with handling the location (e.g., displaying on map)
                    SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
                    if (mapFragment != null) {
                        mapFragment.getMapAsync(Home.this);
                    }
                } else {
                    // Handle case where last known location is null
                    Toast.makeText(Home.this, "Last known location is null", LENGTH_SHORT).show();
                    // Consider other methods for obtaining the location (e.g., requesting location updates)
                }
            }
        });
    }


    private void performLocationSearch(String location) {

        bottomSheetLayout.setVisibility(View.GONE);
        placeList.clear();

        List<Address> addressList = null;
        toplocation = location;
        try {
            if (location != null) {
                Geocoder geocoder = new Geocoder(Home.this);
                addressList = geocoder.getFromLocationName(location, 1);

                if (addressList != null && !addressList.isEmpty()) {
                    Address address = addressList.get(0);
                    LatLng latLng = new LatLng(address.getLatitude(), address.getLongitude());
                    topLing = latLng;

                    // Remove the old marker if it exists
                    if (myMap != null) {
                        myMap.clear(); // Clear existing markers
                    }

                    myMap.addMarker(new MarkerOptions().position(latLng).title(location));
                    myMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 8));

                    // Call the method to find top places when searching for cities
                } else {
                    // Handle the case when no address is found
                    Toast.makeText(Home.this, "No location found for: " + location, LENGTH_SHORT).show();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(Home.this, "Error performing location search. Please try again." + e.getMessage(), LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(Home.this, "An unexpected error occurred." + e.getMessage(), LENGTH_SHORT).show();
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        myMap = googleMap;

        try {
            if (currentLocation != null) {
                LatLng currentLatLng = new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude());
                myMap.addMarker(new MarkerOptions().position(currentLatLng).title("My Location"));
                myMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

                myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 10));
                googleMap.getUiSettings().setZoomControlsEnabled(true);
                Toast.makeText(this, "Map initialized successfully", LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Current location is null", LENGTH_SHORT).show();
            }
            googleMap.getUiSettings().setZoomControlsEnabled(true);
            Toast.makeText(this, "Map initialized successfully", LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error initializing the map: " + e.getMessage(), LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == FINE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLastLocation();
                Toast.makeText(this, " initializing the map: ", LENGTH_SHORT).show();

            } else {
                Toast.makeText(this, "Location permission is denied,please allow the permission", LENGTH_SHORT).show();
            }
        }
    }

    private void checkUserLoginStatus() {
        SharedPreferences sharedPreferences = getSharedPreferences("logindata", MODE_PRIVATE);
        Boolean isUserLoggedIn = sharedPreferences.getBoolean("logincounter", false);

        if (!isUserLoggedIn) {
            startActivity(new Intent(Home.this, Login.class));
            finish();
        }
    }

    private void getTopTouristPlaces(LatLng location) {
        try {
            // Set up the Places API request parameters
            List<Place.Field> placeFields = Arrays.asList(Place.Field.ID, Place.Field.NAME,Place.Field.PLUS_CODE, Place.Field.LAT_LNG,Place.Field.ADDRESS,Place.Field.ADDRESS_COMPONENTS,Place.Field.RATING,Place.Field.TYPES);

            FetchPlaceRequest request = FetchPlaceRequest.builder(selectedPlaceId, placeFields)
                    .build();

            // Use Places API client to fetch detailed information about the selected place
            placesClient.fetchPlace(request).addOnCompleteListener(task -> {
                try {
                    if (task.isSuccessful()) {
                        FetchPlaceResponse response = task.getResult();
                        Log.d("PlaceResponse", "Response: " + response);

                        // Check if detailed place information is available
                        if (response != null) {
                            Place place = response.getPlace();
                            findPlacesInCity(place);

                        } else {
                            Toast.makeText(Home.this, "No detailed information available for the selected place", LENGTH_SHORT).show();
                        }
                    } else {
                        // Handle unsuccessful task
                        Exception exception = task.getException();
                        if (exception != null) {
                            Toast.makeText(Home.this, "Error fetching place details: " + exception.getMessage(), LENGTH_SHORT).show();
                        }
                    }
                } catch (Exception e) {
                    Toast.makeText(Home.this, "An unexpected error occurred: " + e.getMessage(), LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            Toast.makeText(Home.this, "An unexpected error occurred: " + e.getMessage(), LENGTH_SHORT).show();
        }
    }

    public void findPlacesInCity(Place cityPlace) throws IOException {

        if (!isNetworkAvailable()) {
            throw new IOException("No internet connection available");
        }
        if (cityPlace == null) {
            Log.w("findPlacesInCity", "cityPlace is null");
            Toast.makeText(Home.this, "Sorry, couldn't identify the city. Please try again.", LENGTH_SHORT).show();
        }
        List<ModelTopPlace> filteredPlaceList = new ArrayList<>();

        // Specify the list of fields to return.
        List<Place.Field> placeFields = Arrays.asList(Place.Field.ID, Place.Field.NAME,
                Place.Field.PLUS_CODE, Place.Field.LAT_LNG, Place.Field.ADDRESS,
                Place.Field.ADDRESS_COMPONENTS, Place.Field.RATING, Place.Field.TYPES,
                Place.Field.PHOTO_METADATAS,Place.Field.REVIEWS,Place.Field.EDITORIAL_SUMMARY);


        LatLngBounds viewport = calculateViewport(cityPlace, 0.066); // Adjust buffer distance as needed
        if (viewport == null) {
            // Handle the case where viewport is null (e.g., show an error message)
            Toast.makeText(Home.this, "Error calculating viewport for the selected city. Please try again.", LENGTH_SHORT).show();
        }
// Extend the viewport's southwest and northeast corners by a buffer
        double buffer = 0.1;      // Adjust this value to control the extension

        LatLng extendedSouthwest = new LatLng(
                viewport.southwest.latitude - buffer,
                viewport.southwest.longitude - buffer
        );

        LatLng extendedNortheast = new LatLng(
                viewport.northeast.latitude + buffer,
                viewport.northeast.longitude + buffer
        );
        LatLngBounds extendedViewport = new LatLngBounds(extendedSouthwest, extendedNortheast);
        List<String> tourismTypes = new ArrayList<>();
        // Ajout des types existants
        tourismTypes.add("Top places to visite in " + cityPlace.getName());

        tourismTypes.add("meilleur lieu à visiter à" + cityPlace.getName());
        tourismTypes.add("point_of_interest");
        tourismTypes.add("park");
        tourismTypes.add("museum");
        tourismTypes.add("tourist_attraction");
        tourismTypes.add("art_gallery");
        tourismTypes.add("marina");
        tourismTypes.add("performing_arts_theater");
        tourismTypes.add("mosque");
        tourismTypes.add("synagogue");
        tourismTypes.add("church");
        tourismTypes.add("Beach areas");
        tourismTypes.add("Natural areas");
        tourismTypes.add("Areas known for culture and heritage");
        tourismTypes.add("Winter sport areas");
        tourismTypes.add("Towns and cities");
        tourismTypes.add("historical_site");  // Lieux d'importance historique
        tourismTypes.add("cultural_landmark");  // Lieux culturels
        tourismTypes.add("natural_wonder");  // Merveilles naturelles
        tourismTypes.add("architectural_structure");  // Structures architecturales
        tourismTypes.add("religious_site");  // Sites religieux
        tourismTypes.add("zoo");  // Zoos
        tourismTypes.add("aquarium");  // Aquariums
        tourismTypes.add("botanical_garden");  // Jardins botaniques
        tourismTypes.add("theater");  // Théâtres
        tourismTypes.add("concert_hall");  // Salles de concert
        tourismTypes.add("amusement_park");  // Parcs d'attractions
        tourismTypes.add("ski_resort");  // Stations de ski
        tourismTypes.add("beach");  // Plages
        tourismTypes.add("hiking_trail");  // Sentiers de randonnée
        tourismTypes.add("camping");  // Terrains de camping

        // Filter for top tourist places based on available information
        List<Place> filteredPlaces = new ArrayList<>();
        int downloadedImageCount = 0;
        for (int i = 0; i < tourismTypes.size(); i++) {
            final SearchByTextRequest searchByTextRequest = SearchByTextRequest.builder(
                            tourismTypes.get(i), placeFields)
                    .setMaxResultCount(20)
                    .setLocationRestriction(RectangularBounds.newInstance(extendedViewport))
                    .build();


            placesClient.searchByText(searchByTextRequest)
                    .addOnSuccessListener(response -> {
                        try {

                            for (int id = 0; id < response.getPlaces().size(); id++) {
                                Place place = response.getPlaces().get(id);
                                if (isTopTouristPlace(place)) {
                                    String name = place.getName();
                                    LatLng location = place.getLatLng();
                                    String idplace = place.getId();

                                    place.getAttributions();
                                    double score = scorePlace;
                                    Log.d(TAG, "findPlacesInCity: Top tourist place found: " + place.getName());
                                    try {

                                        // Télécharger l'image
                                        getDownloadedImage(place.getId(), place.getPhotoMetadatas().get(0), new DownloadImageListener() {
                                            @Override
                                            public void onImageDownloaded(Bitmap bitmap) {
                                                try {
                                                    List<Review> reviews = place.getReviews();

                                                    Collections.sort(placeList);

                                                    // Create a list to hold comments for this place

                                                    // Iterate through reviews and create ModelComent objects
                                                    for (int i = 0; i < Objects.requireNonNull(reviews).size() && i < 5; i++) {
                                                        String text = reviews.get(i).getText();
                                                        Double rating = reviews.get(i).getRating();
                                                        String authorName = reviews.get(i).getAuthorAttribution().getName();
                                                        ModelComent model = new ModelComent(authorName, text, rating);
                                                        commentsList.add(model);
                                                    } if(commentsList.isEmpty()){
                                                        Log.e(TAG, "comment list empty" );

                                                    }else{
                                                        Log.e(TAG, "comment list not empty" );

                                                    }
                                                    // Ajouter l'image téléchargée au modèle et à la liste
                                                    ModelTopPlace modelTopPlace = new ModelTopPlace(place.getId(),name, location, score, bitmap, summary, commentsList);

                                                    // Add ModelTopPlace to placeList
                                                    placeList.add(modelTopPlace);
                                                    placeAdapter = new PlaceAdapter(placeList);

                                                    recyclerView.setAdapter(placeAdapter);
                                                    recyclerView.setLayoutManager(new LinearLayoutManager(Home.this));
                                                }catch (Exception e){
                                                    Log.e(TAG, "Failed to go " + e.getMessage());

                                                }

                                                placeAdapter.setOnItemClickListener(new PlaceAdapter.OnItemClickListener() {
                                                    @Override
                                                    public void onItemClick(ModelTopPlace place) {
                                                        try {

                                                            Intent intent = new Intent(Home.this, CityDetails.class);

                                                            for (int i = 0;  i < 5; i++) {
                                                                String text = commentsList.get(i).getText();
                                                                Double rating = commentsList.get(i).getRating();
                                                                String authorName = commentsList.get(i).getName();

                                                                intent.putExtra("rating", rating);
                                                                intent.putExtra("text", text);
                                                                intent.putExtra("authorName", authorName);

                                                            }
                                                            if (summary == null){
                                                                summary = "No Description !";
                                                            }
                                                                intent.putExtra("idPlace",place.getId());
                                                                intent.putExtra("location", place.getLocation());
                                                                intent.putExtra("score", place.getScore());
                                                                intent.putExtra("placeName", place.getName());
                                                                intent.putExtra("summary", place.getSummary());
                                                                intent.putExtra("image", place.getImageBitmap());

                                                            startActivity(intent);
                                                        } catch (Exception e) {
                                                            Log.e(TAG, "Failed to go " + e.getMessage());
                                                        }
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onDownloadFailed(Exception exception) {
                                                Log.e("findPlacesInCity", "Failed to download image: " + exception.getMessage());
                                            }

                                        });
                                        Log.d(TAG, "placeList size: 222" + placeList.size());
                                    }catch (IndexOutOfBoundsException e) {
                                            Log.e("findPlacesInCity", "IndexOutOfBoundsException: " + e.getMessage());
                                            e.printStackTrace();
                                        }
                                    }

                            }
                        } catch (IndexOutOfBoundsException e) {
                            Log.e("findPlacesInCity", "IndexOutOfBoundsException: " + e.getMessage());
                            e.printStackTrace();
                        }
                    })
                    .addOnFailureListener(exception -> {
                        Log.e("findPlacesInCity", "Search failed: " + exception.getMessage());
                        Toast.makeText(Home.this, "An error occurred. Please try again later.", LENGTH_SHORT).show();
                    });

        }
    }

    public Bitmap getDownloadedImage(String placeId, PhotoMetadata photoMetadata, DownloadImageListener listener) {
    try {

        // Create a FetchPhotoRequest.
        FetchPhotoRequest photoRequest = FetchPhotoRequest.builder(photoMetadata)
                .setMaxWidth(500) // Optional.
                .setMaxHeight(300) // Optional.
                .build();

        // Start the download using PlacesClient.
        placesClient.fetchPhoto(photoRequest)
                .addOnSuccessListener(fetchPhotoResponse -> {
                    Bitmap downloadedBitmap = fetchPhotoResponse.getBitmap();
                    if (listener != null) {
                        listener.onImageDownloaded(downloadedBitmap);  // Notify listener with downloaded Bitmap
                        Log.d(TAG, "sussfyly: " );

                    }
                })
                .addOnFailureListener(exception -> {
                    Log.e("getDownloadedImage", "Échec de la récupération de l'image : " + exception.getMessage());
                    if (listener != null) {
                        listener.onDownloadFailed(exception);  // Notify listener about download failure
                    }
                });
        }catch (Exception e){
            Log.e("findPlacesInCity", "downloade: " + e.getMessage());

        }
        // Use the listener to handle the downloaded image or download failure.
        return null;
    }
    @Override
    public void onImageDownloaded(Bitmap bitmap) {
        if (bitmap != null) {
            img = bitmap;
            Toast.makeText(Home.this, "the image dowloaded", LENGTH_SHORT).show();

        } else {
            Toast.makeText(Home.this, "error in  image dowloaded", LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDownloadFailed(Exception exception) {
        Log.e("ImageDownload", "Failed to download image: " + exception.getMessage());

    }

    private boolean isTopTouristPlace(Place place) {

        Map<String, Double> criteria = new HashMap<>();
        criteria.put("beach", 4.0);
        criteria.put("corniche", 3.2);

        criteria.put("point_of_interest", 1.2);
        criteria.put("museum", 1.8);
        criteria.put("Kasbah", 2.8);

        criteria.put("historical_site", 2.5);
        criteria.put("architectural_structure", 1.0);
        criteria.put("religious_site", 1.2);
        criteria.put("park", 1.7);
        criteria.put("forest", 2.2);
        criteria.put("natural_wonder", 2.8);
        criteria.put("zoo", 2.2);

        criteria.put("amusement_park", 1.5); // Family entertainment

        criteria.put("art_gallery", 1.3); // Moderate audience with cultural appeal

        criteria.put("marina", 1.8); // Moderate activity, potential for sightseeing
        // Définir le seuil minimum
        if (hasWaterFeature(place) && (place.getPlaceTypes().contains("forest") ||place.getPlaceTypes().contains("beach") || place.getPlaceTypes().contains("water"))) {
            criteria.put("park_beach", 3.0); // Adjust the score based on relevance
        }
        final double MIN_SCORE = 10.5;
        double score = 0;

        List<String> excludedTypes = Arrays.asList("political", "cafe", "restaurant", "mosque","مقبرة","قبر","immeuble","موقف السيارات");

        boolean hasRelevantType = false;

        for (String type : place.getPlaceTypes()) {

            String typeName = type.toString().toLowerCase();

            if (excludedTypes.contains(typeName)) {

                return false; // Exclude political, cafe, restaurant, and non-tourist mosques

            } else if (criteria.containsKey(typeName)) {

                score += criteria.get(typeName);
                hasRelevantType = true; // Mark that a relevant type has been found
                if (typeName.equals("mosque") && isTouristMosque(place)) {
                    score += 1.5; // Bonus for tourist mosques
                }
            }

        }

        if (place.getRating() != null) {

            if(place.getRating()> 4.0) {
                score += Double.parseDouble(String.valueOf(place.getRating()));
            }
        }else {
            return false;
        }

        if (place.getPhotoMetadatas() != null && !place.getPhotoMetadatas().isEmpty()) {
            score += 0.5; // Increment the score if photo metadata is available
            getImageResourceId = place.getPhotoMetadatas();
        }else {
            return false;
        }

        if (place.getUserRatingsTotal() != null && place.getUserRatingsTotal() > (20)) {  // Adjust threshold as needed

            score += 1.8; // Bonus for high number of ratings
        }

        reviews = place.getReviews();

        if (reviews != null && !reviews.isEmpty()) {
            score += 0.5;
        }else {
            return false;
        }

         summary = place.getEditorialSummary();

        if (summary != null ) { // Implement a method to check for keywords

            score += 2.6; // Bonus for relevant keywords

        }

        // Appliquer les critères (version SDK 3.3.0)

        for (String type : place.getPlaceTypes()) {

            String typeName = type.toString().toLowerCase(); // Convertir et mettre en minuscule

            if (criteria.containsKey(typeName)) {

                score += criteria.get(typeName);

            }

        }
        scorePlace=score;
        return score >= MIN_SCORE;
    }
    private boolean hasWaterFeature(Place place) {
        // Check if the place name or type contains keywords related to water features
        String[] waterKeywords = {"waterfall", "cascade", "valley", "pond", "forest"};
        String placeName = place.getName().toLowerCase();
        List<String> placeTypes = place.getPlaceTypes();

        for (String keyword : waterKeywords) {
            if (placeName.contains(keyword) || placeTypes.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private boolean isTouristMosque(Place place) {
        return place.getName().toLowerCase().contains("tourist") ||
                place.getAddress().toLowerCase().contains("historical")||place.getAddress().toLowerCase().contains("visit")||place.getAddress().toLowerCase().contains("famous ") ;
    }
    private LatLngBounds calculateViewport(Place cityPlace, double buffer) {
        // Check if cityPlace is null
        if (cityPlace == null) {
            Log.w("calculateViewport", "cityPlace is null");
            return null;
        }

        // Get the location of the cityPlace
        LatLng location = cityPlace.getLatLng();
        if (location == null) {
            Log.w("calculateViewport", "Location is null for cityPlace: " + cityPlace.getName());
            return null;
        }

        // Calculate the southwest and northeast corners of the viewport
        double lat = location.latitude;
        double lng = location.longitude;
        LatLng southwest = new LatLng(lat - buffer, lng - buffer);
        LatLng northeast = new LatLng(lat + buffer, lng + buffer);

        // Create and return the LatLngBounds for the viewport
        return new LatLngBounds(southwest, northeast);
    }
    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
        return networkInfo != null && networkInfo.isConnected();
    }


}