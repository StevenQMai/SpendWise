package com.example.sprintproject.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.sprintproject.R;
import com.example.sprintproject.model.CircleInvitation;
import com.example.sprintproject.model.SavingsCircle;
import com.example.sprintproject.util.InputValidator;
import com.example.sprintproject.util.IncomingInvitationAdapter;
import com.example.sprintproject.util.ThemeManager;
import com.example.sprintproject.viewmodel.SavingsCircleViewModel;

import java.util.ArrayList;
import java.util.List;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SavingsCircleActivity extends AppCompatActivity {

    private static final String BUTTON_TEXT_CANCEL = "Cancel";

    @SuppressWarnings("squid:S1450") // Required for Activity lifecycle management
    private BottomNavigationView bottomNavigation;
    
    @SuppressWarnings("squid:S1450") // Required for RecyclerView updates
    private RecyclerView circlesRecyclerView;
    
    @SuppressWarnings("squid:S1450") // Required for UI updates
    private TextView emptyStateTextView;
    
    @SuppressWarnings("squid:S1450") // Required for loading state
    private ProgressBar loadingProgressBar;
    
    @SuppressWarnings("squid:S1450") // Required for refresh functionality
    private SwipeRefreshLayout swipeRefreshLayout;
    
    @SuppressWarnings("squid:S1450") // Required for Activity lifecycle management
    private ImageButton btnRefreshCircles;
    
    @SuppressWarnings("squid:S1450") // Required for RecyclerView adapter
    private SavingsCircleAdapter adapter;
    
    @SuppressWarnings("squid:S1450") // Required for RecyclerView adapter
    private IncomingInvitationAdapter invitationAdapter;
    
    @SuppressWarnings("squid:S1450") // Required for UI updates
    private RecyclerView incomingInvitesRecyclerView;
    
    @SuppressWarnings("squid:S1450") // Required for UI updates
    private TextView emptyInvitesText;
    
    @SuppressWarnings("squid:S1450") // Required for UI updates
    private RecyclerView invitationsRecyclerView;
    
    @SuppressWarnings("squid:S1450") // Required for UI updates
    private View invitationsSection;
    
    private SavingsCircleViewModel viewModel;
    
    //Oncreate for savings circle
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Apply theme before setting content view
        ThemeManager themeManager = ThemeManager.getInstance(this);
        themeManager.applyTheme(this);
        
        setContentView(R.layout.activity_savings_circle);

        initializeViews();
        setupViewModel();
        setupRecyclerView();
        setupIncomingInvitesRecyclerView();
        setupFab();
        setupRefreshButtonClickListener();
        setupBottomNavigation();
        
        // Defer loading circles to avoid blocking UI
        // Will load in onResume() instead
    }
    
    private void initializeViews() {
        bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_profile);
        
        circlesRecyclerView = findViewById(R.id.circlesRecyclerView);
        invitationsRecyclerView = findViewById(R.id.invitationsRecyclerView);
        invitationsSection = findViewById(R.id.invitationsSection);
        emptyStateTextView = findViewById(R.id.emptyStateText);
        loadingProgressBar = findViewById(R.id.loadingProgressBar);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        
        incomingInvitesRecyclerView = findViewById(R.id.incomingInvitesRecyclerView);
        emptyInvitesText = findViewById(R.id.emptyInvitesText);
        btnRefreshCircles = findViewById(R.id.btnRefreshCircles);
        
        // Setup swipe to refresh
        swipeRefreshLayout.setOnRefreshListener(() -> {
            Toast.makeText(this, "Refreshing savings circles...", Toast.LENGTH_SHORT).show();
            viewModel.loadUserCircles();
            viewModel.loadPendingInvitations();
        });
    }
    
    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(SavingsCircleViewModel.class);
        setupCirclesObserver();
        setupLoadingObserver();
        setupOperationResultObserver();
        setupInvitationsObserver();
    }
    
    private void setupCirclesObserver() {
        viewModel.getUserCircles().observe(this, circles -> {
            if (circles != null) {
                adapter.updateCircles(circles);
                updateEmptyState(circles.isEmpty());
            }
        });
    }
    
    private void setupLoadingObserver() {
        viewModel.getIsLoading().observe(this, isLoading -> {
            if (isLoading != null) {
                loadingProgressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
                swipeRefreshLayout.setRefreshing(false);
            }
        });
    }
    
    private void setupOperationResultObserver() {
        viewModel.getOperationResult().observe(this, result -> {
            if (result != null) {
                showOperationResult(result);
            }
        });
    }
    
    private void showOperationResult(String result) {
        int duration = result.startsWith("Error:") ? Toast.LENGTH_LONG : Toast.LENGTH_SHORT;
        Toast.makeText(this, result, duration).show();
    }
    
    private void setupInvitationsObserver() {
        viewModel.getPendingInvitations().observe(this, invitations -> {
            if (invitations != null) {
                updateInvitationsUI(invitations);
            }
        });
    }
    
    private void updateInvitationsUI(List<CircleInvitation> invitations) {
        invitationAdapter.setInvitations(invitations);
        boolean isEmpty = invitations.isEmpty();
        emptyInvitesText.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        incomingInvitesRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }
    
    private void setupRecyclerView() {
        adapter = new SavingsCircleAdapter(new ArrayList<>(),
            this::onCircleClicked);
        circlesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        circlesRecyclerView.setAdapter(adapter);
    }
    
    private void setupIncomingInvitesRecyclerView() {
        invitationAdapter = new IncomingInvitationAdapter(
            this::handleAcceptInvitation,
            this::handleDeclineInvitation
        );
        incomingInvitesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        incomingInvitesRecyclerView.setAdapter(invitationAdapter);
    }
    
    private void handleAcceptInvitation(String invitationId, String circleId) {
        new AlertDialog.Builder(this)
            .setTitle("Accept Invitation")
            .setMessage("Are you sure you want to join this savings circle?")
            .setPositiveButton("Accept", (dialog, which) -> {
                viewModel.acceptInvitation(circleId, invitationId);
                Toast.makeText(this, "Joining circle...", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(BUTTON_TEXT_CANCEL, null)
            .show();
    }
    
    private void handleDeclineInvitation(String invitationId, String circleId) {
        new AlertDialog.Builder(this)
            .setTitle("Decline Invitation")
            .setMessage("Are you sure you want to decline this invitation?")
            .setPositiveButton("Decline", (dialog, which) -> {
                viewModel.declineInvitation(circleId, invitationId);
                Toast.makeText(this, "Invitation declined", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(BUTTON_TEXT_CANCEL, null)
            .show();
    }
    
    private void setupFab() {
        FloatingActionButton fab = findViewById(R.id.fabCreateCircle);
        fab.setOnClickListener(v -> showCreateCircleDialog());
    }
    
    private void setupRefreshButtonClickListener() {
        if (btnRefreshCircles != null) {
            btnRefreshCircles.setOnClickListener(v -> {
                Toast.makeText(this, "Refreshing savings circles...", Toast.LENGTH_SHORT).show();
                viewModel.loadUserCircles();
                viewModel.loadPendingInvitations();
            });
        }
    }
    
    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            emptyStateTextView.setVisibility(View.VISIBLE);
            circlesRecyclerView.setVisibility(View.GONE);
        } else {
            emptyStateTextView.setVisibility(View.GONE);
            circlesRecyclerView.setVisibility(View.VISIBLE);
        }
    }
    
    private void onCircleClicked(SavingsCircle circle) {
        // Navigate to circle details
        Intent intent = new Intent(this, SavingsCircleDetailsActivity.class);
        intent.putExtra(SavingsCircleDetailsActivity.EXTRA_CIRCLE_ID, circle.getCircleId());
        startActivity(intent);
    }
    
    private void showCreateCircleDialog() {
        View dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_create_circle, null);
        
        TextInputEditText groupNameInput = dialogView.findViewById(R.id.groupNameInput);
        TextInputEditText challengeTitleInput = dialogView.findViewById(R.id.challengeTitleInput);
        TextInputEditText goalAmountInput = dialogView.findViewById(R.id.goalAmountInput);
        Spinner frequencySpinner = dialogView.findViewById(R.id.frequencySpinner);
        TextInputEditText notesInput = dialogView.findViewById(R.id.notesInput);
        
        // Setup frequency spinner
        ArrayAdapter<String> frequencyAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item,
            new String[]{SavingsCircle.FREQUENCY_WEEKLY, SavingsCircle.FREQUENCY_MONTHLY});
        frequencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        frequencySpinner.setAdapter(frequencyAdapter);
        
        new AlertDialog.Builder(this)
            .setTitle("Create Savings Circle")
            .setView(dialogView)
            .setPositiveButton("Create", (dialog, which) -> {
                String groupName = groupNameInput.getText() != null 
                    ? groupNameInput.getText().toString().trim() : "";
                String challengeTitle = challengeTitleInput.getText() != null 
                    ? challengeTitleInput.getText().toString().trim() : "";
                String goalAmountStr = goalAmountInput.getText() != null 
                    ? goalAmountInput.getText().toString().trim() : "";
                String frequency = frequencySpinner.getSelectedItem().toString();
                String notes = notesInput.getText() != null 
                    ? notesInput.getText().toString().trim() : "";
                
                // Validate inputs
                String validationError = InputValidator.validateCircleCreation(
                    groupName, challengeTitle, goalAmountStr, frequency, notes);
                
                if (validationError != null) {
                    Toast.makeText(this, validationError, Toast.LENGTH_LONG).show();
                    return;
                }
                
                double goalAmount = Double.parseDouble(goalAmountStr);
                
                // Get current user email
                FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                if (currentUser == null || currentUser.getEmail() == null) {
                    Toast.makeText(this, "Error: User not authenticated", 
                                  Toast.LENGTH_LONG).show();
                    return;
                }
                
                // Create the circle
                viewModel.createCircle(groupName, currentUser.getEmail(), 
                                      challengeTitle, goalAmount, 
                                      frequency, notes.isEmpty() ? null : notes);
                
                Toast.makeText(this, "Creating circle...", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(BUTTON_TEXT_CANCEL, null)
            .show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        
        // Set this activity as current for showing savings circle warnings
        com.example.sprintproject.service.SavingsCircleWarningService.getInstance()
            .setCurrentActivity(this);
        
        // Refresh circles and invitations when returning to this activity
        viewModel.loadUserCircles();
        viewModel.loadPendingInvitations();
        
        // Check all circles for warnings on refresh
        com.example.sprintproject.service.SavingsCircleWarningService.getInstance()
            .checkAllCircles();
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        // Clear activity reference when paused
        com.example.sprintproject.service.SavingsCircleWarningService.getInstance()
            .clearCurrentActivity();
    }

    //bottom navigation for savings circle
    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(SavingsCircleActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_budget) {
                startActivity(new Intent(SavingsCircleActivity.this, BudgetActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_log) {
                startActivity(new Intent(SavingsCircleActivity.this, ExpenseLogActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_chat) {
                startActivity(new Intent(SavingsCircleActivity.this, ChatbotActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                // Already on this screen
                return true;
            }
            return false;
        });
    }
}
