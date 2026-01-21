package com.example.locaguide;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.locaguide.Model.chatModel;
import com.example.locaguide.adapter.ChatAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class chatPage extends AppCompatActivity {
    EditText messageInput;
    ImageButton sendButton;
    ImageView pictors, Back;
    TextView nom;
    RecyclerView recyclerView;
    String receiverId, receiverName, receiverProfilePictureUrl;
    ChatAdapter chatAdapter;
    List<chatModel> chatList;
    DatabaseReference messagesRef;
    FirebaseAuth mAuth;
    FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_page);

        messagesRef = FirebaseDatabase.getInstance().getReference().child("messages");
        messageInput = findViewById(R.id.msgText);
        sendButton = findViewById(R.id.sendbtn);
        recyclerView = findViewById(R.id.msg_rec);
        pictors = findViewById(R.id.pictorsTitle);
        Back = findViewById(R.id.Back);
        nom = findViewById(R.id.nom);


        Back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(chatPage.this, chat.class));
                finish();
            }
        });

        receiverId = getIntent().getStringExtra("uid");
        receiverName = getIntent().getStringExtra("name");
        receiverProfilePictureUrl = getIntent().getStringExtra("pictor");
        nom.setText(receiverName);
        Picasso.get().load(receiverProfilePictureUrl).into(pictors);
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        messagesRef = FirebaseDatabase.getInstance().getReference("messages");

        chatList = new ArrayList<>();

        chatAdapter = new ChatAdapter(chatList, this, currentUser.getUid()); // Pass the currentUser.getUid() here
        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);

        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(chatAdapter);
        loadChatHistory();

        sendButton.setOnClickListener(v -> {
            sendMessage();
        });
    }

    private void loadChatHistory() {
        Query query = messagesRef.child(currentUser.getUid()).child(receiverId).orderByChild("timestamp");
        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                chatList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    chatModel chat = snapshot.getValue(chatModel.class);
                    chatList.add(chat);
                }
                chatAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(chatPage.this, "Failed to load chat history", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendMessage() {
        String messageText = messageInput.getText().toString().trim();

        if (!messageText.isEmpty()) {
            long timestamp = System.currentTimeMillis();
            // Get a reference to the user node in the Realtime Database
            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser != null) {
                String userId = currentUser.getUid();
                DatabaseReference userReference = FirebaseDatabase.getInstance().getReference("user").child(userId);
                userReference.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            // Data exists, retrieve and update UI
                            String userName = dataSnapshot.child("name").getValue(String.class);
                            String profileImageUrl = dataSnapshot.child("profileImage").getValue(String.class);

                            // Create chatModel object with user information
                            chatModel message = new chatModel(userName, messageText, userId, receiverId, timestamp, profileImageUrl);
                            message.setSenderPicture(profileImageUrl);

                            // Push message to both sender and receiver nodes
                            DatabaseReference currentUserMessagesRef = messagesRef.child(userId).child(receiverId);
                            DatabaseReference receiverMessagesRef = messagesRef.child(receiverId).child(userId);

                            currentUserMessagesRef.push().setValue(message);
                            receiverMessagesRef.push().setValue(message);

                            // Clear input field after sending message
                            messageInput.setText("");
                        } else {
                            // Handle case where user data doesn't exist
                            Toast.makeText(chatPage.this, "User data does not exist", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Handle database error
                        Toast.makeText(chatPage.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                // Handle case where currentUser is null
                Toast.makeText(this, "User is not signed in", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Handle case where messageText is empty
            Toast.makeText(this, "Message cannot be empty", Toast.LENGTH_SHORT).show();
        }
    }
}