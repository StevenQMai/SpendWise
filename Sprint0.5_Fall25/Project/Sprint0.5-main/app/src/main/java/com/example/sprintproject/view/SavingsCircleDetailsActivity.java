package com.example.sprintproject.view;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.SavingsCircle;
import com.example.sprintproject.repository.SavingsCircleRepository;
import com.example.sprintproject.viewmodel.SavingsCircleViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.ListenerRegistration;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SavingsCircleDetailsActivity extends AppCompatActivity {

    private static final String TAG = "SavingsCircleDetails";

    // UI Components
    private ImageButton btnBack;
    private TextView groupNameText;
    private TextView challengeTitleText;
    private TextView goalAmountText;
    private TextView frequencyText;
    private TextView notesText;
    private TextView totalContributionsText;
    private TextView remainingAmountText;
    private ProgressBar progressBar;
    private TextView progressPercentageText;
    private TextView statusBadge;
    private CardView membersCard;
    private RecyclerView membersRecyclerView;
    private TextView membersEmptyText;
    private CircleMemberAdapter membersAdapter;
    private TextView createdDateText;

    // ViewModels and Repositories
    private SavingsCircleViewModel viewModel;
    private SavingsCircleRepository repository;

    // Data
    private String circleId;
    private SavingsCircle currentCircle;
    private ListenerRegistration circleListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_savings_circle_details);

        // Get circle ID from intent
        circleId = getIntent().getStringExtra("CIRCLE_ID");
        if (circleId == null) {
            Toast.makeText(this, "Error: Circle not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        initializeViews();

        // Initialize ViewModels and Repositories
        viewModel = new ViewModelProvider(this).get(SavingsCircleViewModel.class);
        repository = SavingsCircleRepository.getInstance();

        // Setup click listeners
        setupClickListeners();

        // Load circle data
        loadCircleData();
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btnBack);
        groupNameText = findViewById(R.id.groupNameText);
        challengeTitleText = findViewById(R.id.challengeTitleText);
        goalAmountText = findViewById(R.id.goalAmountText);
        frequencyText = findViewById(R.id.frequencyText);
        notesText = findViewById(R.id.notesText);
        totalContributionsText = findViewById(R.id.totalContributionsText);
        remainingAmountText = findViewById(R.id.remainingAmountText);
        progressBar = findViewById(R.id.progressBar);
        progressPercentageText = findViewById(R.id.progressPercentageText);
        statusBadge = findViewById(R.id.statusBadge);
        membersCard = findViewById(R.id.membersCard);
        membersRecyclerView = findViewById(R.id.membersRecyclerView);
        membersEmptyText = findViewById(R.id.membersEmptyText);
        createdDateText = findViewById(R.id.createdDateText);

        // Setup RecyclerView for members
        membersAdapter = new CircleMemberAdapter();
        membersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        membersRecyclerView.setAdapter(membersAdapter);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadCircleData() {
        // Load circle from repository
        repository.getCircleById(circleId, new SavingsCircleRepository.SingleCircleCallback() {
            @Override
            public void onSuccess(SavingsCircle circle) {
                currentCircle = circle;
                updateUI(circle);

                // Setup real-time listener
                setupRealtimeListener();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(SavingsCircleDetailsActivity.this,
                        "Error loading circle: " + error, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void setupRealtimeListener() {
        // Remove old listener if exists
        if (circleListener != null) {
            circleListener.remove();
        }

        // Add real-time listener for circle updates
        circleListener = repository.addCircleListener(circleId,
                new SavingsCircleRepository.CircleUpdateListener() {
                    @Override
                    public void onCircleUpdated(SavingsCircle circle) {
                        currentCircle = circle;
                        updateUI(circle);
                    }

                    @Override
                    public void onError(String error) {
                        // Log error but don't disrupt UI
                    }
                });
    }

    private void updateUI(SavingsCircle circle) {
        if (circle == null) {
            return;
        }

        // Basic info
        groupNameText.setText(circle.getGroupName());
        challengeTitleText.setText(circle.getChallengeTitle());
        frequencyText.setText(capitalize(circle.getFrequency()));

        // Format goal amount
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
        goalAmountText.setText(currencyFormat.format(circle.getGoalAmount()));

        // Notes
        if (circle.getNotes() != null && !circle.getNotes().trim().isEmpty()) {
            notesText.setText(circle.getNotes());
            notesText.setVisibility(View.VISIBLE);
        } else {
            notesText.setVisibility(View.GONE);
        }

        // Calculate progress
        double totalContributions = circle.calculateTotalContributions();
        double goalAmount = circle.getGoalAmount();
        double remaining = Math.max(0, goalAmount - totalContributions);
        double progress = circle.calculateProgress();

        // Update progress bar
        progressBar.setProgress((int) progress);
        progressPercentageText.setText(String.format(Locale.US, "%.1f%%", progress));

        // Update amounts
        totalContributionsText.setText(currencyFormat.format(totalContributions));
        remainingAmountText.setText(currencyFormat.format(remaining));

        // Update status badge
        updateStatusBadge(circle, progress);

        // Update created date
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d, yyyy", Locale.US);
        String dateText = "Created: " + dateFormat.format(new Date(circle.getCreatedAt()));
        createdDateText.setText(dateText);

        // Update members list
        updateMembersList(circle);
    }

    private void updateStatusBadge(SavingsCircle circle, double progress) {
        String statusText;
        int statusColor;

        if (progress >= 100) {
            statusText = "Completed";
            statusColor = Color.parseColor("#4CAF50"); // Green
        } else if (SavingsCircle.STATUS_CANCELLED.equals(circle.getStatus())) {
            statusText = "Cancelled";
            statusColor = Color.parseColor("#9E9E9E"); // Gray
        } else {
            statusText = "Active";
            if (progress >= 50) {
                statusColor = Color.parseColor("#2196F3"); // Blue
            } else {
                statusColor = Color.parseColor("#FFC107"); // Yellow
            }
        }

        statusBadge.setText(statusText);
        statusBadge.setTextColor(statusColor);

        // Update badge background
        GradientDrawable badgeDrawable = (GradientDrawable) statusBadge.getBackground();
        if (badgeDrawable != null) {
            int backgroundColor = Color.argb(51,
                    Color.red(statusColor),
                    Color.green(statusColor),
                    Color.blue(statusColor));
            badgeDrawable.setColor(backgroundColor);
        }
    }

    private void updateMembersList(SavingsCircle circle) {
        List<String> memberIds = circle.getMemberIds();
        Map<String, Double> contributions = circle.getMemberContributions();

        if (memberIds == null || memberIds.isEmpty()) {
            membersRecyclerView.setVisibility(View.GONE);
            membersEmptyText.setVisibility(View.VISIBLE);
            return;
        }

        membersRecyclerView.setVisibility(View.VISIBLE);
        membersEmptyText.setVisibility(View.GONE);

        // Create member data list
        List<CircleMemberAdapter.MemberData> memberDataList = new java.util.ArrayList<>();
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : null;

        for (String memberId : memberIds) {
            double contribution = contributions != null && contributions.containsKey(memberId)
                    ? contributions.get(memberId) : 0.0;
            boolean isCreator = circle.isCreator(memberId);
            boolean isCurrentUser = memberId.equals(currentUserId);

            // Get member email if available (creator email is stored in circle)
            String memberEmail = isCreator ? circle.getCreatorEmail() : "Member";

            memberDataList.add(new CircleMemberAdapter.MemberData(
                    memberId,
                    memberEmail,
                    contribution,
                    isCreator,
                    isCurrentUser
            ));
        }

        membersAdapter.updateMembers(memberDataList);
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Remove listener when activity is destroyed
        if (circleListener != null) {
            circleListener.remove();
            circleListener = null;
        }
    }
}

