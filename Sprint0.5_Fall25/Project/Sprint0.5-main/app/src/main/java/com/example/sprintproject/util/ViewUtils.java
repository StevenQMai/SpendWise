package com.example.sprintproject.util;

import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

/**
 * Utility class for common view operations
 */
public final class ViewUtils {

    private ViewUtils() {
        // Private constructor to prevent instantiations
    }

    /**
     * Shows the empty state view and hides the recycler views
     * @param emptyStateText the TextView to shows
     * @param recyclerView the RecyclerView to hides
     */
    public static void showEmptyState(TextView emptyStateText, RecyclerView recyclerView) {
        if (emptyStateText != null) {
            emptyStateText.setVisibility(View.VISIBLE);
        }
        if (recyclerView != null) {
            recyclerView.setVisibility(View.GONE);
        }
    }

    /**
     * Hides the empty state view and shows the recycler views
     * @param emptyStateText the TextView to hides
     * @param recyclerView the RecyclerView to shows
     */
    public static void showListView(TextView emptyStateText, RecyclerView recyclerView) {
        if (emptyStateText != null) {
            emptyStateText.setVisibility(View.GONE);
        }
        if (recyclerView != null) {
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Sets the visibility of a view safely (checks for null)
     * @param view the view to set visibility fors
     * @param visibility the visibility constant (View.VISIBLE, View.GONE, etc.).
     */
    public static void setVisibility(View view, int visibility) {
        if (view != null) {
            view.setVisibility(visibility);
        }
    }
}
