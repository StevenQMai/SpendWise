package com.example.sprintproject.view;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.example.sprintproject.R;
import com.example.sprintproject.model.Friend;
import com.example.sprintproject.util.AppUtils;
import com.example.sprintproject.util.AvatarAdapter;
import com.example.sprintproject.util.AvatarHelper;
import com.example.sprintproject.util.FriendRequestAdapter;
import com.example.sprintproject.util.FriendSearchAdapter;
import com.example.sprintproject.util.FriendsAdapter;
import com.example.sprintproject.util.ThemeManager;
import com.example.sprintproject.viewmodel.ProfileViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileActivity extends AppCompatActivity {

    private ProfileViewModel viewModel;
    private CircleImageView profilePicture;
    private TextView tvUsername;
    private TextView tvEmail;
    private TextView tvExpensesCount;
    private TextView tvBudgetsCount;
    private TextView tvFriendsCount;
    private TextView tvPendingRequests;
    private TextView tvEmptyFriends;
    private RecyclerView recyclerViewFriends;
    private FriendsAdapter friendsAdapter;
    private ProgressBar progressBar;
    private BottomNavigationView bottomNavigation;
    private SwipeRefreshLayout swipeRefreshLayout;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Apply theme before setting content view
        ThemeManager themeManager = ThemeManager.getInstance(this);
        themeManager.applyTheme(this);
        
        setContentView(R.layout.activity_profile);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        initializeViews();
        setupToolbar();
        setupSwipeRefresh();
        setupBottomNavigation();
        setupFriendsRecyclerView();
        setupObservers();
        setupClickListeners();
        setupSettings();

        // Load profile data
        viewModel.loadUserProfile();
    }

    private void initializeViews() {
        profilePicture = findViewById(R.id.profilePicture);
        tvUsername = findViewById(R.id.tvUsername);
        tvEmail = findViewById(R.id.tvEmail);
        tvExpensesCount = findViewById(R.id.tvExpensesCount);
        tvBudgetsCount = findViewById(R.id.tvBudgetsCount);
        tvFriendsCount = findViewById(R.id.tvFriendsCount);
        tvPendingRequests = findViewById(R.id.tvPendingRequests);
        tvEmptyFriends = findViewById(R.id.tvEmptyFriends);
        recyclerViewFriends = findViewById(R.id.recyclerViewFriends);
        progressBar = findViewById(R.id.progressBar);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_home);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        toolbar = findViewById(R.id.toolbar);
    }

    private void setupToolbar() {
        toolbar.setNavigationOnClickListener(v -> {
            // Go back to MainActivity (dashboard)
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(() -> {
            // Reload all profile data
            viewModel.loadUserProfile();
            viewModel.loadFriendsList();
            viewModel.loadFriendRequests();
        });
    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(ProfileActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_budget) {
                startActivity(new Intent(ProfileActivity.this, BudgetActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_log) {
                startActivity(new Intent(ProfileActivity.this, ExpenseLogActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_chat) {
                startActivity(new Intent(ProfileActivity.this, ChatbotActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(ProfileActivity.this, SavingsCircleActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }

    private void setupFriendsRecyclerView() {
        friendsAdapter = new FriendsAdapter(friend -> {
            // Show confirmation dialog
            new AlertDialog.Builder(this)
                    .setTitle("Remove Friend")
                    .setMessage("Are you sure you want to remove " + friend.getUsername()
                            + " from your friends?")
                    .setPositiveButton("Remove", (dialog, which) ->
                        viewModel.removeFriend(friend.getUid()))
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        recyclerViewFriends.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewFriends.setAdapter(friendsAdapter);
    }

    /**
     * Setup settings section (logout button)
     */
    private void setupSettings() {
        // Logout button
        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> AppUtils.logoutAndRestart(this));
    }

    /**
     * Setup observers for LiveData
     */
    private void setupObservers() {
        setupUserObserver();
        setupProfilePictureObserver();
        setupStatisticsObservers();
        setupFriendsListObserver();
        setupFriendRequestsObserver();
        setupLoadingStateObserver();
        setupErrorObserver();
        setupSuccessObserver();
    }

    /**
     * Setup observer for current user
     */
    private void setupUserObserver() {
        viewModel.getCurrentUser().observe(this, user -> {
            if (user != null) {
                tvUsername.setText(user.getUsername() != null ? user.getUsername() 
                    : user.getEmail().split("@")[0]);
                tvEmail.setText(user.getEmail());
            }
        });
    }

    /**
     * Setup observer for profile picture
     */
    private void setupProfilePictureObserver() {
        viewModel.getProfilePictureUrl().observe(this, avatarIdOrUrl -> {
            if (avatarIdOrUrl != null && !avatarIdOrUrl.isEmpty()) {
                loadProfilePicture(avatarIdOrUrl);
            } else {
                profilePicture.setImageResource(R.drawable.ic_avatar_placeholder);
            }
        });
    }

    /**
     * Load profile picture from avatar ID or URL
     * @param avatarIdOrUrl the avatar identifier or URL
     */
    private void loadProfilePicture(String avatarIdOrUrl) {
        if (AvatarHelper.isAvatarIdentifier(avatarIdOrUrl)) {
            loadAvatarById(avatarIdOrUrl);
        } else {
            loadImageFromUrl(avatarIdOrUrl);
        }
    }

    /**
     * Load avatar from drawable resources
     * @param avatarId the avatar identifier
     */
    private void loadAvatarById(String avatarId) {
        int drawableId = AvatarHelper.getAvatarDrawableId(this, avatarId);
        profilePicture.setImageResource(drawableId != 0 
                ? drawableId 
                : AvatarHelper.getPlaceholderDrawableId());
    }

    /**
     * Load image from URL using Glide
     * @param url the image URL
     */
    private void loadImageFromUrl(String url) {
        Glide.with(this)
                .load(url)
                .placeholder(R.drawable.ic_avatar_placeholder)
                .error(R.drawable.ic_avatar_placeholder)
                .into(profilePicture);
    }

    /**
     * Setup observers for statistics
     */
    private void setupStatisticsObservers() {
        viewModel.getTotalExpenses().observe(this, count ->
            tvExpensesCount.setText(String.valueOf(count != null ? count : 0)));

        viewModel.getTotalBudgets().observe(this, count ->
            tvBudgetsCount.setText(String.valueOf(count != null ? count : 0)));
    }

    /**
     * Setup observer for friends list
     */
    private void setupFriendsListObserver() {
        viewModel.getFriendsList().observe(this, friends -> {
            if (friends != null) {
                updateFriendsDisplay(friends);
            }
        });
    }

    /**
     * Update friends display based on list
     * @param friends list of friends
     */
    private void updateFriendsDisplay(List<?> friends) {
        tvFriendsCount.setText(String.valueOf(friends.size()));
        friendsAdapter.setFriends((List) friends);
        
        if (friends.isEmpty()) {
            tvEmptyFriends.setVisibility(View.VISIBLE);
            recyclerViewFriends.setVisibility(View.GONE);
        } else {
            tvEmptyFriends.setVisibility(View.GONE);
            recyclerViewFriends.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Setup observer for friend requests
     */
    private void setupFriendRequestsObserver() {
        viewModel.getFriendRequests().observe(this, requests -> {
            if (requests != null && !requests.isEmpty()) {
                showPendingRequestsIndicator(requests);
            } else {
                tvPendingRequests.setVisibility(View.GONE);
            }
        });
    }

    /**
     * Show indicator for pending friend requests
     * @param requests list of pending requests
     */
    private void showPendingRequestsIndicator(List<?> requests) {
        tvPendingRequests.setVisibility(View.VISIBLE);
        tvPendingRequests.setText("You have " + requests.size()
                + " pending friend request(s)");
        tvPendingRequests.setOnClickListener(v -> showFriendRequestsDialog((List) requests));
    }

    /**
     * Setup observer for loading state
     */
    private void setupLoadingStateObserver() {
        viewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(
                    isLoading != null && isLoading ? View.VISIBLE : View.GONE);
            if (swipeRefreshLayout.isRefreshing() && (isLoading == null || !isLoading)) {
                swipeRefreshLayout.setRefreshing(false);
            }
        });
    }

    /**
     * Setup observer for error messages
     */
    private void setupErrorObserver() {
        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
                viewModel.clearError();
            }
        });
    }

    /**
     * Setup observer for success messages
     */
    private void setupSuccessObserver() {
        viewModel.getSuccessMessage().observe(this, message -> {
            if (message != null && !message.isEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                viewModel.clearSuccess();
            }
        });
    }

    private void setupClickListeners() {
        FloatingActionButton btnEditProfilePicture = findViewById(R.id.btnEditProfilePicture);
        btnEditProfilePicture.setOnClickListener(v -> showAvatarSelectionDialog());

        FloatingActionButton btnAddFriend = findViewById(R.id.btnAddFriend);
        btnAddFriend.setOnClickListener(v -> showAddFriendDialog());
    }

    private void showAvatarSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_avatar_selection, null);
        builder.setView(dialogView);
        builder.setTitle("Select Avatar");
        
        AlertDialog dialog = builder.create();
        
        RecyclerView avatarGrid = dialogView.findViewById(R.id.avatarGrid);
        Button btnCancel = dialogView.findViewById(R.id.btnCancelAvatar);
        
        // Get list of available avatars
        List<String> avatarIds = AvatarHelper.getAvailableAvatars();
        
        // Setup RecyclerView with grid layout (3 columns)
        GridLayoutManager layoutManager = new GridLayoutManager(this, 3);
        avatarGrid.setLayoutManager(layoutManager);
        
        // Create and set adapter
        AvatarAdapter adapter = new AvatarAdapter(avatarIds, avatarId -> {
            viewModel.selectAvatar(avatarId);
            dialog.dismiss();
        });
        avatarGrid.setAdapter(adapter);
        
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        
        dialog.show();
    }

    private void showAddFriendDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_friend, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        EditText etSearchFriend = dialogView.findViewById(R.id.etSearchFriend);
        TextView tvSearchEmpty = dialogView.findViewById(R.id.tvSearchEmpty);
        RecyclerView recyclerViewSearchResults =
                dialogView.findViewById(R.id.recyclerViewSearchResults);
        Button btnCancelSearch = dialogView.findViewById(R.id.btnCancelSearch);

        // Setup search adapter
        FriendSearchAdapter searchAdapter = new FriendSearchAdapter(user -> {
            viewModel.sendFriendRequest(user.getUid());
            dialog.dismiss();
        });

        recyclerViewSearchResults.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewSearchResults.setAdapter(searchAdapter);

        // Observe search results
        viewModel.getSearchResults().observe(this, results -> {
            if (results != null) {
                searchAdapter.setSearchResults(results);
                
                if (results.isEmpty()) {
                    tvSearchEmpty.setVisibility(View.VISIBLE);
                    tvSearchEmpty.setText("No users found");
                    recyclerViewSearchResults.setVisibility(View.GONE);
                } else {
                    tvSearchEmpty.setVisibility(View.GONE);
                    recyclerViewSearchResults.setVisibility(View.VISIBLE);
                }
            }
        });

        // Update adapter with current friends and pending requests
        viewModel.getCurrentUser().observe(this, user -> {
            if (user != null) {
                searchAdapter.setFriendsList(user.getFriendsList());
                searchAdapter.setPendingRequests(user.getFriendRequestsSent());
            }
        });

        // Setup search with debounce
        etSearchFriend.addTextChangedListener(new TextWatcher() {
            private Runnable searchRunnable;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // No action needed before text changes
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) {
                    etSearchFriend.removeCallbacks(searchRunnable);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    viewModel.clearSearchResults();
                    tvSearchEmpty.setVisibility(View.VISIBLE);
                    tvSearchEmpty.setText("Enter an email or username to search");
                    recyclerViewSearchResults.setVisibility(View.GONE);
                    return;
                }

                searchRunnable = () -> viewModel.searchUsers(query);
                etSearchFriend.postDelayed(searchRunnable, 300);
            }
        });

        btnCancelSearch.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showFriendRequestsDialog(List<Friend> requests) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Friend Requests");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_friend, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Hide search components
        dialogView.findViewById(R.id.etSearchFriend).setVisibility(View.GONE);
        TextView tvSearchEmpty = dialogView.findViewById(R.id.tvSearchEmpty);
        tvSearchEmpty.setVisibility(View.GONE);

        RecyclerView recyclerView = dialogView.findViewById(R.id.recyclerViewSearchResults);
        recyclerView.setVisibility(View.VISIBLE);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        FriendRequestAdapter requestAdapter = new FriendRequestAdapter(
            new FriendRequestAdapter.OnRequestActionListener() {
                @Override
                public void onAcceptRequest(Friend friend) {
                    viewModel.acceptFriendRequest(friend.getUid());
                    dialog.dismiss();
                }

                @Override
                public void onDeclineRequest(Friend friend) {
                    viewModel.declineFriendRequest(friend.getUid());
                    dialog.dismiss();
                }
            }
        );

        recyclerView.setAdapter(requestAdapter);
        requestAdapter.setRequests(requests);

        Button btnCancel = dialogView.findViewById(R.id.btnCancelSearch);
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }



    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadUserProfile();
    }
}
