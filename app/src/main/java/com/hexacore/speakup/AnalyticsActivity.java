package com.hexacore.speakup;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

public class AnalyticsActivity extends AppCompatActivity {

    ImageView backButton;
    TextView tvTotalComplaints;
    TextView tvPendingCount;
    TextView tvReviewedCount;
    TextView tvResolvedCount;
    TextView tvEmptyAnalytics;
    LinearLayout barChartContainer;

    FirebaseFirestore db;

    // Category counts
    Map<String, Integer> categoryCount = new HashMap<>();
    int totalComplaints = 0;
    int pendingCount = 0;
    int reviewedCount = 0;
    int resolvedCount = 0;
    int maxCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.analytics_page_screen);

        // Set status bar color
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.secondary_color));

        backButton = findViewById(R.id.back_button);
        tvTotalComplaints = findViewById(R.id.tv_total_complaints);
        tvPendingCount = findViewById(R.id.tv_pending_count);
        tvReviewedCount = findViewById(R.id.tv_reviewed_count);
        tvResolvedCount = findViewById(R.id.tv_resolved_count);
        tvEmptyAnalytics = findViewById(R.id.tv_empty_analytics);
        barChartContainer = findViewById(R.id.bar_chart_container);

        db = FirebaseFirestore.getInstance();

        backButton.setOnClickListener(v -> finish());

        loadAnalytics();
    }

    private void loadAnalytics() {
        // Reset counts
        categoryCount.clear();
        totalComplaints = 0;
        pendingCount = 0;
        reviewedCount = 0;
        resolvedCount = 0;
        maxCount = 0;

        db.collection("speakupUsers")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot userDoc : queryDocumentSnapshots) {
                        Map<String, Object> complaintsMap = (Map<String, Object>) userDoc.get("complaint");

                        if (complaintsMap != null && !complaintsMap.isEmpty()) {
                            for (Map.Entry<String, Object> entry : complaintsMap.entrySet()) {
                                Map<String, Object> complaint = (Map<String, Object>) entry.getValue();

                                // Increment total
                                totalComplaints++;

                                // Count by category
                                String category = (String) complaint.get("category");
                                if (category != null) {
                                    categoryCount.put(category, categoryCount.getOrDefault(category, 0) + 1);
                                    maxCount = Math.max(maxCount, categoryCount.get(category));
                                }

                                // Count by status
                                String status = (String) complaint.get("status");
                                if (status != null) {
                                    switch (status.toLowerCase()) {
                                        case "pending":
                                            pendingCount++;
                                            break;
                                        case "reviewed":
                                            reviewedCount++;
                                            break;
                                        case "resolved":
                                            resolvedCount++;
                                            break;
                                    }
                                }
                            }
                        }
                    }

                    // Update UI
                    updateUI();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error loading analytics: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void updateUI() {
        // Update summary cards
        tvTotalComplaints.setText(String.valueOf(totalComplaints));
        tvPendingCount.setText(String.valueOf(pendingCount));
        tvReviewedCount.setText(String.valueOf(reviewedCount));
        tvResolvedCount.setText(String.valueOf(resolvedCount));

        // Update bar chart
        barChartContainer.removeAllViews();

        if (categoryCount.isEmpty()) {
            tvEmptyAnalytics.setVisibility(View.VISIBLE);
        } else {
            tvEmptyAnalytics.setVisibility(View.GONE);

            // Sort categories by count (highest first)
            categoryCount.entrySet().stream()
                    .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                    .forEach(entry -> {
                        addBarChartItem(entry.getKey(), entry.getValue());
                    });
        }
    }

    private void addBarChartItem(String category, int count) {
        View barView = LayoutInflater.from(this).inflate(
                R.layout.item_bar_chart, barChartContainer, false);

        TextView tvCategoryName = barView.findViewById(R.id.tv_category_name);
        TextView tvCategoryCount = barView.findViewById(R.id.tv_category_count);
        View bar = barView.findViewById(R.id.bar_view);

        tvCategoryName.setText(category);
        tvCategoryCount.setText(String.valueOf(count));

        // Calculate bar width as percentage of max count
        float percentage = maxCount > 0 ? (float) count / maxCount : 0;

        // Set bar width dynamically
        ViewGroup.LayoutParams params = bar.getLayoutParams();
        int maxWidth = barChartContainer.getWidth() - 40; // Leave some padding
        if (maxWidth > 0) {
            params.width = (int) (maxWidth * percentage);
        } else {
            // If width not calculated yet, post to set after layout
            barChartContainer.post(() -> {
                int width = barChartContainer.getWidth() - 40;
                params.width = (int) (width * percentage);
                bar.setLayoutParams(params);
            });
        }
        bar.setLayoutParams(params);

        barChartContainer.addView(barView);
    }
}