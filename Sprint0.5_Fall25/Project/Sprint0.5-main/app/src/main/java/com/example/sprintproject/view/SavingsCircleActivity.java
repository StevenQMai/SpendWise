package com.example.sprintproject.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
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
import com.example.sprintproject.viewmodel.SavingsCircleViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;

public class SavingsCircleActivity extends AppCompatActivity {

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
    
    @SuppressWarnings("squid:S1450") // Required for RecyclerView adapter
    private SavingsCircleAdapter adapter;
    
    @SuppressWarnings("squid:S1450") // Required for RecyclerView adapter
    private InvitationAdapter invitationAdapter;
    
    @SuppressWarnings("squid:S1450") // Required for UI updates
    private RecyclerView invitationsRecyclerView;
    
    @SuppressWarnings("squid:S1450") // Required for UI updates
    private View invitationsSection;
    
    @SuppressWarnings("squid:S1450") // Required for incoming invites RecyclerView
    private RecyclerView incomingInvitesRecyclerView;
    
    @SuppressWarnings("squid:S1450") // Required for empty state display
    private TextView emptyInvitesText;
    
    @SuppressWarnings("squid:S1450") // Required for incoming invites adapter
    private IncomingInvitationAdapter incomingInvitationAdapter;
    
    private SavingsCircleViewModel viewModel;
    
    //Oncreate for savings circle
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_savings_circle);

        initializeViews();
        setupViewModel();
        setupRecyclerView();
        setupIncomingInvitesRecyclerView();
        setupFab();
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
        
        // Setup swipe to refresh
        swipeRefreshLayout.setOnRefreshListener(() -> {
            viewModel.loadUserCircles();
            viewModel.loadPendingInvitations();
        });
    }
    
    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(SavingsCircleViewModel.class);
        
        // Observe user circles
        viewModel.getUserCircles().observe(this, circles -> {
            if (circles != null) {
                adapter.updateCircles(circles);
                updateEmptyState(circles.isEmpty());
            }
        });
        
        // Observe loading state
        viewModel.getIsLoading().observe(this, isLoading -> {
            if (isLoading != null) {
                loadingProgressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
                swipeRefreshLayout.setRefreshing(false);
            }
        });
        
        // Observe operation results
        viewModel.getOperationResult().observe(this, result -> {
            if (result != null) {
                if (result.startsWith("Error:")) {
                    Toast.makeText(this, result, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, result, Toast.LENGTH_SHORT).show();
                }
            }
        });
        
        // Observe pending invitations
        viewModel.getPendingInvitations().observe(this, invitations -> {
            if (invitations != null) {
                invitationAdapter.updateInvitations(invitations);
                updateInvitationsVisibility(!invitations.isEmpty());
            }
        });
        
        // Observe pending invitations for incoming invites RecyclerView
        viewModel.getPendingInvitations().observe(this, invitations -> {
            if (invitations != null) {
                incomingInvitationAdapter.setInvitations(invitations);
                if (invitations.isEmpty()) {
                    emptyInvitesText.setVisibility(View.VISIBLE);
                    incomingInvitesRecyclerView.setVisibility(View.GONE);
                } else {
                    emptyInvitesText.setVisibility(View.GONE);
                    incomingInvitesRecyclerView.setVisibility(View.VISIBLE);
                }
            }
        });
    }
    
    private void setupRecyclerView() {
        adapter = new SavingsCircleAdapter(new ArrayList<>(), 
            this::onCircleClicked);
        circlesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        circlesRecyclerView.setAdapter(adapter);
        
        // Setup invitations RecyclerView
        invitationAdapter = new InvitationAdapter(new ArrayList<>(), 
            new InvitationAdapter.OnInvitationActionListener() {
                @Override
                public void onAccept(CircleInvitation invitation) {
                    viewModel.acceptInvitation(invitation.getCircleId(), 
                                             invitation.getInvitationId());
                }
                
                @Override
                public void onDecline(CircleInvitation invitation) {
                    viewModel.declineInvitation(invitation.getCircleId(), 
                                              invitation.getInvitationId());
                }
            });
        invitationsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        invitationsRecyclerView.setAdapter(invitationAdapter);
    }
    
    private void setupIncomingInvitesRecyclerView() {
        incomingInvitationAdapter = new IncomingInvitationAdapter(
            this::handleAcceptInvitation,
            this::handleDeclineInvitation
        );
        incomingInvitesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        incomingInvitesRecyclerView.setAdapter(incomingInvitationAdapter);
    }
    
    private void handleAcceptInvitation(String invitationId, String circleId) {
        new AlertDialog.Builder(this)
            .setTitle("Accept Invitation")
            .setMessage("Are you sure you want to join this savings circle?")
            .setPositiveButton("Accept", (dialog, which) -> {
                viewModel.acceptInvitation(circleId, invitationId);
                Toast.makeText(this, "Joining circle...", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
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
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void setupFab() {
        FloatingActionButton fab = findViewById(R.id.fabCreateCircle);
        fab.setOnClickListener(v -> showCreateCircleDialog());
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
    
    private void onInviteClicked(SavingsCircle circle) {
        showSendInvitationDialog(circle);
    }
    
    private void updateInvitationsVisibility(boolean hasInvitations) {
        if (hasInvitations) {
            invitationsSection.setVisibility(View.VISIBLE);
        } else {
            invitationsSection.setVisibility(View.GONE);
        }
    }
    
    private void showSendInvitationDialog(SavingsCircle circle) {
        View dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_send_invitation, null);
        
        TextInputEditText emailInput = dialogView.findViewById(R.id.inviteeEmailInput);
        
        new AlertDialog.Builder(this)
            .setTitle("Invite to " + circle.getGroupName())
            .setView(dialogView)
            .setPositiveButton("Send", (dialog, which) -> {
                String email = emailInput.getText() != null 
                    ? emailInput.getText().toString().trim() : "";
                
                // Validate email
                String validationError = InputValidator.validateEmailWithMessage(email);
                if (validationError != null) {
                    Toast.makeText(this, validationError, Toast.LENGTH_LONG).show();
                    return;
                }
                
                // Send invitation
                viewModel.sendInvitation(circle.getCircleId(), email);
                Toast.makeText(this, "Sending invitation...", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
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
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh circles and invitations when returning to this activity
        viewModel.loadUserCircles();
        viewModel.loadPendingInvitations();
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
