package com.example.locaguide;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.github.dhaval2404.imagepicker.ImagePicker;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;
import android.content.Intent;
import android.net.Uri;


import java.util.HashMap;
import java.util.Map;

public class Profile extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;

    Button logout;
    FirebaseAuth mAuth;
    FirebaseUser user;
    FirebaseFirestore firestore;

    TextView display, Name, phone,password;
    BottomNavigationView bottomNavigationView;
    FrameLayout frameLayout;
    DatabaseReference databaseReference;
    ImageView changeImg, editName, editPhone, editEmail,profileImage,editpassword;
    View imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        display = findViewById(R.id.tes);
        logout = findViewById(R.id.logout);
        mAuth = FirebaseAuth.getInstance();
        bottomNavigationView = findViewById(R.id.bottom);
        frameLayout = findViewById(R.id.Frameprofile);
        Name = findViewById(R.id.textView4);
        phone = findViewById(R.id.textView8);
        firestore = FirebaseFirestore.getInstance();
        changeImg = findViewById(R.id.change);
        imageUri = findViewById(R.id.imageView2);
        editName = findViewById(R.id.EditName);
        editPhone = findViewById(R.id.Editphone);
        profileImage = findViewById(R.id.imageprofile);
        editpassword = findViewById(R.id.EditPassword);
        password = findViewById(R.id.passwordTextView);

// Assuming togglePasswordCheckbox is the CheckBox or togglePasswordImageView is the ImageView

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // User is authenticated, proceed with loading the profile
            checkuserstatus();
