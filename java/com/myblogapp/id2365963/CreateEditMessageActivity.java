package com.myblogapp.id2365963;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CreateEditMessageActivity extends AppCompatActivity {
    
    private static final int REQUEST_CAMERA_PERMISSION = 100;
    private static final int REQUEST_STORAGE_PERMISSION = 101;
    
    private TextInputLayout titleInputLayout, contentInputLayout, tagsInputLayout;
    private TextInputEditText titleEditText, contentEditText, tagsEditText;
    private ImageView imagePreview;
    private MaterialButton selectImageButton, captureImageButton, removeImageButton;
    private MaterialButton saveButton, cancelButton;
    
    private DatabaseHelper dbHelper;
    private Message currentMessage;
    private String currentImagePath;
    private boolean isEditMode = false;
    
    // Activity result launchers
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private Uri photoURI;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_edit_message);
        
        initializeViews();
        setupToolbar();
        setupActivityResultLaunchers();
        setupListeners();
        
        dbHelper = new DatabaseHelper(this);
        
        // Check if editing existing message
        Intent intent = getIntent();
        if (intent.hasExtra("message")) {
            currentMessage = (Message) intent.getSerializableExtra("message");
            isEditMode = true;
            populateFields();
        }
        
        updateUI();
    }
    
    private void initializeViews() {
        titleInputLayout = findViewById(R.id.titleInputLayout);
        contentInputLayout = findViewById(R.id.contentInputLayout);
        tagsInputLayout = findViewById(R.id.tagsInputLayout);
        
        titleEditText = findViewById(R.id.titleEditText);
        contentEditText = findViewById(R.id.contentEditText);
        tagsEditText = findViewById(R.id.tagsEditText);
        
        imagePreview = findViewById(R.id.imagePreview);
        selectImageButton = findViewById(R.id.selectImageButton);
        captureImageButton = findViewById(R.id.captureImageButton);
        removeImageButton = findViewById(R.id.removeImageButton);
        
        saveButton = findViewById(R.id.saveButton);
        cancelButton = findViewById(R.id.cancelButton);
    }
    
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(isEditMode ? 
                getString(R.string.title_edit_message) : 
                getString(R.string.title_create_message));
        }
    }
    
    private void setupActivityResultLaunchers() {
        galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        handleSelectedImage(selectedImageUri);
                    }
                }
            }
        );
        
        cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    if (photoURI != null) {
                        handleCapturedImage();
                    }
                }
            }
        );
    }
    
    private void setupListeners() {
        selectImageButton.setOnClickListener(v -> openGallery());
        captureImageButton.setOnClickListener(v -> openCamera());
        removeImageButton.setOnClickListener(v -> removeImage());
        
        saveButton.setOnClickListener(v -> saveMessage());
        cancelButton.setOnClickListener(v -> handleBackPress());
    }
    
    private void populateFields() {
        if (currentMessage != null) {
            titleEditText.setText(currentMessage.getTitle());
            contentEditText.setText(currentMessage.getContent());
            tagsEditText.setText(currentMessage.getTags());
            
            if (currentMessage.getImagePath() != null && !currentMessage.getImagePath().isEmpty()) {
                currentImagePath = currentMessage.getImagePath();
                displayImage(currentImagePath);
            }
        }
    }
    
    private void updateUI() {
        if (isEditMode) {
            saveButton.setText("Update");
        } else {
            saveButton.setText("Save");
        }
    }
    
    private void openGallery() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 
                REQUEST_STORAGE_PERMISSION);
            return;
        }
        
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }
    
    private void openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                new String[]{Manifest.permission.CAMERA}, 
                REQUEST_CAMERA_PERMISSION);
            return;
        }
        
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = createImageFile();
            if (photoFile != null) {
                photoURI = FileProvider.getUriForFile(this,
                    getApplicationContext().getPackageName() + ".fileprovider",
                    photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                cameraLauncher.launch(takePictureIntent);
            }
        } else {
            Toast.makeText(this, getString(R.string.error_camera_not_available), 
                Toast.LENGTH_SHORT).show();
        }
    }
    
    private File createImageFile() {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        
        try {
            File image = File.createTempFile(imageFileName, ".jpg", storageDir);
            currentImagePath = image.getAbsolutePath();
            return image;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    private void handleSelectedImage(Uri imageUri) {
        try {
            // Copy image to app's private storage
            String fileName = "image_" + System.currentTimeMillis() + ".jpg";
            File internalFile = new File(getFilesDir(), fileName);
            
            // Copy the image
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
            FileOutputStream out = new FileOutputStream(internalFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
            out.close();
            
            currentImagePath = internalFile.getAbsolutePath();
            displayImage(currentImagePath);
            
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, getString(R.string.error_image_load_failed), 
                Toast.LENGTH_SHORT).show();
        }
    }
    
    private void handleCapturedImage() {
        if (currentImagePath != null) {
            displayImage(currentImagePath);
        }
    }
    
    private void displayImage(String imagePath) {
        File imageFile = new File(imagePath);
        if (imageFile.exists()) {
            imagePreview.setVisibility(View.VISIBLE);
            removeImageButton.setVisibility(View.VISIBLE);
            
            Glide.with(this)
                    .load(imageFile)
                    .centerCrop()
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_error)
                    .into(imagePreview);
        }
    }
    
    private void removeImage() {
        new AlertDialog.Builder(this)
                .setTitle("Remove Image")
                .setMessage(getString(R.string.confirm_remove_image))
                .setPositiveButton("Remove", (dialog, which) -> {
                    currentImagePath = null;
                    imagePreview.setVisibility(View.GONE);
                    removeImageButton.setVisibility(View.GONE);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    private void saveMessage() {
        String title = titleEditText.getText().toString().trim();
        String content = contentEditText.getText().toString().trim();
        String tags = tagsEditText.getText().toString().trim();
        
        // Validate input
        if (title.isEmpty()) {
            titleInputLayout.setError(getString(R.string.error_title_required));
            titleEditText.requestFocus();
            return;
        }
        
        if (content.isEmpty()) {
            contentInputLayout.setError(getString(R.string.error_content_required));
            contentEditText.requestFocus();
            return;
        }
        
        // Clear any previous errors
        titleInputLayout.setError(null);
        contentInputLayout.setError(null);
        
        // Save message in background thread
        new Thread(() -> {
            try {
                if (isEditMode) {
                    currentMessage.setTitle(title);
                    currentMessage.setContent(content);
                    currentMessage.setTags(tags);
                    currentMessage.setImagePath(currentImagePath);
                    
                    dbHelper.updateMessage(currentMessage);
                } else {
                    Message newMessage = new Message(title, content, currentImagePath, tags);
                    long id = dbHelper.addMessage(newMessage);
                    newMessage.setId(id);
                }
                
                runOnUiThread(() -> {
                    Toast.makeText(this, getString(R.string.success_message_saved), 
                        Toast.LENGTH_SHORT).show();
                    finish();
                });
                
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(this, getString(R.string.error_save_failed), 
                        Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }
    
    private void handleBackPress() {
        String title = titleEditText.getText().toString().trim();
        String content = contentEditText.getText().toString().trim();
        
        if (!title.isEmpty() || !content.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Discard Changes")
                    .setMessage(getString(R.string.confirm_discard_changes))
                    .setPositiveButton("Discard", (dialog, which) -> finish())
                    .setNegativeButton("Keep Editing", null)
                    .show();
        } else {
            finish();
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_create_edit, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == android.R.id.home) {
            handleBackPress();
            return true;
        } else if (id == R.id.action_save) {
            saveMessage();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (requestCode == REQUEST_CAMERA_PERMISSION) {
                openCamera();
            } else if (requestCode == REQUEST_STORAGE_PERMISSION) {
                openGallery();
            }
        } else {
            Toast.makeText(this, getString(R.string.permission_denied_message), 
                Toast.LENGTH_SHORT).show();
        }
    }
    
    @Override
    public void onBackPressed() {
        handleBackPress();
    }
}