package com.rtes.learnsphere;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.List;

public class PerformanceActivity extends AppCompatActivity {

    private LineChart studentChart;
    private LineChart lineChart;
    private LineChart quizMarksChart;
    private TextView tvTotalStudents, tvAvgPerformance, tvTotalViews, tvNotesViewed;
    private ApiService api;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_performance);

        api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);
        sessionManager = new SessionManager(this);

        studentChart = findViewById(R.id.studentChart);
        lineChart = findViewById(R.id.lineChart);
        quizMarksChart = findViewById(R.id.quizMarksChart);
        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        tvAvgPerformance = findViewById(R.id.tvAvgPerformance);
        tvTotalViews = findViewById(R.id.tvTotalViews);
        tvNotesViewed = findViewById(R.id.tvNotesViewed);

        loadPerformanceData();
        loadQuizMarksData();
    }

    private void loadPerformanceData() {
        String token = sessionManager.getToken();
        if (token == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading message
        Toast.makeText(this, "Loading performance data...", Toast.LENGTH_SHORT).show();

        // Load analytics data from backend
        api.getNotesPerformance().enqueue(new Callback<NotesPerformanceResponse>() {
            @Override
            public void onResponse(Call<NotesPerformanceResponse> call, Response<NotesPerformanceResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().ok) {
                    NotesPerformanceResponse data = response.body();
                    if (data.summary != null && data.top_students != null && data.trend_data != null) {
                        setupCharts(data.top_students, data.trend_data);
                        updateStatistics(data.summary);
                        Toast.makeText(PerformanceActivity.this, "Performance data loaded successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(PerformanceActivity.this, "No performance data available", Toast.LENGTH_SHORT).show();
                        showDefaultValues();
                    }
                } else {
                    String errorMsg = "Failed to load analytics data";
                    if (response.body() != null && response.body().error != null) {
                        errorMsg += ": " + response.body().error;
                    }
                    Toast.makeText(PerformanceActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                    showDefaultValues();
                }
            }

            @Override
            public void onFailure(Call<NotesPerformanceResponse> call, Throwable t) {
                Toast.makeText(PerformanceActivity.this, "Connection failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                showDefaultValues();
            }
        });
    }

    private void setupCharts(List<TopStudent> topStudents, List<TrendData> trendData) {
        // Setup Line Chart - Top Students (replacing bar chart)
        if (topStudents != null && !topStudents.isEmpty()) {
            List<Entry> studentEntries = new ArrayList<>();
            List<String> studentNames = new ArrayList<>();

            for (int i = 0; i < Math.min(topStudents.size(), 5); i++) {
                TopStudent student = topStudents.get(i);
                studentEntries.add(new Entry(i, student.total_views));
                studentNames.add(student.student_name != null ? student.student_name : "Student " + (i + 1));
            }

            LineDataSet studentDataSet = new LineDataSet(studentEntries, "Top Students by Views");

            // Enhanced line chart styling for students
            studentDataSet.setColor(Color.BLACK);
            studentDataSet.setCircleColor(Color.BLACK);
            studentDataSet.setLineWidth(2f);
            studentDataSet.setCircleRadius(3f);
            studentDataSet.setValueTextSize(12f);
            studentDataSet.setDrawValues(true);
            studentDataSet.setDrawCircles(true);
            studentDataSet.setDrawFilled(false);
            studentDataSet.setValueTextColor(android.R.color.black);
            studentDataSet.setHighLightColor(android.R.color.holo_orange_light);
            studentDataSet.setHighlightLineWidth(2f);

            LineData studentLineData = new LineData(studentDataSet);
            studentChart.setData(studentLineData);

            // Configure the chart
            studentChart.getDescription().setText("Top Students Performance (Views)");
            studentChart.getDescription().setTextSize(14f);
            studentChart.getDescription().setTextColor(android.R.color.black);

            // Enable touch gestures
            studentChart.setTouchEnabled(true);
            studentChart.setDragEnabled(true);
            studentChart.setScaleEnabled(true);
            studentChart.setPinchZoom(true);

            // Configure axes
            studentChart.getXAxis().setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
            studentChart.getXAxis().setGranularity(1f);
            studentChart.getXAxis().setDrawGridLines(true);
            studentChart.getXAxis().setGridColor(android.R.color.darker_gray);
            studentChart.getXAxis().setValueFormatter(new com.github.mikephil.charting.formatter.IndexAxisValueFormatter(studentNames));

            studentChart.getAxisLeft().setGranularity(1f);
            studentChart.getAxisLeft().setDrawGridLines(true);
            studentChart.getAxisLeft().setGridColor(android.R.color.darker_gray);
            studentChart.getAxisLeft().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
                @Override
                public String getFormattedValue(float value) {
                    return (int)value + " views";
                }
            });

            // Hide right axis
            studentChart.getAxisRight().setEnabled(false);

            // Add legend
            studentChart.getLegend().setEnabled(true);
            studentChart.getLegend().setTextSize(12f);

            // Add animation
            studentChart.animateX(1000);
            studentChart.animateY(1000);

            studentChart.invalidate();
        } else {
            // Show sample data for demonstration
            setupSampleStudentChart();
        }

        // Setup Line Chart - Trend Data with improved configuration
        if (trendData != null && !trendData.isEmpty()) {
            List<Entry> lineEntries = new ArrayList<>();
            for (int i = 0; i < trendData.size(); i++) {
                lineEntries.add(new Entry(i, trendData.get(i).views));
            }

            LineDataSet lineDataSet = new LineDataSet(lineEntries, "Daily Views Trend");

            // Enhanced line chart styling
            lineDataSet.setColor(Color.BLACK);
            lineDataSet.setCircleColor(Color.BLACK);
            lineDataSet.setLineWidth(2f);
            lineDataSet.setCircleRadius(3f);
            lineDataSet.setValueTextSize(12f);
            lineDataSet.setDrawValues(true);
            lineDataSet.setDrawCircles(true);
            lineDataSet.setDrawFilled(false);
            lineDataSet.setValueTextColor(android.R.color.black);
            lineDataSet.setHighLightColor(android.R.color.holo_orange_light);
            lineDataSet.setHighlightLineWidth(2f);

            LineData lineData = new LineData(lineDataSet);
            lineChart.setData(lineData);

            // Enhanced chart configuration
            lineChart.getDescription().setText("Views Trend Over Time (Last 7 Days)");
            lineChart.getDescription().setTextSize(14f);
            lineChart.getDescription().setTextColor(android.R.color.black);

            // Enable touch gestures
            lineChart.setTouchEnabled(true);
            lineChart.setDragEnabled(true);
            lineChart.setScaleEnabled(true);
            lineChart.setPinchZoom(true);

            // Configure axes
            lineChart.getXAxis().setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
            lineChart.getXAxis().setGranularity(1f);
            lineChart.getXAxis().setDrawGridLines(true);
            lineChart.getXAxis().setGridColor(android.R.color.darker_gray);

            lineChart.getAxisLeft().setGranularity(1f);
            lineChart.getAxisLeft().setDrawGridLines(true);
            lineChart.getAxisLeft().setGridColor(android.R.color.darker_gray);
            lineChart.getAxisLeft().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
                @Override
                public String getFormattedValue(float value) {
                    return (int)value + " views";
                }
            });

            // Hide right axis
            lineChart.getAxisRight().setEnabled(false);

            // Add legend
            lineChart.getLegend().setEnabled(true);
            lineChart.getLegend().setTextSize(12f);

            // Add animation
            lineChart.animateX(1000);
            lineChart.animateY(1000);

            lineChart.invalidate();
        } else {
            // Show sample data for demonstration
            setupSampleLineChart();
        }
    }

    private void updateStatistics(PerformanceSummary summary) {
        tvTotalStudents.setText("Total Students: " + summary.total_students);
        tvTotalViews.setText("Total Views: " + summary.total_views);
        tvNotesViewed.setText("Notes Viewed: " + summary.total_notes_viewed);
        tvAvgPerformance.setText("Avg Daily Views: " + String.format("%.1f", summary.avg_daily_views));
    }

    private void setupSampleStudentChart() {
        // Create sample student data for demonstration
        List<Entry> sampleStudentEntries = new ArrayList<>();
        List<String> sampleStudentNames = new ArrayList<>();

        sampleStudentEntries.add(new Entry(0, 45));
        sampleStudentEntries.add(new Entry(1, 38));
        sampleStudentEntries.add(new Entry(2, 42));
        sampleStudentEntries.add(new Entry(3, 35));
        sampleStudentEntries.add(new Entry(4, 28));

        sampleStudentNames.add("John Doe");
        sampleStudentNames.add("Jane Smith");
        sampleStudentNames.add("Mike Johnson");
        sampleStudentNames.add("Sarah Wilson");
        sampleStudentNames.add("Alex Brown");

        LineDataSet studentDataSet = new LineDataSet(sampleStudentEntries, "Sample Top Students");

        // Enhanced line chart styling for students
        studentDataSet.setColor(Color.BLACK);
        studentDataSet.setCircleColor(Color.BLACK);
        studentDataSet.setLineWidth(2f);
        studentDataSet.setCircleRadius(3f);
        studentDataSet.setValueTextSize(12f);
        studentDataSet.setDrawValues(true);
        studentDataSet.setDrawCircles(true);
        studentDataSet.setDrawFilled(false);
        studentDataSet.setValueTextColor(android.R.color.black);
        studentDataSet.setHighLightColor(android.R.color.holo_orange_light);
        studentDataSet.setHighlightLineWidth(2f);

        LineData studentLineData = new LineData(studentDataSet);
        studentChart.setData(studentLineData);

        // Configure the chart
        studentChart.getDescription().setText("Sample Top Students Performance (Demo Data)");
        studentChart.getDescription().setTextSize(14f);
        studentChart.getDescription().setTextColor(android.R.color.black);

        // Enable touch gestures
        studentChart.setTouchEnabled(true);
        studentChart.setDragEnabled(true);
        studentChart.setScaleEnabled(true);
        studentChart.setPinchZoom(true);

        // Configure axes
        studentChart.getXAxis().setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        studentChart.getXAxis().setGranularity(1f);
        studentChart.getXAxis().setDrawGridLines(true);
        studentChart.getXAxis().setGridColor(android.R.color.darker_gray);
        studentChart.getXAxis().setValueFormatter(new com.github.mikephil.charting.formatter.IndexAxisValueFormatter(sampleStudentNames));

        studentChart.getAxisLeft().setGranularity(1f);
        studentChart.getAxisLeft().setDrawGridLines(true);
        studentChart.getAxisLeft().setGridColor(android.R.color.darker_gray);
        studentChart.getAxisLeft().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return (int)value + " views";
            }
        });

        // Hide right axis
        studentChart.getAxisRight().setEnabled(false);

        // Add legend
        studentChart.getLegend().setEnabled(true);
        studentChart.getLegend().setTextSize(12f);

        // Add animation
        studentChart.animateX(1000);
        studentChart.animateY(1000);

        studentChart.invalidate();
    }

    private void setupSampleLineChart() {
        // Create sample data for demonstration
        List<Entry> sampleEntries = new ArrayList<>();
        sampleEntries.add(new Entry(0, 15));
        sampleEntries.add(new Entry(1, 22));
        sampleEntries.add(new Entry(2, 18));
        sampleEntries.add(new Entry(3, 35));
        sampleEntries.add(new Entry(4, 28));
        sampleEntries.add(new Entry(5, 42));
        sampleEntries.add(new Entry(6, 38));

        LineDataSet lineDataSet = new LineDataSet(sampleEntries, "Sample Views Trend");

        // Enhanced line chart styling
        lineDataSet.setColor(Color.BLACK);
        lineDataSet.setCircleColor(Color.BLACK);
        lineDataSet.setLineWidth(2f);
        lineDataSet.setCircleRadius(3f);
        lineDataSet.setValueTextSize(12f);
        lineDataSet.setDrawValues(true);
        lineDataSet.setDrawCircles(true);
        lineDataSet.setDrawFilled(false);
        lineDataSet.setValueTextColor(android.R.color.black);
        lineDataSet.setHighLightColor(android.R.color.holo_orange_light);
        lineDataSet.setHighlightLineWidth(2f);

        LineData lineData = new LineData(lineDataSet);
        lineChart.setData(lineData);

        // Enhanced chart configuration
        lineChart.getDescription().setText("Sample Views Trend (Demo Data)");
        lineChart.getDescription().setTextSize(14f);
        lineChart.getDescription().setTextColor(android.R.color.black);

        // Enable touch gestures
        lineChart.setTouchEnabled(true);
        lineChart.setDragEnabled(true);
        lineChart.setScaleEnabled(true);
        lineChart.setPinchZoom(true);

        // Configure axes
        lineChart.getXAxis().setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        lineChart.getXAxis().setGranularity(1f);
        lineChart.getXAxis().setDrawGridLines(true);
        lineChart.getXAxis().setGridColor(android.R.color.darker_gray);

        lineChart.getAxisLeft().setGranularity(1f);
        lineChart.getAxisLeft().setDrawGridLines(true);
        lineChart.getAxisLeft().setGridColor(android.R.color.darker_gray);
        lineChart.getAxisLeft().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return (int)value + " views";
            }
        });

        // Hide right axis
        lineChart.getAxisRight().setEnabled(false);

        // Add legend
        lineChart.getLegend().setEnabled(true);
        lineChart.getLegend().setTextSize(12f);

        // Add animation
        lineChart.animateX(1000);
        lineChart.animateY(1000);

        lineChart.invalidate();
    }

    private void loadQuizMarksData() {
        String token = sessionManager.getToken();
        if (token == null) {
            android.util.Log.w("PerformanceActivity", "No token available for quiz marks");
            setupEmptyQuizMarksChart();
            return;
        }

        android.util.Log.d("PerformanceActivity", "Loading quiz marks data...");
        api.getPerformanceSummary().enqueue(new Callback<PerformanceSummaryResponse>() {
            @Override
            public void onResponse(Call<PerformanceSummaryResponse> call, Response<PerformanceSummaryResponse> response) {
                android.util.Log.d("PerformanceActivity", "Quiz marks API response received - code: " + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    PerformanceSummaryResponse data = response.body();
                    android.util.Log.d("PerformanceActivity", "Quiz marks response - ok: " + data.ok + ", data size: " + (data.data != null ? data.data.size() : 0) + ", count: " + data.count + ", avg: " + data.avg);

                    if (data.ok && data.data != null) {
                        if (!data.data.isEmpty()) {
                            android.util.Log.d("PerformanceActivity", "Setting up quiz marks chart with " + data.data.size() + " data points");
                            setupQuizMarksChart(data.data);
                        } else {
                            android.util.Log.w("PerformanceActivity", "Quiz data is empty - count: " + data.count);
                            setupEmptyQuizMarksChart();
                        }
                    } else {
                        android.util.Log.w("PerformanceActivity", "Quiz data not ok - error: " + (data.error != null ? data.error : "none"));
                        setupEmptyQuizMarksChart();
                    }
                } else {
                    android.util.Log.e("PerformanceActivity", "Quiz marks API call failed - response code: " + response.code());
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            android.util.Log.e("PerformanceActivity", "Error body: " + errorBody);
                        }
                    } catch (Exception e) {
                        android.util.Log.e("PerformanceActivity", "Error reading error body", e);
                    }
                    if (response.body() != null && response.body().error != null) {
                        android.util.Log.e("PerformanceActivity", "Error: " + response.body().error);
                    }
                    setupEmptyQuizMarksChart();
                }
            }

            @Override
            public void onFailure(Call<PerformanceSummaryResponse> call, Throwable t) {
                android.util.Log.e("PerformanceActivity", "Quiz marks API call failure", t);
                Toast.makeText(PerformanceActivity.this, "Failed to load quiz marks: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                setupEmptyQuizMarksChart();
            }
        });
    }

    private void setupQuizMarksChart(List<PerformanceData> quizData) {
        // Sort by timestamp to show chronological order
        java.util.Collections.sort(quizData, (a, b) -> Long.compare(a.timestamp, b.timestamp));

        // Create entries for each quiz attempt with student name and marks
        List<Entry> quizEntries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        for (int i = 0; i < quizData.size(); i++) {
            PerformanceData data = quizData.get(i);
            String studentName = data.student_name != null ? data.student_name : "Unknown";

            quizEntries.add(new Entry(i, data.score));
            // Show only student name
            labels.add(studentName);
        }

        LineDataSet quizDataSet = new LineDataSet(quizEntries, "Quiz Marks");

        // Styling for quiz marks chart - same as first graph
        quizDataSet.setColor(Color.BLACK);
        quizDataSet.setCircleColor(Color.BLACK);
        quizDataSet.setLineWidth(2f);
        quizDataSet.setCircleRadius(3f);
        quizDataSet.setValueTextSize(12f);
        quizDataSet.setDrawValues(true);
        quizDataSet.setDrawCircles(true);
        quizDataSet.setDrawFilled(false);
        quizDataSet.setValueTextColor(android.R.color.black);
        quizDataSet.setHighLightColor(android.R.color.holo_orange_light);
        quizDataSet.setHighlightLineWidth(2f);

        LineData quizLineData = new LineData(quizDataSet);
        quizMarksChart.setData(quizLineData);

        // Configure the chart
        quizMarksChart.getDescription().setText("All Students Quiz Marks");
        quizMarksChart.getDescription().setTextSize(14f);
        quizMarksChart.getDescription().setTextColor(android.R.color.black);

        // Enable touch gestures
        quizMarksChart.setTouchEnabled(true);
        quizMarksChart.setDragEnabled(true);
        quizMarksChart.setScaleEnabled(true);
        quizMarksChart.setPinchZoom(true);

        // Configure axes
        quizMarksChart.getXAxis().setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        quizMarksChart.getXAxis().setGranularity(1f);
        quizMarksChart.getXAxis().setDrawGridLines(true);
        quizMarksChart.getXAxis().setGridColor(android.R.color.darker_gray);
        quizMarksChart.getXAxis().setLabelRotationAngle(-45f); // Rotate labels for better readability
        if (!labels.isEmpty()) {
            quizMarksChart.getXAxis().setValueFormatter(new com.github.mikephil.charting.formatter.IndexAxisValueFormatter(labels));
        }

        quizMarksChart.getAxisLeft().setGranularity(1f);
        quizMarksChart.getAxisLeft().setDrawGridLines(true);
        quizMarksChart.getAxisLeft().setGridColor(android.R.color.darker_gray);
        quizMarksChart.getAxisLeft().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return (int)value + " marks";
            }
        });

        // Hide right axis
        quizMarksChart.getAxisRight().setEnabled(false);

        // Add legend
        quizMarksChart.getLegend().setEnabled(true);
        quizMarksChart.getLegend().setTextSize(12f);

        // Add animation
        quizMarksChart.animateX(1000);
        quizMarksChart.animateY(1000);

        quizMarksChart.invalidate();
    }

    private void setupEmptyQuizMarksChart() {
        // Create empty chart with placeholder message
        quizMarksChart.clear();
        quizMarksChart.setNoDataText("No quiz marks data available");
        quizMarksChart.setNoDataTextColor(Color.GRAY);
        quizMarksChart.getDescription().setText("All Students Quiz Marks");
        quizMarksChart.getDescription().setTextSize(14f);
        quizMarksChart.getDescription().setTextColor(Color.BLACK);

        // Configure axes even when empty
        quizMarksChart.getXAxis().setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        quizMarksChart.getAxisLeft().setEnabled(true);
        quizMarksChart.getAxisRight().setEnabled(false);

        quizMarksChart.invalidate();
    }

    private void showDefaultValues() {
        tvTotalStudents.setText("Total Students: 0");
        tvTotalViews.setText("Total Views: 0");
        tvNotesViewed.setText("Notes Viewed: 0");
        tvAvgPerformance.setText("Avg Daily Views: 0.0");

        // Show empty charts
        setupCharts(new ArrayList<>(), new ArrayList<>());
    }
}