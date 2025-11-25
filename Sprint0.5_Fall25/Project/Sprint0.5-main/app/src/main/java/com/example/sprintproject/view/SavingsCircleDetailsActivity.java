package com.example.sprintproject.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.CircleMember;
import com.example.sprintproject.model.Expense;
import com.example.sprintproject.model.SavingsCircle;
import com.example.sprintproject.repository.ExpenseRepository;
import com.example.sprintproject.repository.SavingsCircleRepository;
import com.example.sprintproject.util.CircleMemberAdapter;
import com.example.sprintproject.util.DateManager;
import com.example.sprintproject.util.InputValidator;
import com.example.sprintproject.util.LinkedExpenseAdapter;
import com.example.sprintproject.util.PendingInvitationAdapter;
import com.example.sprintproject.util.ThemeManager;
import com.example.sprintproject.viewmodel.SavingsCircleViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Activity to display detailed information about a savings circle.
 * Shows circle info, overall progress, and list of members with their individual progress.
 */
public class SavingsCircleDetailsActivity extends AppCompatActivity {
    
    private static final String TAG = "SavingsCircleDetails";
    private static final String BUTTON_TEXT_CANCEL = "Cancel";
    public static final String EXTRA_CIRCLE_ID = "circle_id";
    
    private TextView groupNameText;
    private TextView challengeTitleText;
    private TextView frequencyText;
    private ProgressBar overallProgressBar;
    private TextView contributedAmountText;
    private TextView goalAmountText;
    private TextView statusText;
    private TextView notesText;
    private TextView completionStatsLabel;
    private TextView completionStatsText;
    private TextView emptyMembersText;
    private RecyclerView membersRecyclerView;
    private RecyclerView pendingInvitationsRecyclerView;
    private RecyclerView linkedExpensesRecyclerView;
    private TextView emptyInvitationsText;
    private TextView emptyExpensesText;
    private Button btnInviteMember;
    private FloatingActionButton fabActions;
    
    private SavingsCircleViewModel viewModel;
    private SavingsCircleRepository repository;
    private CircleMemberAdapter memberAdapter;
    private PendingInvitationAdapter invitationAdapter;
    private LinkedExpenseAdapter expenseAdapter;
    private SavingsCircle currentCircle;
    private List<CircleMember> currentMembers;
    private String circleId;
    private boolean isCreator;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Apply theme before setting content view
        ThemeManager themeManager = ThemeManager.getInstance(this);
        themeManager.applyTheme(this);
        
        setContentView(R.layout.activity_savings_circle_details);
        
        // Get circle ID from intent
        circleId = getIntent().getStringExtra(EXTRA_CIRCLE_ID);
        if (circleId == null) {
            Toast.makeText(this, "Error: Circle not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        initializeViews();
        setupToolbar();
        setupViewModel();
        setupRecyclerView();
        setupClickListeners();
        
        // Load circle data
        loadCircleDetails();
    }
    
    private void initializeViews() {
        groupNameText = findViewById(R.id.groupNameText);
        challengeTitleText = findViewById(R.id.challengeTitleText);
        frequencyText = findViewById(R.id.frequencyText);
        overallProgressBar = findViewById(R.id.overallProgressBar);
        contributedAmountText = findViewById(R.id.contributedAmountText);
        goalAmountText = findViewById(R.id.goalAmountText);
        statusText = findViewById(R.id.statusText);
        notesText = findViewById(R.id.notesText);
        completionStatsLabel = findViewById(R.id.completionStatsLabel);
        completionStatsText = findViewById(R.id.completionStatsText);
        emptyMembersText = findViewById(R.id.emptyMembersText);
        membersRecyclerView = findViewById(R.id.membersRecyclerView);
        pendingInvitationsRecyclerView = findViewById(R.id.pendingInvitationsRecyclerView);
        linkedExpensesRecyclerView = findViewById(R.id.linkedExpensesRecyclerView);
        emptyInvitationsText = findViewById(R.id.emptyInvitationsText);
        emptyExpensesText = findViewById(R.id.emptyExpensesText);
        btnInviteMember = findViewById(R.id.btnInviteMember);
        fabActions = findViewById(R.id.fabActions);
        findViewById(R.id.loadingProgressBar);
        currentMembers = new ArrayList<>();
    }
    
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }
    
    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(SavingsCircleViewModel.class);
        repository = SavingsCircleRepository.getInstance();
        
