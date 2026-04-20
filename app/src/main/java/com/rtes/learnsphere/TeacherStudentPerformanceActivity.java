package com.rtes.learnsphere;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.List;

public class TeacherStudentPerformanceActivity extends AppCompatActivity {

    private Button btnTestData;
    private LinearLayout llStudentInfo;
    private LinearLayout llPerformanceData;
    private LineChart lineChart;
    private TextView tvChartPlaceholder;
    private TextView tvStudentName, tvStudentRoll, tvStudentEmail, tvStudentSemester, tvStudentDepartment;
    private TextView tvTotalViews, tvAvgDailyViews, tvNotesViewed, tvAvgQuizScore;
    private ApiService api;
    private SessionManager sessionManager;
    private boolean chartAvailable = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            Log.d("TeacherStudentPerformance", "Starting onCreate");
            setContentView(R.layout.activity_teacher_student_performance);
            Log.d("TeacherStudentPerformance", "Layout set successfully");

            api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);
            sessionManager = new SessionManager(this);
            Log.d("TeacherStudentPerformance", "API and SessionManager initialized");

            // Initialize views with null checks
            initializeViews();
            Log.d("TeacherStudentPerformance", "Views initialized successfully");

            // Set up click listeners
            setupClickListeners();
            Log.d("TeacherStudentPerformance", "Click listeners set up successfully");

            Log.d("TeacherStudentPerformance", "onCreate completed successfully");

        } catch (Exception e) {
            Log.e("TeacherStudentPerformance", "Error in onCreate", e);
            Toast.makeText(this, "Error initializing activity: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish(); // Close the activity if there's an error
        }
    }

    private void initializeViews() {
        try {
            btnTestData = findViewById(R.id.btnTestData);
            llStudentInfo = findViewById(R.id.llStudentInfo);
            llPerformanceData = findViewById(R.id.llPerformanceData);
            tvChartPlaceholder = findViewById(R.id.tvChartPlaceholder);

            // Try to initialize chart - if it fails, we'll use placeholder
            try {
                lineChart = findViewById(R.id.lineChart);
                if (lineChart != null) {
                    chartAvailable = true;
                    Log.d("TeacherStudentPerformance", "Chart initialized successfully");
                } else {
                    chartAvailable = false;
                    Log.w("TeacherStudentPerformance", "Chart not found in layout");
                }
            } catch (Exception e) {
                chartAvailable = false;
                Log.w("TeacherStudentPerformance", "Chart initialization failed: " + e.getMessage());
            }

            // Student info views
            tvStudentName = findViewById(R.id.tvStudentName);
            tvStudentRoll = findViewById(R.id.tvStudentRoll);
            tvStudentEmail = findViewById(R.id.tvStudentEmail);
            tvStudentSemester = findViewById(R.id.tvStudentSemester);
            tvStudentDepartment = findViewById(R.id.tvStudentDepartment);

            // Performance views
            tvTotalViews = findViewById(R.id.tvTotalViews);
            tvAvgDailyViews = findViewById(R.id.tvAvgDailyViews);
            tvNotesViewed = findViewById(R.id.tvNotesViewed);
            tvAvgQuizScore = findViewById(R.id.tvAvgQuizScore);

            // Check if any critical views are null
            if (btnTestData == null || llStudentInfo == null || llPerformanceData == null || tvChartPlaceholder == null) {
                throw new RuntimeException("Critical views not found in layout");
            }

            Log.d("TeacherStudentPerformance", "All views initialized successfully. Chart available: " + chartAvailable);

        } catch (Exception e) {
            Log.e("TeacherStudentPerformance", "Error initializing views", e);
            throw new RuntimeException("Failed to initialize views: " + e.getMessage(), e);
        }
    }

    private void setupClickListeners() {
        try {
            btnTestData.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    testWithSampleData();
                }
            });

            Log.d("TeacherStudentPerformance", "Click listeners set up successfully");

        } catch (Exception e) {
            Log.e("TeacherStudentPerformance", "Error setting up click listeners", e);
            throw new RuntimeException("Failed to set up click listeners: " + e.getMessage(), e);
        }
    }

    private void displayStudentPerformance(StudentPerformanceByRollResponse response) {
        try {
            Log.d("TeacherStudentPerformance", "Displaying student performance data");

            // Show student information with null checks
            if (response.student != null) {
                tvStudentName.setText("Name: " + (response.student.name != null ? response.student.name : "N/A"));
                tvStudentRoll.setText("Roll No: " + (response.student.roll_no != null ? response.student.roll_no : "N/A"));
                tvStudentEmail.setText("Email: " + (response.student.email != null ? response.student.email : "N/A"));
                tvStudentSemester.setText("Semester: " + (response.student.semester != null ? response.student.semester : "N/A"));
                tvStudentDepartment.setText("Department: " + (response.student.department != null ? response.student.department : "N/A"));
                llStudentInfo.setVisibility(View.VISIBLE);
                Log.d("TeacherStudentPerformance", "Student info displayed");
            } else {
                Log.w("TeacherStudentPerformance", "Student info is null");
                Toast.makeText(this, "Student information not available", Toast.LENGTH_SHORT).show();
            }

            // Show performance metrics with null checks
            if (response.performance != null) {
                tvTotalViews.setText("Total PDF Views: " + response.performance.total_views);
                tvAvgDailyViews.setText("Avg Daily Views: " + String.format("%.1f", response.performance.avg_daily_views));
                tvNotesViewed.setText("Notes Viewed: " + response.performance.notes_viewed_count);
                tvAvgQuizScore.setText("Avg Quiz Score: " + String.format("%.1f%%", response.performance.avg_quiz_score));
                llPerformanceData.setVisibility(View.VISIBLE);
                Log.d("TeacherStudentPerformance", "Performance metrics displayed");
            } else {
                Log.w("TeacherStudentPerformance", "Performance metrics are null");
                Toast.makeText(this, "Performance metrics not available", Toast.LENGTH_SHORT).show();
            }

            // Setup line chart with comprehensive null checks
            if (response.chart_data != null && !response.chart_data.isEmpty()) {
                Log.d("TeacherStudentPerformance", "Setting up chart with " + response.chart_data.size() + " data points");
                setupPerformanceChart(response.chart_data, response.chart_labels);
            } else {
                Log.w("TeacherStudentPerformance", "No chart data available");
                showChartPlaceholder("No PDF view data available for chart");
            }
        } catch (Exception e) {
            Log.e("TeacherStudentPerformance", "Error displaying student performance", e);
            Toast.makeText(this, "Error displaying data: " + e.getMessage(), Toast.LENGTH_LONG).show();
            hideStudentData();
        }
    }

    private void setupPerformanceChart(List<ChartDataPoint> chartData, List<String> labels) {
        try {
            Log.d("TeacherStudentPerformance", "Setting up performance chart");

            // Check if chart is available
            if (!chartAvailable || lineChart == null) {
                Log.w("TeacherStudentPerformance", "Chart not available, showing placeholder");
                showChartPlaceholder("Chart data: " + chartData.size() + " points");
                return;
            }

            if (chartData == null || chartData.isEmpty()) {
                Log.w("TeacherStudentPerformance", "Chart data is null or empty");
                showChartPlaceholder("No chart data available");
                return;
            }

            List<Entry> entries = new ArrayList<>();

            for (ChartDataPoint point : chartData) {
                if (point != null) {
                    entries.add(new Entry(point.x, point.y));
                }
            }

            if (entries.isEmpty()) {
                Log.w("TeacherStudentPerformance", "No valid chart entries");
                showChartPlaceholder("No valid chart data");
                return;
            }

            Log.d("TeacherStudentPerformance", "Created " + entries.size() + " chart entries");

            // Debug: Log first few entries
            for (int i = 0; i < Math.min(entries.size(), 3); i++) {
                Entry entry = entries.get(i);
                Log.d("TeacherStudentPerformance", "Entry " + i + ": x=" + entry.getX() + ", y=" + entry.getY());
            }

            // Create dataset
            LineDataSet dataSet = new LineDataSet(entries, "PDF Views Over Time");

            // Customize line appearance for better readability
            dataSet.setColor(android.R.color.holo_blue_dark);
            dataSet.setCircleColor(android.R.color.holo_blue_dark);
            dataSet.setLineWidth(4f);
            dataSet.setCircleRadius(8f);
            dataSet.setValueTextSize(14f);
            dataSet.setDrawValues(true);
            dataSet.setDrawCircles(true);
            dataSet.setDrawFilled(false); // Remove fill for cleaner line graph
            dataSet.setValueTextColor(android.R.color.black);
            dataSet.setHighLightColor(android.R.color.holo_orange_light);
            dataSet.setHighlightLineWidth(2f);

            // Create line data
            LineData lineData = new LineData(dataSet);
            lineChart.setData(lineData);

            // Customize chart appearance
            lineChart.getDescription().setText("PDF Views Over Time (Last 7 Days)");
            lineChart.getDescription().setTextSize(16f);
            lineChart.getDescription().setTextColor(android.R.color.black);
            lineChart.getDescription().setPosition(800, 50); // Position description

            // Force chart to be visible
            lineChart.setVisibility(View.VISIBLE);
            lineChart.bringToFront();

            // Enable touch gestures
            lineChart.setTouchEnabled(true);
            lineChart.setDragEnabled(true);
            lineChart.setScaleEnabled(true);
            lineChart.setPinchZoom(true);

            // Set axis labels with null checks
            if (labels != null && !labels.isEmpty()) {
                lineChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
                Log.d("TeacherStudentPerformance", "Set " + labels.size() + " chart labels");
            } else {
                Log.w("TeacherStudentPerformance", "Chart labels are null or empty");
            }

            lineChart.getAxisLeft().setValueFormatter(new ValueFormatter() {
                @Override
                public String getFormattedValue(float value) {
                    return (int)value + " views";
                }
            });

            // Set Y-axis range with better scaling
            float maxValue = 0;
            for (Entry entry : entries) {
                if (entry.getY() > maxValue) {
                    maxValue = entry.getY();
                }
            }
            lineChart.getAxisLeft().setAxisMinimum(0f);
            lineChart.getAxisLeft().setAxisMaximum(Math.max(maxValue + 2, 5f)); // Dynamic max with buffer

            // Customize X-axis
            XAxis xAxis = lineChart.getXAxis();
            xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
            xAxis.setGranularity(1f);
            xAxis.setLabelCount(Math.min(labels != null ? labels.size() : 5, 10));
            xAxis.setDrawGridLines(true);
            xAxis.setGridColor(android.R.color.darker_gray);

            // Customize Y-axis
            YAxis leftAxis = lineChart.getAxisLeft();
            leftAxis.setGranularity(1f);
            leftAxis.setDrawGridLines(true);
            leftAxis.setGridColor(android.R.color.darker_gray);

            // Hide right axis
            lineChart.getAxisRight().setEnabled(false);

            // Add legend
            lineChart.getLegend().setEnabled(true);
            lineChart.getLegend().setTextSize(12f);

            // Add animation
            lineChart.animateX(1000);
            lineChart.animateY(1000);

            // Refresh chart
            lineChart.invalidate();

            // Hide placeholder and show chart
            if (tvChartPlaceholder != null) {
                tvChartPlaceholder.setVisibility(View.GONE);
            }
            lineChart.setVisibility(View.VISIBLE);

            Log.d("TeacherStudentPerformance", "Chart setup completed successfully");

        } catch (Exception e) {
            Log.e("TeacherStudentPerformance", "Error setting up chart", e);
            showChartPlaceholder("Chart error: " + e.getMessage());
        }
    }

    private void showChartPlaceholder(String message) {
        try {
            if (tvChartPlaceholder != null) {
                tvChartPlaceholder.setText(message);
                tvChartPlaceholder.setVisibility(View.VISIBLE);
            }
            if (lineChart != null && chartAvailable) {
                lineChart.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Log.e("TeacherStudentPerformance", "Error showing chart placeholder", e);
        }
    }

    private void hideStudentData() {
        try {
            if (llStudentInfo != null) {
                llStudentInfo.setVisibility(View.GONE);
            }
            if (llPerformanceData != null) {
                llPerformanceData.setVisibility(View.GONE);
            }
            showChartPlaceholder("Chart will be displayed here");
        } catch (Exception e) {
            Log.e("TeacherStudentPerformance", "Error hiding student data", e);
        }
    }

    private void testWithSampleData() {
        try {
            Toast.makeText(this, "Loading test data...", Toast.LENGTH_SHORT).show();
            Log.d("TeacherStudentPerformance", "Loading test data");

            api.getTestStudentPerformance().enqueue(new Callback<StudentPerformanceByRollResponse>() {
                @Override
                public void onResponse(Call<StudentPerformanceByRollResponse> call, Response<StudentPerformanceByRollResponse> response) {
                    try {
                        Log.d("TeacherStudentPerformance", "Test data response received. Code: " + response.code());

                        if (!response.isSuccessful()) {
                            Log.e("TeacherStudentPerformance", "Test data unsuccessful response: " + response.code());
                            Toast.makeText(TeacherStudentPerformanceActivity.this,
                                    "Test data server error: " + response.code(), Toast.LENGTH_LONG).show();
                            return;
                        }

                        StudentPerformanceByRollResponse res = response.body();
                        if (res == null) {
                            Log.e("TeacherStudentPerformance", "Test data response body is null");
                            Toast.makeText(TeacherStudentPerformanceActivity.this,
                                    "No test data received from server", Toast.LENGTH_LONG).show();
                            return;
                        }

                        if (res.ok) {
                            displayStudentPerformance(res);
                            Toast.makeText(TeacherStudentPerformanceActivity.this,
                                    "Test data loaded successfully!", Toast.LENGTH_SHORT).show();
                        } else {
                            String errorMsg = "Failed to load test data";
                            if (res.error != null && !res.error.isEmpty()) {
                                errorMsg += ": " + res.error;
                            }
                            Log.e("TeacherStudentPerformance", "Test data API error: " + errorMsg);
                            Toast.makeText(TeacherStudentPerformanceActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        Log.e("TeacherStudentPerformance", "Error processing test data response", e);
                        Toast.makeText(TeacherStudentPerformanceActivity.this,
                                "Error processing test data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<StudentPerformanceByRollResponse> call, Throwable t) {
                    Log.e("TeacherStudentPerformance", "Test data network error", t);
                    String errorMsg = "Test data network error: " + t.getMessage();
                    if (t.getMessage() != null && t.getMessage().contains("Unable to resolve host")) {
                        errorMsg = "Cannot connect to server for test data. Check your internet connection and server URL.";
                    }
                    Toast.makeText(TeacherStudentPerformanceActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            });
        } catch (Exception e) {
            Log.e("TeacherStudentPerformance", "Error in testWithSampleData", e);
            Toast.makeText(this, "Error loading test data: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}