//            loadFragment(new ProfileFragment(), true);
            loadUserData();
        } else {
            // User is not authenticated, redirect to login
//            Toast.makeText(Profile.this, "Please login to view your profile.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(Profile.this, Login.class));
            finish();
        }
        ///// edit profile
        editName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAlertDialog(" name");
            }
        });
        editPhone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAlertDialog(" phone");

            }
        });

        editpassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changepassword();            }
        });

        bottomNavigationView.setSelectedItemId(R.id.navProfile);

        //botom
        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.navProfile) {
                    // Check if already on the Profile page (optional)
                    if (bottomNavigationView.getSelectedItemId() != R.id.navProfile) {
                        // Do nothing or add any specific behavior
                        return true;
                    }
                } else if (itemId == R.id.navHome) {
                    // Check if already on the Home page
                    if (bottomNavigationView.getSelectedItemId() != R.id.navHome) {
                        Intent intent = new Intent(Profile.this, Home.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                        startActivity(intent);
                        finish(); // Finish the current activity
                        overridePendingTransition(0, 0);  // Set transition animation to null

                        return true; // Returning true indicates that the item has been selected
                    }
                }else if (itemId == R.id.navfavorite) {
                    Intent intent = new Intent(Profile.this, favorite.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    startActivity(intent);
                    finish();
                    overridePendingTransition(0, 0);  // Set transition animation to null
                    return true;
                }else if (itemId == R.id.navchat) {
                    Intent intent = new Intent(Profile.this, chat.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    startActivity(intent);
                    finish();
                    overridePendingTransition(0, 0);  // Set transition animation to null
                    return true;
                }

                return false; // Returning false indicates that the item selection should be canceled
            }
        });

        //////////

        logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    mAuth.signOut();
                    SharedPreferences sharedPreferences = getSharedPreferences("logindata", MODE_PRIVATE);
                    sharedPreferences.edit().clear().apply();
                    startActivity(new Intent(Profile.this, Login.class));
                    finish();
                } catch (Exception e) {
                    Toast.makeText(Profile.this, "Logout failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();

                }
            }
        });
        loadUserData();

    }

    @Override
    protected void onStart() {
        super.onStart();
        checkuserstatus();
    }

    void checkuserstatus() {
        SharedPreferences sharedPreferences = getSharedPreferences("logindata", MODE_PRIVATE);
        Boolean counter = sharedPreferences.getBoolean("logincounter", false);
        String email = sharedPreferences.getString("useremail", "");

        // Add log statements to check the values
        Log.d("SharedPreferences", "Counter: " + counter);
        Log.d("SharedPreferences", "Email: " + email);

        if (counter) {
            display.setText(email);
        } else {
            startActivity(new Intent(Profile.this, Login.class));
            finish();
        }
        changeImg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(Profile.this);
                builder.setTitle("Change Profile Image");
                builder.setMessage("Do you want to change or delete your profile image?");
                builder.setPositiveButton("Change", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Launch image picker to change the profile image
                        ImagePicker.with(Profile.this)
                                .crop()
                                .compress(1024)
                                .maxResultSize(1080, 1080)
                                .start();
                    }
                });
                builder.setNegativeButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Delete the profile image
                        updateProfileImage(null, true);
                    }
                });
                builder.setNeutralButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });
                builder.show();
            }
        });

        profileImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    FirebaseUser currentUser = mAuth.getCurrentUser();
                    if (currentUser != null) {
                        String userId = currentUser.getUid();
                        StorageReference storageReference = FirebaseStorage.getInstance().getReference("profile_images").child(userId);

                        Dialog dialog = new Dialog(Profile.this);
                        dialog.setContentView(R.layout.profile_image_dialog); // Utiliser la nouvelle mise en page pour le dialogue

                        // Trouver l'ImageView dans la mise en page du dialogue
                        ImageView dialogImageView = dialog.findViewById(R.id.dialogImageView);

                        // Charger l'image de profil dans l'ImageView en utilisant Picasso ou toute autre bibliothèque de chargement d'images
                        storageReference.getDownloadUrl().addOnSuccessListener(uri -> {
                            // Charger l'image de profil en utilisant l'URL récupéré
                            Picasso.get().load(uri.toString()).into(dialogImageView);
                            // Afficher le dialogue
                            dialog.show();
                        }).addOnFailureListener(e -> showToast("Erreur lors de l'obtention de l'URL de l'image de profil : " + e.getMessage()));
                    }
                } catch (Exception e) {
                    showToast("Erreur : " + e.getMessage());
                }
            }
        });


    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        try {
            if ( resultCode == RESULT_OK && data != null && data.getData() != null) {
                // Get the selected image URI
                Uri imageUri = data.getData();

                // Update the user's profile image in Firebase Storage
                updateProfileImage(imageUri,false);
            } else if (resultCode == ImagePicker.RESULT_ERROR) {
                showToast("Error: " + ImagePicker.getError(data));
            } else {
                showToast("Error: Image selection canceled");
            }
        } catch (Exception e) {
            showToast("Error  " + e.getMessage());
        }
    }

    private void updateProfileImage(Uri imageUri, boolean deleteImage) {
        try {
            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser != null) {
                String userId = currentUser.getUid();
                StorageReference storageReference = FirebaseStorage.getInstance().getReference("profile_images").child(userId);

                if (deleteImage) {
                    // Delete the profile image
                    storageReference.delete().addOnSuccessListener(aVoid -> {
                        // Remove the profileImage node from the Realtime Database
                        DatabaseReference userReference = FirebaseDatabase.getInstance().getReference("user").child(userId);
                        userReference.child("profileImage").removeValue();

                        // Set a default image or handle UI accordingly
                        ImageView imageView = findViewById(R.id.imageprofile);
                        imageView.setImageResource(R.drawable.profile);
                    }).addOnFailureListener(e -> showToast("Error deleting profile image: " + e.getMessage()));
                } else {
                    // Upload the new image to Firebase Storage
                    storageReference.putFile(imageUri)
                            .addOnSuccessListener(taskSnapshot -> {
                                // Get the download URL of the uploaded image
                                storageReference.getDownloadUrl().addOnSuccessListener(uri -> {
                                    // Save the download URL to the Realtime Database
                                    DatabaseReference userReference = FirebaseDatabase.getInstance().getReference("user").child(userId);
                                    userReference.child("profileImage").setValue(uri.toString());

                                    // Display the selected image in the 'imageUri' ImageView
                                    ImageView imageView = findViewById(R.id.imageprofile);
                                    imageView.setImageURI(imageUri);
                                });
                            })
                            .addOnFailureListener(e -> showToast("Error uploading image: " + e.getMessage()));
                }
            }
        } catch (Exception e) {
            showToast("Error updating profile image: " + e.getMessage());
        }
    }


    // Inside your loadUserData() method
    private void loadUserData() {
        try {
            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser != null) {
                String userId = currentUser.getUid();
                // Get a reference to the user node in the Realtime Database
                DatabaseReference userReference = FirebaseDatabase.getInstance().getReference("user").child(userId);

                // Add a ValueEventListener to listen for data changes
                userReference.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        try {
                            if (dataSnapshot.exists()) {
                                // Data exists, retrieve and update UI
                                String userName = dataSnapshot.child("name").getValue(String.class);
                                String userPhone = dataSnapshot.child("phone").getValue(String.class);
                                String userPassword = dataSnapshot.child("password").getValue(String.class);

                                // Set data in UI
                                if (userName != null && Name != null) {
                                    Name.setText(userName);
                                }
                                if (userPhone != null && phone != null) {
                                    phone.setText(userPhone);
                                }
                                else {
                                // Data does not exist in the Realtime Database
                                Log.d("RealtimeDatabase", "User data does not exist");
                                showToast("User data does not exist in the Realtime Database");
                            } if (!dataSnapshot.hasChild("favorites")) {
                                    // Initialize 'favorites' node in memory
                                    Map<String, Object> favorites = new HashMap<>();
                                    userReference.child("favorites").setValue(favorites);
                                    Log.d("RealtimeDatabase", "add favorites");

                                }
                            }
                        } catch (Exception e) {
                            showToast("Error processing user data: " + e.getMessage());
                        }
                        String profileImageUrl = dataSnapshot.child("profileImage").getValue(String.class);
                        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {

                            ImageView imageView = findViewById(R.id.imageprofile); // Replace with your ImageView ID
                            Picasso.get().load(profileImageUrl).into(imageView);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        try {
                            // Handle errors
                            Log.e("RealtimeDatabase", "Error fetching user data: " + databaseError.getMessage());
                            showToast("Error fetching user data: " + databaseError.getMessage());
                        } catch (Exception e) {
                            showToast("Error handling database error: " + e.getMessage());
                        }
                    }
                });

            } else {
                // Current user is null
                checkuserstatus();
            }
        } catch (Exception e) {
            showToast("Error loading user data: " + e.getMessage());
        }
    }

    private void showToast(String message) {
        runOnUiThread(() -> {
            Toast.makeText(Profile.this, message, Toast.LENGTH_SHORT).show();
        });
    }

    private void showAlertDialog(String fieldName) {
        AlertDialog.Builder builder = new AlertDialog.Builder(Profile.this);
        builder.setTitle("Edit your " + fieldName);
        LinearLayout linearLayout = new LinearLayout(this);
        EditText editText = new EditText(this);
        editText.setHint("Enter your new " + fieldName);
        editText.setMinEms(16);

        linearLayout.addView(editText);
        linearLayout.setPadding(10, 10, 10, 10);
        builder.setView(linearLayout);
        builder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                try {
                    String result = editText.getText().toString();
                    updateData(fieldName, result);

                } catch (Exception e) {
                    showToast("Error updating profile: " + e.getMessage());
                }
            }
        });

        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    private void updateData(String field, String value) {
        try {
            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser != null) {
                String userId = currentUser.getUid();
                DatabaseReference userReference = FirebaseDatabase.getInstance().getReference("user").child(userId);

                if ("name".equalsIgnoreCase(field.trim())) {
                    userReference.child("name").setValue(value);
                    showToast("Name updated successfully");
                    Name.setText(value);
                } else if ("phone".equals(field.trim())) {
                    userReference.child("phone").setValue(value);
                    showToast("Phone updated successfully");
                    phone.setText(value);
                } else if ("email".equals(field.trim() )) {
                    // Update email in the database if needed
                    userReference.child("email").setValue(value);
                    updateEmailWithPasswordDialog("new.email@example.com");
                }else {
                    showToast("Invalid field for updating");
                }
            } else {
                showToast("Error updating profile: User not authenticated");
            }
        } catch (Exception e) {
            showToast("Error updating profile: " + e.getMessage());
        }
    }
    private void updateEmailWithPasswordDialog(String newEmail) {
        // Create a custom dialog layout
        AlertDialog.Builder builder = new AlertDialog.Builder(Profile.this);
        builder.setTitle("Enter Current Password");

        View view = getLayoutInflater().inflate(R.layout.dialog_enter_password, null);
        EditText passwordEditText = view.findViewById(R.id.passwordEditText);

        builder.setView(view);

        builder.setPositiveButton("Continue", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String currentPassword = passwordEditText.getText().toString();
                beginEmailChange(newEmail, currentPassword);
            }
        });

        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void beginEmailChange(String newEmail, String password) {
        // Reauthenticate with the current password
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            AuthCredential credential = EmailAuthProvider.getCredential(currentUser.getEmail(), password);
            currentUser.reauthenticate(credential)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            // Start the email change process with verification
                            currentUser.updateEmail(newEmail)
                                    .addOnCompleteListener(completeTask -> {
                                        if (completeTask.isSuccessful()) {
                                            showToast("Email update initiated. Please verify the new email address in the confirmation email.");
                                        } else {
                                            showToast("Failed to initiate email update: " + completeTask.getException().getMessage());
                                        }
                                    });
                        } else {
                            showToast("Reauthentication failed. Please check your current password.");
                        }
                    });
        }
    }





    private void changepassword(){

        AlertDialog.Builder builder=new AlertDialog.Builder(this);
        builder.setTitle("Change Password");
        LinearLayout linearLayout=new LinearLayout(this);
        EditText mail= new EditText(this);
        mail.setHint("Enter your email");
        mail.setMinEms(16);

        linearLayout.addView(mail);
        linearLayout.setPadding(10,10,10,10);
        builder.setView(linearLayout);
       builder.setPositiveButton("Continue", new DialogInterface.OnClickListener() {
           @Override
           public void onClick(DialogInterface dialog, int which) {
               Intent intent = new Intent(Intent.ACTION_MAIN);
               intent.addCategory(Intent.CATEGORY_APP_EMAIL);
               intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
               String txt=mail.getText().toString().trim();
               beginrecovery(txt);
               startActivity(intent);
           }
       });


        builder.setNegativeButton("cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.create().show();
    }

    void beginrecovery(String email){
        mAuth.sendPasswordResetEmail(email).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if(task.isSuccessful()){
                    Toast.makeText(Profile.this,"Email sent..",Toast.LENGTH_SHORT).show();
                }
                else{
                    Toast.makeText(Profile.this,"failed",Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

}