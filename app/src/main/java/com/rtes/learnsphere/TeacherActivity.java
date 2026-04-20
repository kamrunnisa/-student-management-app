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

public class TeacherActivity extends AppCompatActivity {

    private Button btnAddStudent, btnUploadNotes, btnConductQuiz, btnViewPerformance, btnStudentPerformance, btnAnnouncements, btnUpdateAttendance, btnLogout;
    private TextView tvStudentCount, tvNotesCount;
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher);

        api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);

        btnAddStudent = findViewById(R.id.btnAddStudent);
        btnUploadNotes = findViewById(R.id.btnUploadNotes);
        btnConductQuiz = findViewById(R.id.btnConductQuiz);
        btnViewPerformance = findViewById(R.id.btnViewPerformance);
        btnStudentPerformance = findViewById(R.id.btnStudentPerformance);
        btnAnnouncements = findViewById(R.id.btnAnnouncements);
        btnUpdateAttendance = findViewById(R.id.btnUpdateAttendance);
        btnLogout = findViewById(R.id.btnLogout);

        // Load dashboard data
        loadDashboardData();

        btnAddStudent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TeacherActivity.this, AddStudentActivity.class);
                startActivity(intent);
            }
        });

        btnUploadNotes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TeacherActivity.this, UploadNotesActivity.class);
                startActivity(intent);
            }
        });

        btnConductQuiz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TeacherActivity.this, QuizListActivity.class);
                startActivity(intent);
            }
        });

        btnViewPerformance.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TeacherActivity.this, PerformanceActivity.class);
                startActivity(intent);
            }
        });

        btnStudentPerformance.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TeacherActivity.this, TeacherStudentPerformanceActivity.class);
                startActivity(intent);
            }
        });

        btnAnnouncements.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent intent = new Intent(TeacherActivity.this, AnnouncementsListActivity.class);
                startActivity(intent);
            }
        });

        btnUpdateAttendance.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent intent = new Intent(TeacherActivity.this, UpdateAttendanceActivity.class);
                startActivity(intent);
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TeacherActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    private void loadDashboardData() {
        // Load notes count
        api.listNotes().enqueue(new Callback<NotesListResponse>() {
            @Override
            public void onResponse(Call<NotesListResponse> call, Response<NotesListResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().ok) {
                    int notesCount = response.body().notes != null ? response.body().notes.size() : 0;
                    // Update notes count in UI if needed
                    Toast.makeText(TeacherActivity.this, "Dashboard loaded - " + notesCount + " notes available", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<NotesListResponse> call, Throwable t) {
                Toast.makeText(TeacherActivity.this, "Failed to load dashboard data", Toast.LENGTH_SHORT).show();
            }
        });
    }
}