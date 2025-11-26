package com.example.sprintproject.view;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Handler;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.example.sprintproject.R;
import com.example.sprintproject.model.Friend;
import com.example.sprintproject.model.User;
import com.example.sprintproject.repository.UserRepository;
import com.example.sprintproject.util.AppUtils;
import com.example.sprintproject.util.FriendRequestAdapter;
import com.example.sprintproject.util.FriendSearchAdapter;
import com.example.sprintproject.util.FriendsAdapter;
import com.example.sprintproject.util.ThemeManager;
import com.example.sprintproject.viewmodel.ProfileViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileActivity extends AppCompatActivity {

    private static final int REQUEST_PICK_IMAGE = 100;
    private static final int REQUEST_PERMISSION = 101;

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
                    .setMessage("Are you sure you want to remove " + friend.getUsername() + " from your friends?")
                    .setPositiveButton("Remove", (dialog, which) -> {
                        viewModel.removeFriend(friend.getUid());
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        recyclerViewFriends.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewFriends.setAdapter(friendsAdapter);
    }

    /**
     * Setup settings section (dark mode toggle and logout button)
     */
    private void setupSettings() {
        // Dark mode toggle
        ThemeManager themeManager = ThemeManager.getInstance(this);
        SwitchMaterial darkModeSwitch = findViewById(R.id.darkModeSwitch);
        
        // Set initial state based on current theme
        boolean isDarkMode = themeManager.getCurrentTheme() == ThemeManager.MODE_DARK;
        darkModeSwitch.setChecked(isDarkMode);
        
        // Handle toggle
        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int newMode = isChecked ? ThemeManager.MODE_DARK : ThemeManager.MODE_LIGHT;
            themeManager.setTheme(newMode);
            
            // Restart activity to apply theme
            recreate();
        });

        // Logout button
        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> AppUtils.logoutAndRestart(this));
    }

    /**
     * Setup observers for LiveData
     */
    private void setupObservers() {
        // Observe current user
        viewModel.getCurrentUser().observe(this, user -> {
            if (user != null) {
                tvUsername.setText(user.getUsername() != null ? user.getUsername() 
                    : user.getEmail().split("@")[0]);
                tvEmail.setText(user.getEmail());
            }
        });

        // Observe profile picture
        viewModel.getProfilePictureUrl().observe(this, url -> {
            if (url != null && !url.isEmpty()) {
                Glide.with(this)
                        .load(url)
                        .placeholder(R.drawable.ic_avatar_placeholder)
                        .error(R.drawable.ic_avatar_placeholder)
                        .into(profilePicture);
            } else {
                profilePicture.setImageResource(R.drawable.ic_avatar_placeholder);
            }
        });

        // Observe statistics
        viewModel.getTotalExpenses().observe(this, count -> {
            tvExpensesCount.setText(String.valueOf(count != null ? count : 0));
        });

        viewModel.getTotalBudgets().observe(this, count -> {
            tvBudgetsCount.setText(String.valueOf(count != null ? count : 0));
        });

        // Observe friends list
        viewModel.getFriendsList().observe(this, friends -> {
            if (friends != null) {
                tvFriendsCount.setText(String.valueOf(friends.size()));
                friendsAdapter.setFriends(friends);
                
                if (friends.isEmpty()) {
                    tvEmptyFriends.setVisibility(View.VISIBLE);
                    recyclerViewFriends.setVisibility(View.GONE);
                } else {
                    tvEmptyFriends.setVisibility(View.GONE);
                    recyclerViewFriends.setVisibility(View.VISIBLE);
                }
            }
        });

        // Observe friend requests
        viewModel.getFriendRequests().observe(this, requests -> {
            if (requests != null && !requests.isEmpty()) {
                tvPendingRequests.setVisibility(View.VISIBLE);
                tvPendingRequests.setText("You have " + requests.size() + " pending friend request(s)");
                tvPendingRequests.setOnClickListener(v -> showFriendRequestsDialog(requests));
            } else {
                tvPendingRequests.setVisibility(View.GONE);
            }
        });

        // Observe loading state
        viewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading != null && isLoading ? View.VISIBLE : View.GONE);
            if (swipeRefreshLayout.isRefreshing() && (isLoading == null || !isLoading)) {
                swipeRefreshLayout.setRefreshing(false);
            }
        });

        // Observe error messages
        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
                viewModel.clearError();
            }
        });

        // Observe success messages
        viewModel.getSuccessMessage().observe(this, message -> {
            if (message != null && !message.isEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                viewModel.clearSuccess();
            }
        });
    }

    private void setupClickListeners() {
        FloatingActionButton btnEditProfilePicture = findViewById(R.id.btnEditProfilePicture);
        btnEditProfilePicture.setOnClickListener(v -> showImagePickerDialog());

        FloatingActionButton btnAddFriend = findViewById(R.id.btnAddFriend);
        btnAddFriend.setOnClickListener(v -> showAddFriendDialog());
    }

    private void showImagePickerDialog() {
        String[] options = {"Choose from Gallery", "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Update Profile Picture");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                // Check permission
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(this, 
                            Manifest.permission.READ_MEDIA_IMAGES) 
                            != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(this, 
                            new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 
                            REQUEST_PERMISSION);
                    } else {
                        pickImageFromGallery();
                    }
                } else {
                    if (ContextCompat.checkSelfPermission(this, 
                            Manifest.permission.READ_EXTERNAL_STORAGE) 
                            != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(this, 
                            new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 
                            REQUEST_PERMISSION);
                    } else {
                        pickImageFromGallery();
                    }
                }
            }
        });
        builder.show();
    }

    private void pickImageFromGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, 
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_PICK_IMAGE);
    }

    private void showAddFriendDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_friend, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        EditText etSearchFriend = dialogView.findViewById(R.id.etSearchFriend);
        ProgressBar searchProgressBar = dialogView.findViewById(R.id.searchProgressBar);
        TextView tvSearchEmpty = dialogView.findViewById(R.id.tvSearchEmpty);
        RecyclerView recyclerViewSearchResults = dialogView.findViewById(R.id.recyclerViewSearchResults);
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
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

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
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                try {
                    // Compress and upload the image
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(
                        getContentResolver(), imageUri);
                    Uri compressedUri = compressImage(bitmap);
                    viewModel.uploadProfilePicture(compressedUri);
                } catch (IOException e) {
                    Toast.makeText(this, "Error loading image: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private Uri compressImage(Bitmap bitmap) throws IOException {
        // Resize if too large
        int maxSize = 800;
        if (bitmap.getWidth() > maxSize || bitmap.getHeight() > maxSize) {
            float scale = Math.min(
                (float) maxSize / bitmap.getWidth(),
                (float) maxSize / bitmap.getHeight()
            );
            int newWidth = Math.round(bitmap.getWidth() * scale);
            int newHeight = Math.round(bitmap.getHeight() * scale);
            bitmap = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
        }

        // Compress to JPEG
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        
        // Save to cache and return URI
        String fileName = "profile_" + System.currentTimeMillis() + ".jpg";
        Uri uri = Uri.fromFile(new java.io.File(getCacheDir(), fileName));
        
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(
                new java.io.File(getCacheDir(), fileName))) {
            fos.write(baos.toByteArray());
        }
        
        return uri;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == REQUEST_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                pickImageFromGallery();
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadUserProfile();
    }
}
