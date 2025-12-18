package com.myblogapp.id2365963;

import android.content.Context;
import android.text.SpannableString;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SearchResultAdapter extends RecyclerView.Adapter<SearchResultAdapter.SearchResultViewHolder> {
    
    private Context context;
    private List<SearchActivity.SearchResult> searchResults;
    private String currentSearchQuery;
    private OnSearchResultClickListener listener;
    
    public interface OnSearchResultClickListener {
        void onSearchResultClick(SearchActivity.SearchResult searchResult);
    }
    
    public SearchResultAdapter(Context context, List<SearchActivity.SearchResult> searchResults) {
        this.context = context;
        this.searchResults = searchResults;
    }
    
    public void setOnSearchResultClickListener(OnSearchResultClickListener listener) {
        this.listener = listener;
    }
    
    public void setSearchQuery(String query) {
        this.currentSearchQuery = query;
    }
    
    @NonNull
    @Override
    public SearchResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_search_result, parent, false);
        return new SearchResultViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull SearchResultViewHolder holder, int position) {
        SearchActivity.SearchResult searchResult = searchResults.get(position);
        Message message = searchResult.getMessage();
        
        // Format and display timestamp
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        holder.timestampTextView.setText(sdf.format(new Date(message.getTimestamp())));
        
        // Display highlighted title
        SpannableString highlightedTitle = searchResult.getHighlightedTitle();
        if (highlightedTitle != null) {
            holder.titleTextView.setText(highlightedTitle);
        } else {
            holder.titleTextView.setText(message.getTitle());
        }
        
        // Display highlighted content snippet
        SpannableString highlightedSnippet = searchResult.getHighlightedSnippet();
        if (highlightedSnippet != null && highlightedSnippet.length() > 0) {
            holder.contentSnippetTextView.setText(highlightedSnippet);
            holder.contentSnippetTextView.setVisibility(View.VISIBLE);
        } else {
            holder.contentSnippetTextView.setVisibility(View.GONE);
        }
        
        // Display highlighted tags
        SpannableString highlightedTags = searchResult.getHighlightedTags();
        if (highlightedTags != null && highlightedTags.length() > 0) {
            holder.tagsTextView.setText("Tags: " + highlightedTags);
            holder.tagsTextView.setVisibility(View.VISIBLE);
        } else {
            holder.tagsTextView.setVisibility(View.GONE);
        }
        
        // Show image indicator if message has image
        if (message.getImagePath() != null && !message.getImagePath().isEmpty()) {
            File imageFile = new File(message.getImagePath());
            if (imageFile.exists()) {
                holder.hasImageIndicator.setVisibility(View.VISIBLE);
            } else {
                holder.hasImageIndicator.setVisibility(View.GONE);
            }
        } else {
            holder.hasImageIndicator.setVisibility(View.GONE);
        }
        
        // Display match details
        String matchDetails = "Found in: " + searchResult.getMatchLocations();
        holder.matchDetailsTextView.setText(matchDetails);
        
        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSearchResultClick(searchResult);
            }
        });
        
        holder.quickViewButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSearchResultClick(searchResult);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return searchResults.size();
    }
    
    public static class SearchResultViewHolder extends RecyclerView.ViewHolder {
        TextView timestampTextView;
        TextView matchIndicatorTextView;
        TextView titleTextView;
        TextView contentSnippetTextView;
        TextView tagsTextView;
        ImageView hasImageIndicator;
        TextView matchDetailsTextView;
        MaterialButton quickViewButton;
        
        public SearchResultViewHolder(@NonNull View itemView) {
            super(itemView);
            timestampTextView = itemView.findViewById(R.id.timestampTextView);
            matchIndicatorTextView = itemView.findViewById(R.id.matchIndicatorTextView);
            titleTextView = itemView.findViewById(R.id.titleTextView);
            contentSnippetTextView = itemView.findViewById(R.id.contentSnippetTextView);
            tagsTextView = itemView.findViewById(R.id.tagsTextView);
            hasImageIndicator = itemView.findViewById(R.id.hasImageIndicator);
            matchDetailsTextView = itemView.findViewById(R.id.matchDetailsTextView);
            quickViewButton = itemView.findViewById(R.id.quickViewButton);
        }
    }
}