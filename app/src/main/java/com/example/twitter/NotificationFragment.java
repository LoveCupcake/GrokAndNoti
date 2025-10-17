package com.example.twitter;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment for displaying X notifications.
 * Shows different types of notifications: likes, retweets, mentions, follows, and replies.
 * Supports filtering by tabs (All, Verified, Mentions) and pull-to-refresh.
 */
public class NotificationFragment extends Fragment {

    // ==================== UI Components ====================

    private RecyclerView rvNotifications;
    private SwipeRefreshLayout swipeRefresh;
    private TabLayout tabLayout;
    private LinearLayout emptyState;
    private ProgressBar progressBar;
    private ImageButton btnSettings;

    // ==================== Data ====================

    private NotificationAdapter adapter;
    private List<Notifications> notifications;
    private String currentFilter = "all"; // all, verified, mentions

    /**
     * Creates the view for this fragment
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notifications, container, false);

        initViews(view);
        setupRecyclerView();
        setupListeners();

        // Load notifications
        loadNotifications();

        return view;
    }

    /**
     * Initialize all view references
     */
    private void initViews(View view) {
        rvNotifications = view.findViewById(R.id.rv_notifications);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        tabLayout = view.findViewById(R.id.tab_layout);
        emptyState = view.findViewById(R.id.empty_state);
        progressBar = view.findViewById(R.id.progress_bar);
        btnSettings = view.findViewById(R.id.btn_settings);

        notifications = new ArrayList<>();
    }

    /**
     * Setup RecyclerView with adapter and layout manager
     */
    private void setupRecyclerView() {
        adapter = new NotificationAdapter(notifications, new NotificationAdapter.OnNotificationClickListener() {
            @Override
            public void onNotificationClick(Notifications notification) {
                handleNotificationClick(notification);
            }

            @Override
            public void onFollowClick(Notifications notification) {
                handleFollowClick(notification);
            }

            @Override
            public void onLikeClick(Notifications notification) {
                handleLikeClick(notification);
            }

            @Override
            public void onAvatarClick(Notifications.User user) {
                handleAvatarClick(user);
            }
        });

        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        rvNotifications.setLayoutManager(layoutManager);
        rvNotifications.setAdapter(adapter);
    }

