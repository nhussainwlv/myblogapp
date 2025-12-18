package com.myblogapp.id2365963;

import android.content.Intent;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.BackgroundColorSpan;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SearchActivity extends AppCompatActivity implements SearchResultAdapter.OnSearchResultClickListener {
    
    private TextInputEditText searchEditText;
    private MaterialButton searchButton, clearButton;
    private RecyclerView searchResultsRecyclerView;
    private LinearLayout searchInfoLayout, noResultsLayout, initialStateLayout;
    private TextView searchResultsTextView, searchTimeTextView, noResultsMessageTextView;
    
    private DatabaseHelper dbHelper;
    private SearchResultAdapter searchResultAdapter;
    private List<SearchResult> searchResults;
    private String currentSearchQuery;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        
        initializeViews();
        setupToolbar();
        setupRecyclerView();
        setupListeners();
        
        dbHelper = new DatabaseHelper(this);
        
        // Check if search query was passed from main activity
        Intent intent = getIntent();
        if (intent.hasExtra("search_query")) {
            String searchQuery = intent.getStringExtra("search_query");
            searchEditText.setText(searchQuery);
            performSearch(searchQuery);
        }
    }
    
    private void initializeViews() {
        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);
        clearButton = findViewById(R.id.clearButton);
        
        searchResultsRecyclerView = findViewById(R.id.searchResultsRecyclerView);
        searchInfoLayout = findViewById(R.id.searchInfoLayout);
        noResultsLayout = findViewById(R.id.noResultsLayout);
        initialStateLayout = findViewById(R.id.initialStateLayout);
        
        searchResultsTextView = findViewById(R.id.searchResultsTextView);
        searchTimeTextView = findViewById(R.id.searchTimeTextView);
        noResultsMessageTextView = findViewById(R.id.noResultsMessageTextView);
    }
    
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.title_search_messages));
        }
    }
    
    private void setupRecyclerView() {
        searchResults = new ArrayList<>();
        searchResultAdapter = new SearchResultAdapter(this, searchResults);
        searchResultAdapter.setOnSearchResultClickListener(this);
        
        searchResultsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        searchResultsRecyclerView.setAdapter(searchResultAdapter);
    }
    
    private void setupListeners() {
        searchButton.setOnClickListener(v -> {
            String query = searchEditText.getText().toString().trim();
            if (!query.isEmpty()) {
                performSearch(query);
            }
        });
        
        clearButton.setOnClickListener(v -> {
            searchEditText.setText("");
            clearResults();
        });
        
        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            String query = searchEditText.getText().toString().trim();
            if (!query.isEmpty()) {
                performSearch(query);
            }
            return true;
        });
    }
    
    private void performSearch(String query) {
        currentSearchQuery = query;
        long startTime = System.currentTimeMillis();
        
        // Show loading state
        showLoadingState();
        
        // Perform search in background thread
        new Thread(() -> {
            List<Message> foundMessages = dbHelper.searchMessages(query);
            List<SearchResult> results = processSearchResults(foundMessages, query);
            
            long searchTime = System.currentTimeMillis() - startTime;
            
            runOnUiThread(() -> {
                displaySearchResults(results, query, searchTime);
            });
        }).start();
    }
    
    private List<SearchResult> processSearchResults(List<Message> messages, String query) {
        List<SearchResult> results = new ArrayList<>();
        String lowercaseQuery = query.toLowerCase();
        
        for (Message message : messages) {
            SearchResult result = new SearchResult();
            result.setMessage(message);
            result.setSearchQuery(query);
            
            // Determine where the match occurred
            List<String> matchLocations = new ArrayList<>();
            
            if (message.getTitle().toLowerCase().contains(lowercaseQuery)) {
                matchLocations.add("title");
            }
            if (message.getContent().toLowerCase().contains(lowercaseQuery)) {
                matchLocations.add("content");
            }
            if (message.getTags() != null && message.getTags().toLowerCase().contains(lowercaseQuery)) {
                matchLocations.add("tags");
            }
            
            result.setMatchLocations(String.join(", ", matchLocations));
            
            // Create highlighted snippet from content
            String snippet = createSnippet(message.getContent(), query, 150);
            result.setContentSnippet(snippet);
            
            results.add(result);
        }
        
        return results;
    }
    
    private String createSnippet(String content, String query, int maxLength) {
        String lowercaseContent = content.toLowerCase();
        String lowercaseQuery = query.toLowerCase();
        
        int queryIndex = lowercaseContent.indexOf(lowercaseQuery);
        
        if (queryIndex == -1) {
            // Query not found in content, return beginning
            return content.length() > maxLength ? 
                content.substring(0, maxLength) + "..." : content;
        }
        
        // Calculate snippet bounds
        int snippetStart = Math.max(0, queryIndex - 50);
        int snippetEnd = Math.min(content.length(), queryIndex + query.length() + 50);
        
        String snippet = content.substring(snippetStart, snippetEnd);
        
        // Add ellipsis if needed
        if (snippetStart > 0) {
            snippet = "..." + snippet;
        }
        if (snippetEnd < content.length()) {
            snippet = snippet + "...";
        }
        
        return snippet;
    }
    
    private void displaySearchResults(List<SearchResult> results, String query, long searchTime) {
        searchResults.clear();
        searchResults.addAll(results);
        searchResultAdapter.setSearchQuery(query);
        searchResultAdapter.notifyDataSetChanged();
        
        if (results.isEmpty()) {
            showNoResultsState(query);
        } else {
            showResultsState(results.size(), searchTime);
        }
    }
    
    private void showLoadingState() {
        searchResultsRecyclerView.setVisibility(View.GONE);
        searchInfoLayout.setVisibility(View.GONE);
        noResultsLayout.setVisibility(View.GONE);
        initialStateLayout.setVisibility(View.GONE);
    }
    
    private void showResultsState(int resultCount, long searchTime) {
        searchResultsRecyclerView.setVisibility(View.VISIBLE);
        searchInfoLayout.setVisibility(View.VISIBLE);
        noResultsLayout.setVisibility(View.GONE);
        initialStateLayout.setVisibility(View.GONE);
        
        searchResultsTextView.setText(getString(R.string.search_results_count, resultCount));
        searchTimeTextView.setText(getString(R.string.search_time, searchTime / 1000.0));
    }
    
    private void showNoResultsState(String query) {
        searchResultsRecyclerView.setVisibility(View.GONE);
        searchInfoLayout.setVisibility(View.GONE);
        noResultsLayout.setVisibility(View.VISIBLE);
        initialStateLayout.setVisibility(View.GONE);
        
        noResultsMessageTextView.setText("No results found for \"" + query + "\"");
    }
    
    private void clearResults() {
        searchResults.clear();
        searchResultAdapter.notifyDataSetChanged();
        
        searchResultsRecyclerView.setVisibility(View.GONE);
        searchInfoLayout.setVisibility(View.GONE);
        noResultsLayout.setVisibility(View.GONE);
        initialStateLayout.setVisibility(View.VISIBLE);
    }
    
    @Override
    public void onSearchResultClick(SearchResult searchResult) {
        Intent intent = new Intent(this, ViewMessageActivity.class);
        intent.putExtra("message", searchResult.getMessage());
        startActivity(intent);
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    // Helper class for search results
    public static class SearchResult {
        private Message message;
        private String searchQuery;
        private String matchLocations;
        private String contentSnippet;
        
        public Message getMessage() { return message; }
        public void setMessage(Message message) { this.message = message; }
        
        public String getSearchQuery() { return searchQuery; }
        public void setSearchQuery(String searchQuery) { this.searchQuery = searchQuery; }
        
        public String getMatchLocations() { return matchLocations; }
        public void setMatchLocations(String matchLocations) { this.matchLocations = matchLocations; }
        
        public String getContentSnippet() { return contentSnippet; }
        public void setContentSnippet(String contentSnippet) { this.contentSnippet = contentSnippet; }
        
        public SpannableString getHighlightedTitle() {
            return highlightText(message.getTitle(), searchQuery);
        }
        
        public SpannableString getHighlightedSnippet() {
            return highlightText(contentSnippet, searchQuery);
        }
        
        public SpannableString getHighlightedTags() {
            if (message.getTags() == null || message.getTags().isEmpty()) {
                return null;
            }
            return highlightText(message.getTags(), searchQuery);
        }
        
        private SpannableString highlightText(String text, String query) {
            if (text == null || query == null) {
                return new SpannableString(text != null ? text : "");
            }
            
            SpannableString spannableString = new SpannableString(text);
            Pattern pattern = Pattern.compile(Pattern.quote(query), Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(text);
            
            while (matcher.find()) {
                spannableString.setSpan(
                    new BackgroundColorSpan(0xFFFFEB3B), // Yellow highlight
                    matcher.start(),
                    matcher.end(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                );
            }
            
            return spannableString;
        }
    }
}