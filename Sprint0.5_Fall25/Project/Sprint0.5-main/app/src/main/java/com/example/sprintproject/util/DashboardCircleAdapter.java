package com.example.sprintproject.util;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.SavingsCircle;
import com.example.sprintproject.view.SavingsCircleDetailsActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying savings circles in the dashboard
 * Shows condensed view with key metrics
 */
public class DashboardCircleAdapter extends
        RecyclerView.Adapter<DashboardCircleAdapter.CircleViewHolder> {

    private List<SavingsCircle> circles;
    private final Context context;

    public DashboardCircleAdapter(Context context) {
        this.context = context;
        this.circles = new ArrayList<>();
    }

    public void setCircles(List<SavingsCircle> circles) {
        this.circles = circles != null ? circles : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CircleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_dashboard_circle, parent, false);
        return new CircleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CircleViewHolder holder, int position) {
        SavingsCircle circle = circles.get(position);
        holder.bind(circle);
    }

    @Override
    public int getItemCount() {
        return circles.size();
    }

    class CircleViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvCircleName;
        private final TextView tvCircleGoal;
        private final TextView tvCircleSaved;
        private final TextView tvCircleProgress;
        private final ProgressBar progressBar;

        public CircleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCircleName = itemView.findViewById(R.id.tvCircleName);
            tvCircleGoal = itemView.findViewById(R.id.tvCircleGoal);
            tvCircleSaved = itemView.findViewById(R.id.tvCircleSaved);
            tvCircleProgress = itemView.findViewById(R.id.tvCircleProgress);
            progressBar = itemView.findViewById(R.id.progressBar);
        }

        public void bind(SavingsCircle circle) {
            tvCircleName.setText(circle.getGroupName());
            tvCircleGoal.setText(String.format(Locale.getDefault(), 
                    "$%.2f", circle.getGoalAmount()));
            
            double totalContributions = circle.calculateTotalContributions();
            tvCircleSaved.setText(String.format(Locale.getDefault(), 
                    "$%.2f", totalContributions));

            // Calculate progress percentage
            double progress = circle.calculateProgress();

            tvCircleProgress.setText(String.format(Locale.getDefault(), 
                    "%.0f%%", progress));
            progressBar.setProgress((int) progress);

            // Click listener to navigate to circle details
            itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, SavingsCircleDetailsActivity.class);
                intent.putExtra(SavingsCircleDetailsActivity.EXTRA_CIRCLE_ID, circle.getCircleId());
                context.startActivity(intent);
            });
        }
    }
}
