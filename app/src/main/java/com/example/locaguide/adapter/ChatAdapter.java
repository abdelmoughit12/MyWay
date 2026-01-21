package com.example.locaguide.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.locaguide.Model.chatModel;
import com.example.locaguide.R;
import com.squareup.picasso.Picasso;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {
    private Object loadSenderProfilePicture = null;
    private List<chatModel> chatList;
    private Context context;
    private String currentUserId;

    public ChatAdapter(List<chatModel> chatList, Context context, String ui) {
        this.chatList = chatList;
        this.context = context;
        this.currentUserId = currentUserId;
        this.loadSenderProfilePicture = loadSenderProfilePicture;

    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_message, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        chatModel chat = chatList.get(position);
        chatModel previousChat = (position > 0) ? chatList.get(position - 1) : null;

        holder.messageTextView.setText(chat.getMessage());
       holder.nom.setText(chat.getName());
        if (chat.getSenderPicture() !=null &&!chat.getSenderPicture().isEmpty()) {
            Picasso.get().load(chat.getSenderPicture()).into(holder.profilePictureImageView);
            Log.d("ChatAdapter", "Sender picture: " + chat.getSenderPicture());
        }
        String senderProfilePictureUrl = chat.getSenderPicture();

        // Load the sender profile picture
        if (loadSenderProfilePicture != null) {
            loadSenderProfilePicture(context, holder.profilePictureImageView, senderProfilePictureUrl);
        }
    }

    private void loadSenderProfilePicture(Context context, ImageView imageView, String url) {
        Picasso.get().load(url).into(imageView);
        }

    @Override
    public int getItemCount() {
        return chatList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView messageTextView,nom;
        ImageView profilePictureImageView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            messageTextView = itemView.findViewById(R.id.messagetext);
            nom = itemView.findViewById(R.id.nom);
            profilePictureImageView = itemView.findViewById(R.id.pictors);
        }
    }
}
