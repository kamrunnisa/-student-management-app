package com.rtes.learnsphere;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminActivity extends AppCompatActivity {

    private Button btnAddTeacher, btnAnnouncements, btnViewStudents, btnViewTeachers, btnLogout;
    private TextView tvTeacherCount, tvStudentCount;
    private ApiService api;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        sessionManager = new SessionManager(this);
        api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);

        btnAddTeacher = findViewById(R.id.btnAddTeacher);
        btnAnnouncements = findViewById(R.id.btnAnnouncements);
        btnViewStudents = findViewById(R.id.btnViewStudents);
        btnViewTeachers = findViewById(R.id.btnViewTeachers);
        btnLogout = findViewById(R.id.btnLogout);
        tvTeacherCount = findViewById(R.id.tvTeacherCount);
        tvStudentCount = findViewById(R.id.tvStudentCount);

        loadStats();

        btnAddTeacher.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, AddTeacherActivity.class);
                startActivity(intent);
            }
        });

        btnAnnouncements.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, AnnouncementActivity.class);
                startActivity(intent);
                Intent listIntent = new Intent(AdminActivity.this, AnnouncementsListActivity.class);
                startActivity(listIntent);
            }
        });

        btnViewStudents.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, StudentsListActivity.class);
                startActivity(intent);
            }
        });

        btnViewTeachers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, TeachersListActivity.class);
                startActivity(intent);
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    private void loadStats() {
        String token = sessionManager.getToken();
        if (token == null) {
            return;
        }

        api.getAdminStats().enqueue(new Callback<AdminStatsResponse>() {
            @Override
            public void onResponse(Call<AdminStatsResponse> call, Response<AdminStatsResponse> response) {
                AdminStatsResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok) {
                    tvTeacherCount.setText(String.valueOf(res.teacher_count));
                    tvStudentCount.setText(String.valueOf(res.student_count));
                } else {
                    // Keep default 0 if failed
                }
            }

            @Override
            public void onFailure(Call<AdminStatsResponse> call, Throwable t) {
                // Keep default 0 if failed
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh stats when returning to dashboard
        loadStats();
    }
}