package com.example.locaguide;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.locaguide.Model.favoritModel;
import com.example.locaguide.adapter.favoritAdapter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class favorite extends AppCompatActivity {
    BottomNavigationView bottomNavigationView;
    String userName;
    List<favoritModel> favotiteplace = new ArrayList<>();
    TextView Name;
    ImageView pictores;
    RecyclerView recyclerView;
    favoritAdapter adapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite);
        bottomNavigationView = findViewById(R.id.bottom);
        Name = findViewById(R.id.favname);
        pictores = findViewById(R.id.imageView);
        bottomNavigationView.setSelectedItemId(R.id.navfavorite);
        recyclerView = findViewById(R.id.recyclerView_favorite_places);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        //botom
        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.navfavorite) {
                    // Check if already on the Profile page (optional)
                    if (bottomNavigationView.getSelectedItemId() != R.id.navfavorite) {
                        // Do nothing or add any specific behavior
                        return true;
                    }
                } else if (itemId == R.id.navHome) {
                    // Check if already on the Home page
                    if (bottomNavigationView.getSelectedItemId() != R.id.navHome) {
                        Intent intent = new Intent(favorite.this, Home.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                        startActivity(intent);
                        finish(); // Finish the current activity
                        overridePendingTransition(0, 0);  // Set transition animation to null

                        return true; // Returning true indicates that the item has been selected
                    }
                }else if (itemId == R.id.navProfile) {
                    Intent intent = new Intent(favorite.this, Profile.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    startActivity(intent);
                    finish();
                    overridePendingTransition(0, 0);  // Set transition animation to null
                    return true;
                }else if (itemId == R.id.navchat) {
                    Intent intent = new Intent(favorite.this, chat.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    startActivity(intent);
                    finish();
                    overridePendingTransition(0, 0);  // Set transition animation to null
                    return true;
                }

                return false; // Returning false indicates that the item selection should be canceled
            }
        });

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        DatabaseReference favoritesRef = FirebaseDatabase.getInstance().getReference("user").child(userId).child("favorites");
        favoritesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    String placeName = snapshot.child("name").getValue(String.class);
                    // Ajouter le lieu favori à la liste
                    favotiteplace.add(new favoritModel(placeName));
                }
                adapter.notifyDataSetChanged();

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("user").child(userId);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                 userName = dataSnapshot.child("name").getValue(String.class);
                String profileImageUrl = dataSnapshot.child("profileImage").getValue(String.class);
                if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                    Picasso.get().load(profileImageUrl).into(pictores);
                }
                Name.setText(userName);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Gérer l'erreur si la récupération des données échoue
            }
        });
        adapter = new favoritAdapter(this, favotiteplace);
        recyclerView.setAdapter(adapter);
    }
}