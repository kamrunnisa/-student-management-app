package com.rtes.learnsphere;

import android.os.Bundle;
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
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentPerformanceActivity extends AppCompatActivity {

    private LineChart lineChart, pdfViewChart;
    private TextView tvOverallScore, tvQuizCount;
    private ApiService api;
    private String studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_performance);

        api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);
        studentId = new SessionManager(getApplicationContext()).getUid();

        lineChart = findViewById(R.id.lineChart);
        pdfViewChart = findViewById(R.id.pdfViewChart);
        tvOverallScore = findViewById(R.id.tvOverallScore);
        tvQuizCount = findViewById(R.id.tvQuizCount);

        if (studentId == null || studentId.isEmpty()) {
            Toast.makeText(this, "Missing student session. Please login again.", Toast.LENGTH_SHORT).show();
            tvOverallScore.setText("No data");
            tvQuizCount.setText("Quizzes Attempted: 0");
            return;
        }

        loadStudentPerformance();
        loadPdfViewData();
    }

    private void loadStudentPerformance() {
        SessionManager sm = new SessionManager(getApplicationContext());
        String token = sm.getToken();
        String role = sm.getRole();
        // For students, let backend infer id from token to avoid mismatches
        String idParam = ("Student".equals(role) ? null : studentId);
        api.listQuizResults(idParam, token).enqueue(new Callback<QuizResultsResponse>() {
            @Override public void onResponse(Call<QuizResultsResponse> call, Response<QuizResultsResponse> response) {
                QuizResultsResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok && res.results != null) {
                    List<Entry> entries = new ArrayList<>();
                    int totalScore = 0;
                    int quizCount = 0;

                    for (QuizResultItem item : res.results) {
                        int percent;
                        if (item.total_questions > 0) {
                            percent = Math.round((item.score * 100f) / item.total_questions);
                        } else {
                            // Fallback: assume score is already a percent
                            percent = item.score;
                        }
                        entries.add(new Entry(quizCount, percent));
                        totalScore += percent;
                        quizCount++;
                    }

                    if (quizCount > 0) {
                        setupChart(entries);
                        int averageScore = totalScore / quizCount;
                        tvOverallScore.setText("Overall Score: " + averageScore + "%");
                        tvQuizCount.setText("Quizzes Attempted: " + quizCount);
                    } else {
                        // No results yet – show zeros and clear chart with a friendly message
                        tvOverallScore.setText("Overall Score: 0%");
                        tvQuizCount.setText("Quizzes Attempted: 0");
                        lineChart.clear();
                        lineChart.setNoDataText("No quiz attempts yet");
                        lineChart.invalidate();
                    }
                } else {
                    String errorMsg = "Failed to load quiz results";
                    try {
                        if (response.errorBody() != null) {
                            String raw = response.errorBody().string();
                            errorMsg += ": " + raw;
                        } else if (res != null && res.error != null) {
                            errorMsg += ": " + res.error;
                        }
                    } catch (Exception ignored) {}
                    Toast.makeText(StudentPerformanceActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    // Show zeros and clear chart so UI isn't empty
                    tvOverallScore.setText("Overall Score: 0%");
                    tvQuizCount.setText("Quizzes Attempted: 0");
                    lineChart.clear();
                    lineChart.setNoDataText("No chart available");
                    lineChart.invalidate();
                }
            }

            @Override public void onFailure(Call<QuizResultsResponse> call, Throwable t) {
                Toast.makeText(StudentPerformanceActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                // Graceful fallback
                tvOverallScore.setText("Overall Score: 0%");
                tvQuizCount.setText("Quizzes Attempted: 0");
                lineChart.clear();
                lineChart.setNoDataText("No chart available");
                lineChart.invalidate();
            }
        });
    }

    private void setupChart(List<Entry> entries) {
        // Create dataset
        LineDataSet dataSet = new LineDataSet(entries, "Quiz Performance");

        // Customize line appearance
        dataSet.setColor(android.R.color.holo_blue_bright);
        dataSet.setCircleColor(android.R.color.holo_blue_bright);
        dataSet.setLineWidth(3f);
        dataSet.setCircleRadius(6f);
        dataSet.setValueTextSize(12f);
        dataSet.setDrawValues(true);
        dataSet.setDrawCircles(true);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(android.R.color.holo_blue_bright);
        dataSet.setFillAlpha(50);

        // Create line data
        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);

        // Customize chart appearance
        lineChart.getDescription().setText("Your Performance Trend");
        lineChart.getDescription().setTextSize(14f);
        lineChart.getDescription().setTextColor(android.R.color.black);

        // Enable touch gestures
        lineChart.setTouchEnabled(true);
        lineChart.setDragEnabled(true);
        lineChart.setScaleEnabled(true);
        lineChart.setPinchZoom(true);

        // Set axis labels
        lineChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return "Quiz " + (int)(value + 1);
            }
        });

        lineChart.getAxisLeft().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return (int)value + "%";
            }
        });

        // Set Y-axis range
        lineChart.getAxisLeft().setAxisMinimum(0f);
        lineChart.getAxisLeft().setAxisMaximum(100f);

        // Customize X-axis
        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(entries.size());

        // Customize Y-axis
        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setGranularity(10f);
        leftAxis.setLabelCount(11);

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
    }

    private void loadPdfViewData() {
        api.getPdfViews(studentId).enqueue(new Callback<PdfViewsResponse>() {
            @Override
            public void onResponse(Call<PdfViewsResponse> call, Response<PdfViewsResponse> response) {
                PdfViewsResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok && res.chart_data != null) {
                    List<Entry> pdfViewEntries = new ArrayList<>();

                    for (ChartDataPoint point : res.chart_data) {
                        pdfViewEntries.add(new Entry(point.x, point.y));
                    }

                    setupPdfViewChart(pdfViewEntries);
                } else {
                    // Fallback to sample data if API fails
                    List<Entry> pdfViewEntries = new ArrayList<>();
                    pdfViewEntries.add(new Entry(0, 3)); // Day 1: 3 PDF views
                    pdfViewEntries.add(new Entry(1, 5)); // Day 2: 5 PDF views
                    pdfViewEntries.add(new Entry(2, 2)); // Day 3: 2 PDF views
                    pdfViewEntries.add(new Entry(3, 7)); // Day 4: 7 PDF views
                    pdfViewEntries.add(new Entry(4, 4)); // Day 5: 4 PDF views
                    pdfViewEntries.add(new Entry(5, 6)); // Day 6: 6 PDF views
                    pdfViewEntries.add(new Entry(6, 8)); // Day 7: 8 PDF views

                    setupPdfViewChart(pdfViewEntries);
                }
            }

            @Override
            public void onFailure(Call<PdfViewsResponse> call, Throwable t) {
                // Fallback to sample data if network fails
                List<Entry> pdfViewEntries = new ArrayList<>();
                pdfViewEntries.add(new Entry(0, 3)); // Day 1: 3 PDF views
                pdfViewEntries.add(new Entry(1, 5)); // Day 2: 5 PDF views
                pdfViewEntries.add(new Entry(2, 2)); // Day 3: 2 PDF views
                pdfViewEntries.add(new Entry(3, 7)); // Day 4: 7 PDF views
                pdfViewEntries.add(new Entry(4, 4)); // Day 5: 4 PDF views
                pdfViewEntries.add(new Entry(5, 6)); // Day 6: 6 PDF views
                pdfViewEntries.add(new Entry(6, 8)); // Day 7: 8 PDF views

                setupPdfViewChart(pdfViewEntries);
            }
        });
    }

    private void setupPdfViewChart(List<Entry> entries) {
        // Create dataset
        LineDataSet dataSet = new LineDataSet(entries, "PDF Views");

        // Customize line appearance
        dataSet.setColor(android.R.color.holo_green_dark);
        dataSet.setCircleColor(android.R.color.holo_green_dark);
        dataSet.setLineWidth(3f);
        dataSet.setCircleRadius(6f);
        dataSet.setValueTextSize(12f);
        dataSet.setDrawValues(true);
        dataSet.setDrawCircles(true);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(android.R.color.holo_green_dark);
        dataSet.setFillAlpha(50);

        // Create line data
        LineData lineData = new LineData(dataSet);
        pdfViewChart.setData(lineData);

        // Customize chart appearance
        pdfViewChart.getDescription().setText("PDF View Activity (Last 7 Days)");
        pdfViewChart.getDescription().setTextSize(14f);
        pdfViewChart.getDescription().setTextColor(android.R.color.black);

        // Enable touch gestures
        pdfViewChart.setTouchEnabled(true);
        pdfViewChart.setDragEnabled(true);
        pdfViewChart.setScaleEnabled(true);
        pdfViewChart.setPinchZoom(true);

        // Set axis labels
        pdfViewChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return "Day " + (int)(value + 1);
            }
        });

        pdfViewChart.getAxisLeft().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return (int)value + " views";
            }
        });

        // Set Y-axis range
        pdfViewChart.getAxisLeft().setAxisMinimum(0f);
        pdfViewChart.getAxisLeft().setAxisMaximum(10f);

        // Customize X-axis
        XAxis xAxis = pdfViewChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(entries.size());

        // Customize Y-axis
        YAxis leftAxis = pdfViewChart.getAxisLeft();
        leftAxis.setGranularity(1f);
        leftAxis.setLabelCount(11);

        // Hide right axis
        pdfViewChart.getAxisRight().setEnabled(false);

        // Add legend
        pdfViewChart.getLegend().setEnabled(true);
        pdfViewChart.getLegend().setTextSize(12f);

        // Add animation
        pdfViewChart.animateX(1000);
        pdfViewChart.animateY(1000);

        // Refresh chart
        pdfViewChart.invalidate();
    }
}