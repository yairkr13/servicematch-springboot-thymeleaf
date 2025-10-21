package com.yair_omer.ex4.servicematch.service;

import com.yair_omer.ex4.servicematch.model.ServiceRequest;
import com.yair_omer.ex4.servicematch.model.User;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class SessionService {
    
    private static final String SEARCH_HISTORY_KEY = "searchHistory";
    private static final String RECENT_REQUESTS_KEY = "recentRequests";
    private static final String RECENT_PROFILES_KEY = "recentProfiles";
    private static final String USER_PREFERENCES_KEY = "userPreferences";
    private static final String FAVORITES_KEY = "favorites";
    
    private HttpSession getSession() {
        ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        return attr.getRequest().getSession(true);
    }
    
    // Search History Management
    @SuppressWarnings("unchecked")
    public void addSearchTerm(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) return;
        
        HttpSession session = getSession();
        List<SearchHistoryItem> history = (List<SearchHistoryItem>) session.getAttribute(SEARCH_HISTORY_KEY);
        
        if (history == null) {
            history = new ArrayList<>();
        }
        
        // Remove if already exists to avoid duplicates
        history.removeIf(item -> item.getSearchTerm().equalsIgnoreCase(searchTerm.trim()));
        
        // Add to beginning of list
        history.add(0, new SearchHistoryItem(searchTerm.trim(), LocalDateTime.now()));
        
        // Keep only last 10 searches
        if (history.size() > 10) {
            history = history.subList(0, 10);
        }
        
        session.setAttribute(SEARCH_HISTORY_KEY, history);
    }
    
    @SuppressWarnings("unchecked")
    public List<SearchHistoryItem> getSearchHistory() {
        HttpSession session = getSession();
        List<SearchHistoryItem> history = (List<SearchHistoryItem>) session.getAttribute(SEARCH_HISTORY_KEY);
        return history != null ? history : new ArrayList<>();
    }
    
    // Recently Viewed Requests
    @SuppressWarnings("unchecked")
    public void addRecentRequest(Long requestId, String title) {
        HttpSession session = getSession();
        List<RecentItem> recent = (List<RecentItem>) session.getAttribute(RECENT_REQUESTS_KEY);
        
        if (recent == null) {
            recent = new ArrayList<>();
        }
        
        // Remove if already exists
        recent.removeIf(item -> item.getId().equals(requestId));
        
        // Add to beginning
        recent.add(0, new RecentItem(requestId, title, LocalDateTime.now()));
        
        // Keep only last 5
        if (recent.size() > 5) {
            recent = recent.subList(0, 5);
        }
        
        session.setAttribute(RECENT_REQUESTS_KEY, recent);
    }
    
    @SuppressWarnings("unchecked")
    public List<RecentItem> getRecentRequests() {
        HttpSession session = getSession();
        List<RecentItem> recent = (List<RecentItem>) session.getAttribute(RECENT_REQUESTS_KEY);
        return recent != null ? recent : new ArrayList<>();
    }
    
    // Recently Viewed Profiles
    @SuppressWarnings("unchecked")
    public void addRecentProfile(Long userId, String name) {
        HttpSession session = getSession();
        List<RecentItem> recent = (List<RecentItem>) session.getAttribute(RECENT_PROFILES_KEY);
        
        if (recent == null) {
            recent = new ArrayList<>();
        }
        
        // Remove if already exists
        recent.removeIf(item -> item.getId().equals(userId));
        
        // Add to beginning
        recent.add(0, new RecentItem(userId, name, LocalDateTime.now()));
        
        // Keep only last 5
        if (recent.size() > 5) {
            recent = recent.subList(0, 5);
        }
        
        session.setAttribute(RECENT_PROFILES_KEY, recent);
    }
    
    @SuppressWarnings("unchecked")
    public List<RecentItem> getRecentProfiles() {
        HttpSession session = getSession();
        List<RecentItem> recent = (List<RecentItem>) session.getAttribute(RECENT_PROFILES_KEY);
        return recent != null ? recent : new ArrayList<>();
    }
    
    // User Preferences
    public void setUserPreference(String key, String value) {
        HttpSession session = getSession();
        @SuppressWarnings("unchecked")
        Map<String, String> preferences = (Map<String, String>) session.getAttribute(USER_PREFERENCES_KEY);
        
        if (preferences == null) {
            preferences = new HashMap<>();
        }
        
        preferences.put(key, value);
        session.setAttribute(USER_PREFERENCES_KEY, preferences);
    }
    
    public String getUserPreference(String key) {
        HttpSession session = getSession();
        @SuppressWarnings("unchecked")
        Map<String, String> preferences = (Map<String, String>) session.getAttribute(USER_PREFERENCES_KEY);
        
        return preferences != null ? preferences.get(key) : null;
    }
    
    // Favorites Management
    @SuppressWarnings("unchecked")
    public void addFavorite(Long requestId, String title) {
        HttpSession session = getSession();
        List<RecentItem> favorites = (List<RecentItem>) session.getAttribute(FAVORITES_KEY);
        
        if (favorites == null) {
            favorites = new ArrayList<>();
        }
        
        // Check if already exists
        if (favorites.stream().noneMatch(item -> item.getId().equals(requestId))) {
            favorites.add(new RecentItem(requestId, title, LocalDateTime.now()));
        }
        
        session.setAttribute(FAVORITES_KEY, favorites);
    }
    
    @SuppressWarnings("unchecked")
    public void removeFavorite(Long requestId) {
        HttpSession session = getSession();
        List<RecentItem> favorites = (List<RecentItem>) session.getAttribute(FAVORITES_KEY);
        
        if (favorites != null) {
            favorites.removeIf(item -> item.getId().equals(requestId));
            session.setAttribute(FAVORITES_KEY, favorites);
        }
    }
    
    @SuppressWarnings("unchecked")
    public List<RecentItem> getFavorites() {
        HttpSession session = getSession();
        List<RecentItem> favorites = (List<RecentItem>) session.getAttribute(FAVORITES_KEY);
        return favorites != null ? favorites : new ArrayList<>();
    }
    
    @SuppressWarnings("unchecked")
    public boolean isFavorite(Long requestId) {
        HttpSession session = getSession();
        List<RecentItem> favorites = (List<RecentItem>) session.getAttribute(FAVORITES_KEY);
        return favorites != null && favorites.stream().anyMatch(item -> item.getId().equals(requestId));
    }
    
    // Clear session data
    public void clearSessionData() {
        HttpSession session = getSession();
        session.removeAttribute(SEARCH_HISTORY_KEY);
        session.removeAttribute(RECENT_REQUESTS_KEY);
        session.removeAttribute(RECENT_PROFILES_KEY);
        session.removeAttribute(USER_PREFERENCES_KEY);
        session.removeAttribute(FAVORITES_KEY);
    }
    
    // Inner classes for session data
    public static class SearchHistoryItem {
        private String searchTerm;
        private LocalDateTime timestamp;
        
        public SearchHistoryItem(String searchTerm, LocalDateTime timestamp) {
            this.searchTerm = searchTerm;
            this.timestamp = timestamp;
        }
        
        public String getSearchTerm() { return searchTerm; }
        public LocalDateTime getTimestamp() { return timestamp; }
    }
    
    public static class RecentItem {
        private Long id;
        private String title;
        private LocalDateTime timestamp;
        
        public RecentItem(Long id, String title, LocalDateTime timestamp) {
            this.id = id;
            this.title = title;
            this.timestamp = timestamp;
        }
        
        public Long getId() { return id; }
        public String getTitle() { return title; }
        public LocalDateTime getTimestamp() { return timestamp; }
    }
}