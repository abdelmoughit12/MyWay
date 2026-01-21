package com.example.locaguide;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.locaguide.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.example.locaguide.UserModel; // Import your UserModel class
import com.example.locaguide.UserAdapter; // Import your UserAdapter class
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class chat extends AppCompatActivity implements UserAdapter.OnUserItemClickListener {
    EditText searchInput;
    ImageButton searchButton;
    RecyclerView recyclerView;
    String searchTerm,uid , email,username,profilePictureUrl;
    UserAdapter userAdapter;
    List<UserModel> userList;
    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        bottomNavigationView = findViewById(R.id.bottom);
        searchInput = findViewById(R.id.seach_username_input);
        searchButton = findViewById(R.id.search_user_btn);
        recyclerView = findViewById(R.id.search_user_recycler_view);

        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.navchat) {
                    // Check if already on the Profile page (optional)
                    if (bottomNavigationView.getSelectedItemId() != R.id.navchat) {
                        // Do nothing or add any specific behavior
                        return true;
                    }
                } else if (itemId == R.id.navHome) {
                    // Check if already on the Home page
                    if (bottomNavigationView.getSelectedItemId() != R.id.navHome) {
                        Intent intent = new Intent(chat.this, Home.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                        startActivity(intent);
                        finish(); // Finish the current activity
                        overridePendingTransition(0, 0);  // Set transition animation to null

                        return true; // Returning true indicates that the item has been selected
                    }
                }else if (itemId == R.id.navfavorite) {
                    Intent intent = new Intent(chat.this, favorite.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    startActivity(intent);
                    finish();
                    overridePendingTransition(0, 0);  // Set transition animation to null
                    return true;
                }else if (itemId == R.id.navProfile) {
                    Intent intent = new Intent(chat.this, Profile.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    startActivity(intent);
                    finish();
                    overridePendingTransition(0, 0);  // Set transition animation to null
                    return true;
                }

                return false; // Returning false indicates that the item selection should be canceled
            }
        });


        userList = new ArrayList<>();
        userAdapter = new UserAdapter(userList, (Context) this, (UserAdapter.OnUserItemClickListener) this); // Pass 'this' as the listener
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(userAdapter);

        searchButton.setOnClickListener(v -> {
            searchTerm = searchInput.getText().toString();
            if (searchTerm.isEmpty() || searchTerm.length() < 3) {
                searchInput.setError("Invalid Username");
                Toast.makeText(this, "Invalid Username", Toast.LENGTH_SHORT).show(); // Display toast for invalid username
                return;
            }
            searchUsers(searchTerm);
        });


    }

    private void searchUsers(String searchTerm) {
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("user");
        Query query = usersRef.orderByChild("name").startAt(searchTerm).endAt(searchTerm + "\uf8ff");
        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                userList.clear();
                boolean found = false; // Flag to check if any users are found
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                     username = snapshot.child("name").getValue(String.class);
                     profilePictureUrl = snapshot.child("profileImage").getValue(String.class);
                    email = snapshot.child("email").getValue(String.class);
                    uid = snapshot.child("uid").getValue(String.class);
                    UserModel user = new UserModel(username, profilePictureUrl,email,uid);
                    userList.add(user);
                    found = true; // Set flag to true if any users are found
                }
                userAdapter.notifyDataSetChanged();
                if (!found) {
                    Toast.makeText(chat.this, "No users found", Toast.LENGTH_SHORT).show(); // Display toast for no users found
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(chat.this, "Failed to search users", Toast.LENGTH_SHORT).show();
            }
        });
    }


    @Override
    public void onUserItemClick(UserModel user) {
        String profileUrlString = user.getProfilePictureUrl();
        String defaultProfileUrlString = profilePictureUrl;

        Intent intent = new Intent(this, chatPage.class);
        if (profileUrlString != null) {
            intent.putExtra("pictor", profileUrlString);
        } else {
            intent.putExtra("pictor", defaultProfileUrlString);
        }

        String name = user.getUsername();
        String email = user.getEmail();
        String uid = user.getUid();

        intent.putExtra("name", name);
        intent.putExtra("email", email);
        intent.putExtra("uid", uid);

        startActivity(intent);
    }

}
