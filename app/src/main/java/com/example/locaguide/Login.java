package com.example.locaguide;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class Login extends AppCompatActivity {
    Button loginbtn;
    EditText txtEmail, txtPass;
    TextView registerRediriction, forgetpassword;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        loginbtn = findViewById(R.id.login_button);
        txtEmail = findViewById(R.id.login_Email);
        txtPass = findViewById(R.id.login_password);
        registerRediriction = findViewById(R.id.signupRedirectText);
        forgetpassword = findViewById(R.id.forgetpassword);

        mAuth = FirebaseAuth.getInstance();
        registerRediriction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Login.this, Register.class));
                finish();
            }
        });


        loginbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = txtEmail.getText().toString().trim();
                String password = txtPass.getText().toString().trim();
                if (isEmpty(txtEmail, "Email") || isEmpty(txtPass, "Password")) {
                    return; // Stop registration if any field is empty
                }
                loginuser(email, password);
            }
        });
        forgetpassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                recoverpassword();
            }
        });

    }

    void loginuser(String email, String password) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                if (user.isEmailVerified()) {
                                    String userId = user.getUid();

                                    DatabaseReference userRef = FirebaseDatabase.getInstance().getReference().child("user").child(userId);

                                    userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                        @Override
                                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                                            if (!dataSnapshot.hasChild("favorites")) {
                                                // Initialize 'favorites' node in memory
                                                Map<String, Object> favorites = new HashMap<>();
                                                userRef.child("favorites").setValue(favorites);
                                            }

                                            // Proceed with displaying user profile or favorite places
                                            // This could involve fetching user data and displaying it in your UI
                                        }

                                        @Override
                                        public void onCancelled(@NonNull DatabaseError databaseError) {
                                            // Handle database read error
                                        }
                                    });

                                    isverified();
                                savedata(email);
                                isverified();
                                startActivity(new Intent(Login.this, Home.class));
                                finish();
                                } else {
                                    showAlertDialog();
                                    mAuth.signOut();
                                }
                            } else {
                                // Handle the case where the user is null
                                Toast.makeText(Login.this, "User is null", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(Login.this, "Login failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }


                });
    }

    void isverified() {
        FirebaseUser firebaseUser = mAuth.getCurrentUser();
        Boolean flag = firebaseUser.isEmailVerified();
        if (flag) {

        } else {
            showAlertDialog();
            Toast.makeText(Login.this, "Please verify your email", Toast.LENGTH_SHORT).show();
            mAuth.signOut();
        }
    }
    private void showAlertDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(Login.this);
        builder.setTitle("Email Not Verified");
        builder.setMessage("Please verify your email now. You can login without email verification.");
        builder.setPositiveButton("Continue", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory(Intent.CATEGORY_APP_EMAIL);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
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

    void savedata(String email) {
        try {
            SharedPreferences sharedPreferences = getSharedPreferences("logindata", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("logincounter", true);
            editor.putString("useremail", email);

            // Commit changes immediately
            if (editor.commit()) {
                // Changes were successfully committed to SharedPreferences
                startActivity(new Intent(Login.this, Profile.class));
                finish();
            } else {
                // Handle the case where changes could not be committed
                Toast.makeText(Login.this, "Unable to save data", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Log or display the exception message for debugging
            Toast.makeText(Login.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }




    void recoverpassword(){

        AlertDialog.Builder builder=new AlertDialog.Builder(this);
        builder.setTitle("Recover Password");
        LinearLayout linearLayout=new LinearLayout(this);
        EditText mail= new EditText(this);
        mail.setHint("Enter your email");
        mail.setMinEms(16);

        linearLayout.addView(mail);
        linearLayout.setPadding(10,10,10,10);
        builder.setView(linearLayout);

        builder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String txt=mail.getText().toString().trim();
                beginrecovery(txt);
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
                    Toast.makeText(Login.this,"Email sent..",Toast.LENGTH_SHORT).show();
                }
                else{
                    Toast.makeText(Login.this,"failed",Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    private boolean isEmpty(EditText editText, String fieldName) {
        String text = editText.getText().toString().trim();
        if (TextUtils.isEmpty(text)) {
            editText.setError(fieldName + " is required");
            editText.requestFocus(); // Set focus to the empty field
            return true;
        }
        return false;
    }
}