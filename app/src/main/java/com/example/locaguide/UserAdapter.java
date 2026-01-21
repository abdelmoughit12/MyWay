package com.example.locaguide;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.locaguide.UserAdapter.OnUserItemClickListener;
import com.example.locaguide.UserModel; // Import your UserModel class
import com.squareup.picasso.Picasso;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {
    private List<UserModel> userList;
    private Context context;
    private OnUserItemClickListener listener;

    public UserAdapter(List<UserModel> userList, Context context, OnUserItemClickListener listener) {
        this.userList = userList;
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.search_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UserModel user = userList.get(position);
        holder.usernameTextView.setText(user.getUsername());
        Picasso.get().load(user.getProfilePictureUrl()).placeholder(R.drawable.profile).into(holder.profilePictureImageView);
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView profilePictureImageView;
        TextView usernameTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            profilePictureImageView = itemView.findViewById(R.id.profile_pic_image_view);
            usernameTextView = itemView.findViewById(R.id.user_name_text);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onUserItemClick(userList.get(position));
                }
            });
        }
    }

    public interface OnUserItemClickListener {
        void onUserItemClick(UserModel user);
    }
}