        // Observe current circle
        viewModel.getCurrentCircle().observe(this, circle -> {
            if (circle != null) {
                currentCircle = circle;
                displayCircleInfo(circle);
                checkIfCreator(circle);
            }
        });
        
        // Observe loading state
        ProgressBar loadingProgressBar = findViewById(R.id.loadingProgressBar);
        viewModel.getIsLoading().observe(this, isLoading -> {
            if (isLoading != null) {
                loadingProgressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
        });
        
        // Observe operation results
        viewModel.getOperationResult().observe(this, result -> {
            if (result != null && !result.isEmpty()) {
                Toast.makeText(this, result, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void setupRecyclerView() {
        // Get current time from DateManager for period calculations
        long currentTime = DateManager.getInstance(this).getCurrentTimeMillis();
        
        // Setup members RecyclerView
        memberAdapter = new CircleMemberAdapter(this, 0); // Goal amount will be set later
        memberAdapter.updateCurrentTime(currentTime);
        membersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        membersRecyclerView.setAdapter(memberAdapter);
        
        // Setup pending invitations RecyclerView
        invitationAdapter = new PendingInvitationAdapter(this::handleCancelInvitation);
        pendingInvitationsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        pendingInvitationsRecyclerView.setAdapter(invitationAdapter);
        
        // Setup linked expenses RecyclerView
        expenseAdapter = new LinkedExpenseAdapter();
        linkedExpensesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        linkedExpensesRecyclerView.setAdapter(expenseAdapter);
    }
    
    private void setupClickListeners() {
        btnInviteMember.setOnClickListener(v -> {
            if (isCreator) {
                showInviteMemberDialog();
            } else {
                Toast.makeText(this, "Only the creator can send invitations", 
                             Toast.LENGTH_SHORT).show();
            }
        });
        
        fabActions.setOnClickListener(v -> {
            if (isCreator) {
                showCreatorActionsDialog();
            }
        });
    }
    
    /**
     * Load circle details and subscribe to real-time updates
     */
    private void loadCircleDetails() {
        // Subscribe to real-time updates
        viewModel.subscribeToCircleUpdates(circleId);
        
        // Load members
        loadMembers();
        
        // Load pending invitations (creator only)
        loadPendingInvitations();
        
        // Load linked expenses
        loadLinkedExpenses();
    }
    
    /**
     * Load circle members from repository
     */
    private void loadMembers() {
        viewModel.getCircleMembers(circleId, new SavingsCircleViewModel.MembersLoadCallback() {
            @Override
            public void onSuccess(List<CircleMember> members) {
                currentMembers = members;
                
                if (members.isEmpty()) {
                    emptyMembersText.setVisibility(View.VISIBLE);
                    membersRecyclerView.setVisibility(View.GONE);
                } else {
                    emptyMembersText.setVisibility(View.GONE);
                    membersRecyclerView.setVisibility(View.VISIBLE);
                    memberAdapter.updateMembers(members);
                }
                
                // Update completion statistics
                updateCompletionStats();
            }
            
            @Override
            public void onError(String error) {
                Toast.makeText(SavingsCircleDetailsActivity.this, 
                             "Error loading members: " + error, 
                             Toast.LENGTH_SHORT).show();
                emptyMembersText.setVisibility(View.VISIBLE);
                emptyMembersText.setText("Error loading members");
            }
        });
    }
    
    /**
     * Load pending invitations for this circle (creator only)
     */
    private void loadPendingInvitations() {
        if (!isCreator) {
            // Hide pending invitations section if not creator
            pendingInvitationsRecyclerView.setVisibility(View.GONE);
            emptyInvitationsText.setVisibility(View.GONE);
            return;
        }
        
        repository.getPendingInvitationsForCircle(circleId,
            new SavingsCircleRepository.PendingInvitationsCallback() {
                @Override
                public void onInvitationsLoaded(List<Map<String, Object>> invitations) {
                    if (invitations.isEmpty()) {
                        emptyInvitationsText.setVisibility(View.VISIBLE);
                        pendingInvitationsRecyclerView.setVisibility(View.GONE);
                    } else {
                        emptyInvitationsText.setVisibility(View.GONE);
                        pendingInvitationsRecyclerView.setVisibility(View.VISIBLE);
                        invitationAdapter.setInvitations(invitations);
                    }
                }
                
                @Override
                public void onError(String error) {
                    Toast.makeText(SavingsCircleDetailsActivity.this,
                                 "Error loading invitations: " + error,
                                 Toast.LENGTH_SHORT).show();
                }
            });
    }
    
    /**
     * Load linked expenses for this circle
     */
    private void loadLinkedExpenses() {
        com.example.sprintproject.repository.ExpenseRepository.getInstance()
            .getExpensesSorted(new com.example.sprintproject.repository
                    .ExpenseRepository.ExpenseCallback() {
                @Override
                public void onSuccess(List<com.example.sprintproject.model.Expense> expenses) {
                    // Filter expenses linked to this circle
                    List<com.example.sprintproject.model.Expense> linkedExpenses = 
                        new ArrayList<>();
                    
                    for (com.example.sprintproject.model.Expense expense : expenses) {
                        if (circleId.equals(expense.getCircleRef())) {
                            linkedExpenses.add(expense);
                        }
                    }
                    
                    expenseAdapter.setExpenses(linkedExpenses);
                    if (linkedExpenses.isEmpty()) {
                        emptyExpensesText.setVisibility(View.VISIBLE);
                        linkedExpensesRecyclerView.setVisibility(View.GONE);
                    } else {
                        emptyExpensesText.setVisibility(View.GONE);
                        linkedExpensesRecyclerView.setVisibility(View.VISIBLE);
                    }
                }
                
                @Override
                public void onError(String error) {
                    Toast.makeText(SavingsCircleDetailsActivity.this, 
                                 "Error loading expenses: " + error, 
                                 Toast.LENGTH_SHORT).show();
                }
            });
    }
    
    /**
     * Update completion statistics display
     */
    private void updateCompletionStats() {
        if (currentMembers == null || currentMembers.isEmpty()) {
            completionStatsLabel.setVisibility(View.GONE);
            completionStatsText.setVisibility(View.GONE);
            return;
        }
        
        int completedCount = 0;
        int totalMembers = currentMembers.size();
        
        for (CircleMember member : currentMembers) {
            if (member.isCompleted()) {
                completedCount++;
            }
        }
        
        if (completedCount > 0) {
            completionStatsLabel.setVisibility(View.VISIBLE);
            completionStatsText.setVisibility(View.VISIBLE);
            
            String statsMessage = completedCount + " of " + totalMembers + " members completed";
            if (completedCount == totalMembers) {
                statsMessage += " - All members achieved their goals!";
            }
            completionStatsText.setText(statsMessage);
        } else {
            completionStatsLabel.setVisibility(View.GONE);
            completionStatsText.setVisibility(View.GONE);
        }
    }
    
    /**
     * Handle canceling an invitation
     * @param invitationId Invitation ID to cancel
     * @param inviteeEmail Email of the invitee
     */
    private void handleCancelInvitation(String invitationId, String inviteeEmail) {
        new AlertDialog.Builder(this)
            .setTitle("Cancel Invitation")
            .setMessage("Are you sure you want to cancel the invitation to "
                    + inviteeEmail + "?")
            .setPositiveButton("Yes", (dialog, which) ->
                repository.cancelInvitation(circleId, invitationId,
                    new SavingsCircleRepository.OperationCallback() {
                        @Override
                        public void onSuccess(String message) {
                            Toast.makeText(SavingsCircleDetailsActivity.this,
                                         message, Toast.LENGTH_SHORT).show();
                            // Invitations will automatically refresh via listener
                        }
                        
                        @Override
                        public void onError(String error) {
                            Toast.makeText(SavingsCircleDetailsActivity.this,
                                         "Error: " + error, Toast.LENGTH_SHORT).show();
                        }
                    })
            )
            .setNegativeButton("No", null)
            .show();
    }    /**
     * Display circle information in UI
     * @param circle SavingsCircle to display
     */
    private void displayCircleInfo(SavingsCircle circle) {
        groupNameText.setText(circle.getGroupName());
        challengeTitleText.setText(circle.getChallengeTitle());
        
        // Format frequency
        String frequency = circle.getFrequency();
        String frequencyDisplay = "Frequency: "
            + (frequency != null
            ? frequency.substring(0, 1).toUpperCase() + frequency.substring(1)
            : "Unknown");
        frequencyText.setText(frequencyDisplay);
        
        // Update member adapter with goal amount
        memberAdapter.updateGoalAmount(circle.getGoalAmount());
        
        // Display status
        String status = circle.getStatus();
        if (SavingsCircle.STATUS_ACTIVE.equals(status)) {
            statusText.setText("Active");
            statusText.setTextColor(getResources().getColor(android.R.color.holo_green_dark, null));
        } else if (SavingsCircle.STATUS_COMPLETED.equals(status)) {
            statusText.setText("Completed");
            statusText.setTextColor(getResources().getColor(android.R.color.holo_blue_dark, null));
        } else {
            statusText.setText("Inactive");
            statusText.setTextColor(getResources().getColor(android.R.color.darker_gray, null));
        }
        
        // Display notes if available
        String notes = circle.getNotes();
        if (notes != null && !notes.trim().isEmpty()) {
            notesText.setVisibility(View.VISIBLE);
            notesText.setText(notes);
        } else {
            notesText.setVisibility(View.GONE);
        }
        
        // Calculate total including linked expenses (async - will update UI when loaded)
        calculateAndDisplayProgress(circle);
    }
    
    /**
     * Calculate and display progress including linked expenses
     * @param circle SavingsCircle to calculate progress for
     */
    private void calculateAndDisplayProgress(SavingsCircle circle) {
        // Get base contributions from members
        double baseContributions = circle.calculateTotalContributions();
        android.util.Log.d(TAG, "Base contributions: " + baseContributions);
        
        // Fetch linked expenses and add their amounts
        ExpenseRepository expenseRepository = ExpenseRepository.getInstance();
        expenseRepository.getExpensesSorted(new ExpenseRepository.ExpenseCallback() {
            @Override
            public void onSuccess(List<Expense> expenses) {
                android.util.Log.d(TAG, "Total expenses fetched: " 
                    + expenses.size());
                
                double linkedExpensesTotal = 0.0;
                int linkedCount = 0;
                for (Expense expense : expenses) {
                    android.util.Log.d(TAG, "Checking expense: " 
                        + expense.getName() + ", circleRef: " + expense.getCircleRef());
                    if (circleId.equals(expense.getCircleRef())) {
                        linkedExpensesTotal += expense.getAmount();
                        linkedCount++;
                        android.util.Log.d(TAG, "MATCHED - Adding expense: " 
                            + expense.getName() + ", amount: " + expense.getAmount());
                    }
                }
                
                android.util.Log.d(TAG, "Linked expenses found: " 
                    + linkedCount + ", total: " + linkedExpensesTotal);
                
                // Calculate total with linked expenses
                double totalContributed = baseContributions + linkedExpensesTotal;
                double progress = (totalContributed / circle.getGoalAmount()) * 100.0;
                progress = Math.min(100.0, Math.max(0.0, progress));
                
                // Update UI
                overallProgressBar.setProgress((int) progress);
                
                NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
                contributedAmountText.setText(currencyFormat.format(totalContributed)
                        + " contributed");
                goalAmountText.setText("of "
                        + currencyFormat.format(circle.getGoalAmount()));
                
                // Check if goal is met
                if (progress >= 100) {
                    Toast.makeText(SavingsCircleDetailsActivity.this, 
                                 "Congratulations! Goal achieved!", 
                                 Toast.LENGTH_LONG).show();
                }
            }
            
            @Override
            public void onError(String error) {
                // Fall back to showing just base contributions
                double totalContributed = baseContributions;
                double progress = circle.calculateProgress();
                
                overallProgressBar.setProgress((int) progress);
                
                NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
                contributedAmountText.setText(currencyFormat.format(totalContributed)
                        + " contributed");
                goalAmountText.setText("of "
                        + currencyFormat.format(circle.getGoalAmount()));
            }
        });
    }
    
    /**
     * Check if current user is the circle creator
     * @param circle SavingsCircle to check
     */
    private void checkIfCreator(SavingsCircle circle) {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser() != null
            ? FirebaseAuth.getInstance().getCurrentUser().getUid()
            : null;
        
        isCreator = circle.isCreator(currentUserId);
        
        // Show/hide creator-only UI elements
        fabActions.setVisibility(isCreator ? View.VISIBLE : View.GONE);
        btnInviteMember.setEnabled(isCreator);
    }
    
    /**
     * Show dialog to invite a member
     */
    private void showInviteMemberDialog() {
        View dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_invite_member, null);
        
        TextInputEditText emailInput = dialogView.findViewById(R.id.inviteeEmailInput);
        
        new AlertDialog.Builder(this)
            .setTitle("Invite Member")
            .setView(dialogView)
            .setPositiveButton("Send Invitation", (dialog, which) -> {
                String email = emailInput.getText() != null
                    ? emailInput.getText().toString().trim()
                    : "";
                
                // Validate email
                String error = InputValidator.validateEmailWithMessage(email);
                if (error != null) {
                    Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // Send invitation
                viewModel.sendInvitation(circleId, email);
                Toast.makeText(this, "Sending invitation to " + email, 
                             Toast.LENGTH_SHORT).show();
                
                // Reload pending invitations after a short delay to show the new invitation
                pendingInvitationsRecyclerView.postDelayed(() ->
                        loadPendingInvitations(), 500);
            })
            .setNegativeButton(BUTTON_TEXT_CANCEL, null)
            .show();
    }
    
    /**
     * Show dialog with creator actions (delete circle, etc.)
     */
    private void showCreatorActionsDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Circle Actions")
            .setItems(new String[]{"Delete Circle"}, (dialog, which) -> {
                if (which == 0) {
                    confirmDeleteCircle();
                }
            })
            .setNegativeButton(BUTTON_TEXT_CANCEL, null)
            .show();
    }
    
    /**
     * Confirm and delete circle
     */
    private void confirmDeleteCircle() {
        new AlertDialog.Builder(this)
            .setTitle("Delete Circle?")
            .setMessage("This will permanently delete the circle for all members. "
                    + "This action cannot be undone.")
            .setPositiveButton("Delete", (dialog, which) -> {
                viewModel.deleteCircle(circleId);
                Toast.makeText(this, "Deleting circle...", Toast.LENGTH_SHORT).show();
                
                // Go back after a short delay
                membersRecyclerView.postDelayed(() -> finish(), 1500);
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
        
        // Reload members when returning to this screen
        loadMembers();
        
        // Reload pending invitations to show any new invites
        loadPendingInvitations();
        
        // Update current time in adapter
        long currentTime = DateManager.getInstance(this).getCurrentTimeMillis();
        memberAdapter.updateCurrentTime(currentTime);
        
        // Check current circle for warnings on refresh
        if (circleId != null && currentCircle != null) {
            com.example.sprintproject.service.SavingsCircleWarningService.getInstance()
                .checkCircle(currentCircle);
        }
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        // Clear activity reference when paused
        com.example.sprintproject.service.SavingsCircleWarningService.getInstance()
            .clearCurrentActivity();
    }
    
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        // Navigate back to SavingsCircleActivity
        Intent intent = new Intent(this, SavingsCircleActivity.class);
        startActivity(intent);
        finish();
    }
}
