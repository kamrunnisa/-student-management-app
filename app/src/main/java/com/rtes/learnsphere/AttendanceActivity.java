package com.rtes.learnsphere;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AttendanceActivity extends AppCompatActivity {

    private TextView tvAttendancePercentage, tvTotalDays, tvPresentDays, tvAbsentDays;
    private ApiService api;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        sessionManager = new SessionManager(this);
        api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);

        tvAttendancePercentage = findViewById(R.id.tvAttendancePercentage);
        tvTotalDays = findViewById(R.id.tvTotalDays);
        tvPresentDays = findViewById(R.id.tvPresentDays);
        tvAbsentDays = findViewById(R.id.tvAbsentDays);

        loadAttendanceData();
    }

    private void loadAttendanceData() {
        String studentId = sessionManager.getUid();
        if (studentId == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }

        api.getAttendance(studentId).enqueue(new Callback<AttendanceGetResponse>() {
            @Override public void onResponse(Call<AttendanceGetResponse> call, Response<AttendanceGetResponse> response) {
                AttendanceGetResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok && res.attendance != null) {
                    AttendanceItem a = res.attendance;
                    tvTotalDays.setText("Total Days: " + a.total_days);
                    tvPresentDays.setText("Present Days: " + a.present_days);
                    tvAbsentDays.setText("Absent Days: " + a.absent_days);
                    tvAttendancePercentage.setText("Attendance: " + String.format("%.1f", a.percentage) + "%");
                } else {
                    Toast.makeText(AttendanceActivity.this, "No attendance data found", Toast.LENGTH_SHORT).show();
                    // Show default values
                    tvTotalDays.setText("Total Days: 0");
                    tvPresentDays.setText("Present Days: 0");
                    tvAbsentDays.setText("Absent Days: 0");
                    tvAttendancePercentage.setText("Attendance: 0.0%");
                }
            }
            @Override public void onFailure(Call<AttendanceGetResponse> call, Throwable t) {
                Toast.makeText(AttendanceActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                // Show default values
                tvTotalDays.setText("Total Days: 0");
                tvPresentDays.setText("Present Days: 0");
                tvAbsentDays.setText("Absent Days: 0");
                tvAttendancePercentage.setText("Attendance: 0.0%");
            }
        });
    }
}