    /**
     * Setup all click listeners and tab selection
     */
    private void setupListeners() {
        // Settings button
        btnSettings.setOnClickListener(v -> openSettings());

        // Swipe to refresh
        swipeRefresh.setOnRefreshListener(this::refreshNotifications);
        swipeRefresh.setColorSchemeColors(0xFF1D9BF0); // Twitter blue

        // Tab selection
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                handleTabSelection(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                // Not needed
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                // Scroll to top on reselect
                rvNotifications.smoothScrollToPosition(0);
            }
        });
    }

    /**
     * Load notifications from API
     */
    private void loadNotifications() {
        progressBar.setVisibility(View.VISIBLE);
        emptyState.setVisibility(View.GONE);

        // TODO: Replace with actual API call
        // For now, using mock data
        loadMockNotifications();

        /* Example API call:
        RetrofitClient.getXApi().getNotifications(
            RetrofitClient.getXAuth(),
            currentFilter
        ).enqueue(new Callback<List<Notification>>() {
            @Override
            public void onResponse(Call<List<Notification>> call, Response<List<Notification>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    notifications.clear();
                    notifications.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    updateEmptyState();
                } else {
                    showError("Failed to load notifications");
                }
            }

            @Override
            public void onFailure(Call<List<Notification>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                showError("Error: " + t.getMessage());
            }
        });
        */
    }

    /**
     * Refresh notifications (pull-to-refresh)
     */
    private void refreshNotifications() {
        // TODO: Replace with actual API call
        loadMockNotifications();
        swipeRefresh.setRefreshing(false);

        /* Example API call:
        RetrofitClient.getXApi().getNotifications(
            RetrofitClient.getXAuth(),
            currentFilter
        ).enqueue(new Callback<List<Notification>>() {
            @Override
            public void onResponse(Call<List<Notification>> call, Response<List<Notification>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    notifications.clear();
                    notifications.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    updateEmptyState();
                }
            }

            @Override
            public void onFailure(Call<List<Notification>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                showError("Error: " + t.getMessage());
            }
        });
        */
    }

    /**
     * Load mock notifications for testing
     * TODO: Remove this when API is ready
     */
    private void loadMockNotifications() {
        notifications.clear();

        // Mock notification 1: Like
        Notifications.User user1 = new Notifications.User("1", "johndoe", "John Doe",
                "https://via.placeholder.com/150");
        Notifications notif1 = new Notifications("1", Notifications.TYPE_LIKE, user1,
                System.currentTimeMillis() - 7200000); // 2 hours ago
        notif1.setTweetContent("This is my awesome tweet about Android development!");
        notif1.setAdditionalCount(5);
        notifications.add(notif1);

        // Mock notification 2: Follow
        Notifications.User user2 = new Notifications.User("2", "janesmith", "Jane Smith",
                "https://via.placeholder.com/150");
        user2.setVerified(true);
        Notifications notif2 = new Notifications("2", Notifications.TYPE_FOLLOW, user2,
                System.currentTimeMillis() - 3600000); // 1 hour ago
        notifications.add(notif2);

        // Mock notification 3: Retweet
        Notifications.User user3 = new Notifications.User("3", "devguru", "Dev Guru",
                "https://via.placeholder.com/150");
        Notifications notif3 = new Notifications("3", Notifications.TYPE_RETWEET, user3,
                System.currentTimeMillis() - 86400000); // 1 day ago
        notif3.setTweetContent("Check out this amazing tutorial on building Android apps!");
        notif3.setTweetImageUrl("https://via.placeholder.com/300x200");
        notifications.add(notif3);

        // Mock notification 4: Mention
        Notifications.User user4 = new Notifications.User("4", "techfan", "Tech Fan",
                "https://via.placeholder.com/150");
        Notifications notif4 = new Notifications("4", Notifications.TYPE_MENTION, user4,
                System.currentTimeMillis() - 1800000); // 30 min ago
        notif4.setTweetContent("Hey @you, check this out!");
        notifications.add(notif4);

        // Mock notification 5: Reply
        Notifications.User user5 = new Notifications.User("5", "coder123", "Coder 123",
                "https://via.placeholder.com/150");
        Notifications notif5 = new Notifications("5", Notifications.TYPE_REPLY, user5,
                System.currentTimeMillis() - 10800000); // 3 hours ago
        notif5.setTweetContent("Great point! I totally agree with your perspective on this.");
        notifications.add(notif5);

        progressBar.setVisibility(View.GONE);
        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    /**
     * Handle tab selection to filter notifications
     */
    private void handleTabSelection(int position) {
        switch (position) {
            case 0: // All
                currentFilter = "all";
                break;
            case 1: // Verified
                currentFilter = "verified";
                break;
            case 2: // Mentions
                currentFilter = "mentions";
                break;
        }

        loadNotifications();
    }

    /**
     * Handle notification click - navigate to relevant content
     */
    private void handleNotificationClick(Notifications notification) {
        // Mark as read
        notification.setRead(true);
        adapter.notifyDataSetChanged();

        // Navigate based on notification type
        switch (notification.getType()) {
            case Notifications.TYPE_LIKE:
            case Notifications.TYPE_RETWEET:
            case Notifications.TYPE_REPLY:
            case Notifications.TYPE_QUOTE:
                // Open tweet detail
                if (notification.getTweetId() != null) {
                    openTweetDetail(notification.getTweetId());
                }
                break;

            case Notifications.TYPE_FOLLOW:
                // Open user profile
                if (notification.getUser() != null) {
                    openUserProfile(notification.getUser().getUserId());
                }
                break;

            case Notifications.TYPE_MENTION:
                // Open mentioned tweet
                if (notification.getTweetId() != null) {
                    openTweetDetail(notification.getTweetId());
                }
                break;
        }
    }

    /**
     * Handle follow button click
     */
    private void handleFollowClick(Notifications notification) {
        // TODO: Implement follow API call
        Toast.makeText(getContext(),
                "Following " + notification.getUser().getDisplayName(),
                Toast.LENGTH_SHORT).show();

        /* Example API call:
        RetrofitClient.getXApi().followUser(
            RetrofitClient.getXAuth(),
            notification.getUser().getUserId()
        ).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Followed!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showError("Failed to follow");
            }
        });
        */
    }

    /**
     * Handle like button click (if you add like functionality to notifications)
     */
    private void handleLikeClick(Notifications notification) {
        // TODO: Implement like notification functionality
        // This could be used to like the tweet that was mentioned in the notification
        if (notification.getTweetId() != null) {
            Toast.makeText(getContext(),
                    "Liking tweet from notification",
                    Toast.LENGTH_SHORT).show();

            // Example: Navigate to tweet or like it directly
            // openTweetDetail(notification.getTweetId());
        }
    }

    /**
     * Handle avatar click - open user profile
     */
    private void handleAvatarClick(Notifications.User user) {
        openUserProfile(user.getUserId());
    }

    /**
     * Open settings
     */
    private void openSettings() {
        // TODO: Navigate to notification settings
        Toast.makeText(getContext(), "Notification Settings", Toast.LENGTH_SHORT).show();
    }

    /**
     * Open tweet detail screen
     */
    private void openTweetDetail(String tweetId) {
        // TODO: Navigate to tweet detail
        Toast.makeText(getContext(), "Opening tweet: " + tweetId, Toast.LENGTH_SHORT).show();

        /* Example navigation:
        Intent intent = new Intent(getActivity(), TweetDetailActivity.class);
        intent.putExtra("tweet_id", tweetId);
        startActivity(intent);
        */
    }

    /**
     * Open user profile screen
     */
    private void openUserProfile(String userId) {
        // TODO: Navigate to user profile
        Toast.makeText(getContext(), "Opening profile: " + userId, Toast.LENGTH_SHORT).show();

        /* Example navigation:
        Intent intent = new Intent(getActivity(), ProfileActivity.class);
        intent.putExtra("user_id", userId);
        startActivity(intent);
        */
    }

    /**
     * Update empty state visibility
     */
    private void updateEmptyState() {
        if (notifications.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            rvNotifications.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            rvNotifications.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Show error message
     */
    private void showError(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Called when fragment is visible to user
     */
    @Override
    public void onResume() {
        super.onResume();
        // Refresh notifications when returning to fragment
        // refreshNotifications();
    }
}