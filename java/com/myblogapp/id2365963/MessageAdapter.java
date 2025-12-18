package com.myblogapp.id2365963;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {
    
    private List<Message> messages;
    private List<Message> selectedMessages;
    private Context context;
    private OnMessageClickListener listener;
    private boolean selectionMode = false;
    
    public interface OnMessageClickListener {
        void onMessageClick(Message message);
        void onMessageLongClick(Message message);
        void onSelectionChanged(int selectedCount);
    }
    
    public MessageAdapter(Context context, List<Message> messages) {
        this.context = context;
        this.messages = messages != null ? messages : new ArrayList<>();
        this.selectedMessages = new ArrayList<>();
    }
    
    public void setOnMessageClickListener(OnMessageClickListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = messages.get(position);
        
        holder.titleTextView.setText(message.getTitle());
        holder.contentTextView.setText(message.getContent());
        
        // Format timestamp
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy - HH:mm", Locale.getDefault());
        holder.timestampTextView.setText(sdf.format(new Date(message.getTimestamp())));
        
        // Show tags if available
        if (message.getTags() != null && !message.getTags().trim().isEmpty()) {
            holder.tagsTextView.setText("Tags: " + message.getTags());
            holder.tagsTextView.setVisibility(View.VISIBLE);
        } else {
            holder.tagsTextView.setVisibility(View.GONE);
        }
        
        // Handle image
        if (message.getImagePath() != null && !message.getImagePath().isEmpty()) {
            File imageFile = new File(message.getImagePath());
            if (imageFile.exists()) {
                holder.imageView.setVisibility(View.VISIBLE);
                Glide.with(context)
                        .load(imageFile)
                        .centerCrop()
                        .placeholder(R.drawable.ic_image_placeholder)
                        .error(R.drawable.ic_image_error)
                        .into(holder.imageView);
            } else {
                holder.imageView.setVisibility(View.GONE);
            }
        } else {
            holder.imageView.setVisibility(View.GONE);
        }
        
        // Handle selection mode
        if (selectionMode) {
            holder.checkBox.setVisibility(View.VISIBLE);
            holder.checkBox.setChecked(selectedMessages.contains(message));
        } else {
            holder.checkBox.setVisibility(View.GONE);
            holder.checkBox.setChecked(false);
        }
        
        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            if (selectionMode) {
                toggleSelection(message);
                notifyItemChanged(position);
            } else if (listener != null) {
                listener.onMessageClick(message);
            }
        });
        
        holder.itemView.setOnLongClickListener(v -> {
            if (!selectionMode) {
                enterSelectionMode();
                toggleSelection(message);
                notifyDataSetChanged();
                if (listener != null) {
                    listener.onMessageLongClick(message);
                }
            }
            return true;
        });
        
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!selectedMessages.contains(message)) {
                    selectedMessages.add(message);
                }
            } else {
                selectedMessages.remove(message);
            }
            if (listener != null) {
                listener.onSelectionChanged(selectedMessages.size());
            }
            
            if (selectedMessages.isEmpty()) {
                exitSelectionMode();
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return messages.size();
    }
    
    public void updateMessages(List<Message> newMessages) {
        this.messages = newMessages != null ? newMessages : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    public void enterSelectionMode() {
        selectionMode = true;
        selectedMessages.clear();
        notifyDataSetChanged();
    }
    
    public void exitSelectionMode() {
        selectionMode = false;
        selectedMessages.clear();
        notifyDataSetChanged();
        if (listener != null) {
            listener.onSelectionChanged(0);
        }
    }
    
    public boolean isSelectionMode() {
        return selectionMode;
    }
    
    public List<Message> getSelectedMessages() {
        return new ArrayList<>(selectedMessages);
    }
    
    public void clearSelection() {
        selectedMessages.clear();
        notifyDataSetChanged();
        if (listener != null) {
            listener.onSelectionChanged(0);
        }
    }
    
    private void toggleSelection(Message message) {
        if (selectedMessages.contains(message)) {
            selectedMessages.remove(message);
        } else {
            selectedMessages.add(message);
        }
        
        if (listener != null) {
            listener.onSelectionChanged(selectedMessages.size());
        }
        
        if (selectedMessages.isEmpty()) {
            exitSelectionMode();
        }
    }
    
    public static class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView;
        TextView contentTextView;
        TextView timestampTextView;
        TextView tagsTextView;
        ImageView imageView;
        CheckBox checkBox;
        
        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.titleTextView);
            contentTextView = itemView.findViewById(R.id.contentTextView);
            timestampTextView = itemView.findViewById(R.id.timestampTextView);
            tagsTextView = itemView.findViewById(R.id.tagsTextView);
            imageView = itemView.findViewById(R.id.imageView);
            checkBox = itemView.findViewById(R.id.checkBox);
        }
    }
}