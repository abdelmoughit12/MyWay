package com.example.locaguide;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class Register extends AppCompatActivity {
    Button registerBtn;
    EditText signupName, signuptele, signupEmail, signupPassword;
    TextView loginRedirectText;
    FirebaseAuth mAuth;
    DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReferenceFromUrl("https://locaguide-cd196-default-rtdb.firebaseio.com/");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        registerBtn = findViewById(R.id.signup_button);
        signupName = findViewById(R.id.signup_name);
        signuptele = findViewById(R.id.signup_tele);
        signupEmail = findViewById(R.id.signup_Email);
        signupPassword = findViewById(R.id.signup_password);
        loginRedirectText = findViewById(R.id.loginRedirectText);
        mAuth = FirebaseAuth.getInstance();

        loginRedirectText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Register.this, Login.class));
                finish();
            }
        });

        registerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String Name = signupName.getText().toString().trim();
                String Email = signupEmail.getText().toString().trim();
                String phone = signuptele.getText().toString().trim();
                String password = signupPassword.getText().toString().trim();

                // Check if any field is empty
                if (isEmpty(signupName, "Name") ||isEmpty(signuptele, "Phone")
                        ||isEmpty(signupEmail, "Email") || isEmpty(signupPassword, "Password")) {
                    return; // Stop registration if any field is empty
                }

                // Check email format
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(Email).matches()) {
                    Toast.makeText(Register.this, "Invalid email address", Toast.LENGTH_SHORT).show();
                    return; // Stop registration if email format is invalid
                }

                // Check email format
                if (!TextUtils.isEmpty(Email) && android.util.Patterns.EMAIL_ADDRESS.matcher(Email).matches()) {
                    // Proceed with registration
                    registerUser(Name, Email, phone, password);
                } else {
                    Toast.makeText(Register.this, "Invalid email address", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    void registerUser(String Name, String email, String phone, String password) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            String uid = user.getUid();
                            HashMap<Object, String> hashMap = new HashMap<>();
                            hashMap.put("email", email);
                            hashMap.put("uid", uid);
                            hashMap.put("name", Name);
                            hashMap.put("phone", phone);
                            hashMap.put("password", password);
                            hashMap.put("messagingId", uid); // Use UID as messaging ID

                            DatabaseReference reference = FirebaseDatabase.getInstance().getReference().child("user");
                            DatabaseReference messagesRef = FirebaseDatabase.getInstance().getReference().child("messages");
                            reference.child(uid).setValue(hashMap);
                            reference.child(uid).child("favorites").setValue(new HashMap<>());


                            sendVerificationEmail();
                        } else {
                            if (task.getException().getMessage().contains("email address is already in use")) {
                                Toast.makeText(Register.this, "Email address is already in use. Reset your password or use a different email.", Toast.LENGTH_LONG).show();
                                resetPassword(email);
                            } else {
                                Toast.makeText(Register.this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });
    }

    void sendVerificationEmail() {
        FirebaseUser firebaseUser = mAuth.getCurrentUser();
        if (firebaseUser != null) {
            firebaseUser.sendEmailVerification().addOnCompleteListener(new OnCompleteListener<Void>() {
                @Override
                public void onComplete(@NonNull Task<Void> task) {
                    if (task.isSuccessful()) {
                        Toast.makeText(Register.this, "Verification mail sent", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(Register.this, Login.class));
                        finish();
                    }
                }
            });
        }
    }

    void resetPassword(String email) {
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(Register.this, "Password reset email sent", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(Register.this, "Failed to send password reset email", Toast.LENGTH_SHORT).show();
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
