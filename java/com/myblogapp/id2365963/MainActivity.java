package com.myblogapp.id2365963;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements MessageAdapter.OnMessageClickListener {
    
    private RecyclerView messagesRecyclerView;
    private MessageAdapter messageAdapter;
    private SwipeRefreshLayout swipeRefreshLayout;
    private FloatingActionButton fab;
    private LinearLayout emptyStateLayout;
    private LinearLayout selectionControlsLayout;
    private TextView selectionCountTextView;
    private MaterialButton selectAllButton, deleteSelectedButton, cancelSelectionButton;
    private TextInputEditText searchEditText;
    private MaterialButton searchButton;
    
    private DatabaseHelper dbHelper;
    private List<Message> messages;
    private boolean isSelectionMode = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initializeViews();
        setupToolbar();
        setupRecyclerView();
        setupListeners();
        
        dbHelper = new DatabaseHelper(this);
        loadMessages();
    }
    
    private void initializeViews() {
        messagesRecyclerView = findViewById(R.id.messagesRecyclerView);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        fab = findViewById(R.id.fab);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        selectionControlsLayout = findViewById(R.id.selectionControlsLayout);
        selectionCountTextView = findViewById(R.id.selectionCountTextView);
        selectAllButton = findViewById(R.id.selectAllButton);
        deleteSelectedButton = findViewById(R.id.deleteSelectedButton);
        cancelSelectionButton = findViewById(R.id.cancelSelectionButton);
        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);
    }
    
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.app_name));
        }
    }
    
    private void setupRecyclerView() {
        messages = new ArrayList<>();
        messageAdapter = new MessageAdapter(this, messages);
        messageAdapter.setOnMessageClickListener(this);
        
        messagesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        messagesRecyclerView.setAdapter(messageAdapter);
    }
    
    private void setupListeners() {
        fab.setOnClickListener(v -> openCreateMessageActivity());
        
        swipeRefreshLayout.setOnRefreshListener(this::loadMessages);
        
        searchButton.setOnClickListener(v -> performSearch());
        
        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            performSearch();
            return true;
        });
        
        selectAllButton.setOnClickListener(v -> selectAllMessages());
        deleteSelectedButton.setOnClickListener(v -> deleteSelectedMessages());
        cancelSelectionButton.setOnClickListener(v -> exitSelectionMode());
    }
    
    private void loadMessages() {
        swipeRefreshLayout.setRefreshing(true);
        
        // Load messages from database in background thread
        new Thread(() -> {
            List<Message> loadedMessages = dbHelper.getAllMessages();
            
            runOnUiThread(() -> {
                messages.clear();
                messages.addAll(loadedMessages);
                messageAdapter.updateMessages(messages);
                
                updateEmptyState();
                swipeRefreshLayout.setRefreshing(false);
            });
        }).start();
    }
    
    private void updateEmptyState() {
        if (messages.isEmpty()) {
            messagesRecyclerView.setVisibility(View.GONE);
            emptyStateLayout.setVisibility(View.VISIBLE);
        } else {
            messagesRecyclerView.setVisibility(View.VISIBLE);
            emptyStateLayout.setVisibility(View.GONE);
        }
    }
    
    private void performSearch() {
        String searchQuery = searchEditText.getText().toString().trim();
        if (searchQuery.isEmpty()) {
            Toast.makeText(this, "Enter search terms", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Intent intent = new Intent(this, SearchActivity.class);
        intent.putExtra("search_query", searchQuery);
        startActivity(intent);
    }
    
    private void openCreateMessageActivity() {
        Intent intent = new Intent(this, CreateEditMessageActivity.class);
        startActivity(intent);
    }
    
    private void enterSelectionMode() {
        isSelectionMode = true;
        selectionControlsLayout.setVisibility(View.VISIBLE);
        fab.setVisibility(View.GONE);
        messageAdapter.enterSelectionMode();
    }
    
    private void exitSelectionMode() {
        isSelectionMode = false;
        selectionControlsLayout.setVisibility(View.GONE);
        fab.setVisibility(View.VISIBLE);
        messageAdapter.exitSelectionMode();
        updateSelectionCount(0);
    }
    
    private void selectAllMessages() {
        // This would require additional implementation in the adapter
        messageAdapter.clearSelection();
        for (Message message : messages) {
            // Add all messages to selection
        }
        updateSelectionCount(messages.size());
    }
    
    private void deleteSelectedMessages() {
        List<Message> selectedMessages = messageAdapter.getSelectedMessages();
        if (selectedMessages.isEmpty()) {
            Toast.makeText(this, "No messages selected", Toast.LENGTH_SHORT).show();
            return;
        }
        
        new AlertDialog.Builder(this)
                .setTitle("Delete Messages")
                .setMessage(getString(R.string.confirm_delete_messages, selectedMessages.size()))
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteMessages(selectedMessages);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    private void deleteMessages(List<Message> messagesToDelete) {
        new Thread(() -> {
            List<Long> messageIds = new ArrayList<>();
            for (Message message : messagesToDelete) {
                messageIds.add(message.getId());
            }
            
            dbHelper.deleteMessages(messageIds);
            
            runOnUiThread(() -> {
                loadMessages();
                exitSelectionMode();
                Toast.makeText(this, getString(R.string.success_messages_deleted), 
                    Toast.LENGTH_SHORT).show();
            });
        }).start();
    }
    
    private void deleteMessage(Message message) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Message")
                .setMessage(getString(R.string.confirm_delete_message))
                .setPositiveButton("Delete", (dialog, which) -> {
                    new Thread(() -> {
                        dbHelper.deleteMessage(message.getId());
                        runOnUiThread(() -> {
                            loadMessages();
                            Toast.makeText(this, getString(R.string.success_message_deleted), 
                                Toast.LENGTH_SHORT).show();
                        });
                    }).start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    @Override
    public void onMessageClick(Message message) {
        if (isSelectionMode) {
            return; // Let adapter handle selection
        }
        
        Intent intent = new Intent(this, ViewMessageActivity.class);
        intent.putExtra("message", message);
        startActivity(intent);
    }
    
    @Override
    public void onMessageLongClick(Message message) {
        if (!isSelectionMode) {
            enterSelectionMode();
        }
    }
    
    @Override
    public void onSelectionChanged(int selectedCount) {
        updateSelectionCount(selectedCount);
        
        if (selectedCount == 0 && isSelectionMode) {
            exitSelectionMode();
        }
    }
    
    private void updateSelectionCount(int count) {
        if (count == 1) {
            selectionCountTextView.setText(getString(R.string.selection_count_single, count));
        } else {
            selectionCountTextView.setText(getString(R.string.selection_count_multiple, count));
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_search) {
            Intent intent = new Intent(this, SearchActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_refresh) {
            loadMessages();
            return true;
        } else if (id == R.id.sort_newest) {
            sortMessages("newest");
            return true;
        } else if (id == R.id.sort_oldest) {
            sortMessages("oldest");
            return true;
        } else if (id == R.id.sort_title) {
            sortMessages("title");
            return true;
        } else if (id == R.id.action_export) {
            exportMessages();
            return true;
        } else if (id == R.id.action_settings) {
            // Open settings
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    private void sortMessages(String sortType) {
        switch (sortType) {
            case "newest":
                messages.sort((m1, m2) -> Long.compare(m2.getTimestamp(), m1.getTimestamp()));
                break;
            case "oldest":
                messages.sort((m1, m2) -> Long.compare(m1.getTimestamp(), m2.getTimestamp()));
                break;
            case "title":
                messages.sort((m1, m2) -> m1.getTitle().compareToIgnoreCase(m2.getTitle()));
                break;
        }
        messageAdapter.updateMessages(messages);
    }
    
    private void exportMessages() {
        // Implementation for exporting messages
        Toast.makeText(this, "Export functionality will be implemented", Toast.LENGTH_SHORT).show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadMessages(); // Refresh messages when returning to activity
    }
    
    @Override
    public void onBackPressed() {
        if (isSelectionMode) {
            exitSelectionMode();
        } else {
            super.onBackPressed();
        }
    }
}