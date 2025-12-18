package com.myblogapp.id2365963;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ViewMessageActivity extends AppCompatActivity {
    
    private TextView timestampTextView, titleTextView, tagsTextView, contentTextView;
    private ImageView messageImageView;
    private MaterialCardView imageCard;
    private MaterialButton editButton, shareButton, uploadButton, deleteButton;
    
    private DatabaseHelper dbHelper;
    private Message currentMessage;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_message);
        
        initializeViews();
        setupToolbar();
        setupListeners();
        
        dbHelper = new DatabaseHelper(this);
        
        // Get message from intent
        Intent intent = getIntent();
        if (intent.hasExtra("message")) {
            currentMessage = (Message) intent.getSerializableExtra("message");
            displayMessage();
        } else {
            Toast.makeText(this, "Error loading message", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
    
    private void initializeViews() {
        timestampTextView = findViewById(R.id.timestampTextView);
        titleTextView = findViewById(R.id.titleTextView);
        tagsTextView = findViewById(R.id.tagsTextView);
        contentTextView = findViewById(R.id.contentTextView);
        messageImageView = findViewById(R.id.messageImageView);
        imageCard = findViewById(R.id.imageCard);
        
        editButton = findViewById(R.id.editButton);
        shareButton = findViewById(R.id.shareButton);
        uploadButton = findViewById(R.id.uploadButton);
        deleteButton = findViewById(R.id.deleteButton);
    }
    
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.title_view_message));
        }
    }
    
    private void setupListeners() {
        editButton.setOnClickListener(v -> editMessage());
        shareButton.setOnClickListener(v -> shareMessage());
        uploadButton.setOnClickListener(v -> uploadMessage());
        deleteButton.setOnClickListener(v -> deleteMessage());
        
        messageImageView.setOnClickListener(v -> viewFullScreenImage());
    }
    
    private void displayMessage() {
        if (currentMessage == null) return;
        
        // Display timestamp
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy - HH:mm", Locale.getDefault());
        String formattedDate = sdf.format(new Date(currentMessage.getTimestamp()));
        timestampTextView.setText(getString(R.string.timestamp_created, formattedDate));
        
        // Display title
        titleTextView.setText(currentMessage.getTitle());
        
        // Display tags
        if (currentMessage.getTags() != null && !currentMessage.getTags().trim().isEmpty()) {
            tagsTextView.setText("Tags: " + currentMessage.getTags());
            tagsTextView.setVisibility(View.VISIBLE);
        } else {
            tagsTextView.setVisibility(View.GONE);
        }
        
        // Display content
        contentTextView.setText(currentMessage.getContent());
        
        // Display image if available
        if (currentMessage.getImagePath() != null && !currentMessage.getImagePath().isEmpty()) {
            File imageFile = new File(currentMessage.getImagePath());
            if (imageFile.exists()) {
                imageCard.setVisibility(View.VISIBLE);
                Glide.with(this)
                        .load(imageFile)
                        .centerCrop()
                        .placeholder(R.drawable.ic_image_placeholder)
                        .error(R.drawable.ic_image_error)
                        .into(messageImageView);
            } else {
                imageCard.setVisibility(View.GONE);
            }
        } else {
            imageCard.setVisibility(View.GONE);
        }
    }
    
    private void editMessage() {
        Intent intent = new Intent(this, CreateEditMessageActivity.class);
        intent.putExtra("message", currentMessage);
        startActivity(intent);
    }
    
    private void shareMessage() {
        if (currentMessage == null) return;
        
        StringBuilder shareText = new StringBuilder();
        shareText.append(currentMessage.getTitle()).append("\n\n");
        shareText.append(currentMessage.getContent());
        
        if (currentMessage.getTags() != null && !currentMessage.getTags().trim().isEmpty()) {
            shareText.append("\n\nTags: ").append(currentMessage.getTags());
        }
        
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_subject));
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText.toString());
        
        // If there's an image, we could also share it
        if (currentMessage.getImagePath() != null && !currentMessage.getImagePath().isEmpty()) {
            File imageFile = new File(currentMessage.getImagePath());
            if (imageFile.exists()) {
                // For now, just share text. Image sharing would require FileProvider setup
                // which we already have configured
            }
        }
        
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_chooser_title)));
    }
    
    private void uploadMessage() {
        if (currentMessage == null) return;
        
        // Show platform selection dialog
        String[] platforms = {
            getString(R.string.upload_platform_facebook),
            getString(R.string.upload_platform_instagram),
            getString(R.string.upload_platform_twitter),
            getString(R.string.upload_platform_linkedin)
        };
        
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.upload_choose_platform))
                .setItems(platforms, (dialog, which) -> {
                    String selectedPlatform = platforms[which];
                    uploadToPlatform(selectedPlatform);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    private void uploadToPlatform(String platform) {
        // Create sharing intent based on platform
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        
        StringBuilder shareText = new StringBuilder();
        shareText.append(currentMessage.getTitle()).append("\n\n");
        shareText.append(currentMessage.getContent());
        
        if (currentMessage.getTags() != null && !currentMessage.getTags().trim().isEmpty()) {
            shareText.append("\n\n").append(currentMessage.getTags());
        }
        
        intent.putExtra(Intent.EXTRA_TEXT, shareText.toString());
        
        // Try to target specific apps
        switch (platform) {
            case "Facebook":
                intent.setPackage("com.facebook.katana");
                break;
            case "Instagram":
                intent.setPackage("com.instagram.android");
                break;
            case "Twitter":
                intent.setPackage("com.twitter.android");
                break;
            case "LinkedIn":
                intent.setPackage("com.linkedin.android");
                break;
        }
        
        try {
            startActivity(intent);
            Toast.makeText(this, "Opening " + platform + "...", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            // If specific app not found, use generic share
            intent.setPackage(null);
            startActivity(Intent.createChooser(intent, "Share to " + platform));
        }
    }
    
    private void deleteMessage() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Message")
                .setMessage(getString(R.string.confirm_delete_message))
                .setPositiveButton("Delete", (dialog, which) -> {
                    new Thread(() -> {
                        dbHelper.deleteMessage(currentMessage.getId());
                        
                        // Delete associated image file if exists
                        if (currentMessage.getImagePath() != null) {
                            File imageFile = new File(currentMessage.getImagePath());
                            if (imageFile.exists()) {
                                imageFile.delete();
                            }
                        }
                        
                        runOnUiThread(() -> {
                            Toast.makeText(this, getString(R.string.success_message_deleted), 
                                Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    }).start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    private void viewFullScreenImage() {
        if (currentMessage.getImagePath() != null && !currentMessage.getImagePath().isEmpty()) {
            File imageFile = new File(currentMessage.getImagePath());
            if (imageFile.exists()) {
                // Create intent to view image in full screen
                // For now, just show a toast. Full implementation would create
                // a new activity or use an image viewer library
                Toast.makeText(this, "Full screen image view - to be implemented", 
                    Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_view_message, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_edit) {
            editMessage();
            return true;
        } else if (id == R.id.action_share) {
            shareMessage();
            return true;
        } else if (id == R.id.action_delete) {
            deleteMessage();
            return true;
        } else if (id == R.id.action_upload) {
            uploadMessage();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        
        // Reload message data in case it was edited
        if (currentMessage != null) {
            new Thread(() -> {
                Message updatedMessage = dbHelper.getMessage(currentMessage.getId());
                if (updatedMessage != null) {
                    currentMessage = updatedMessage;
                    runOnUiThread(this::displayMessage);
                }
            }).start();
        }
    }
}