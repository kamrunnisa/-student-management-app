package com.rtes.learnsphere;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class StudentActivity extends AppCompatActivity {

    private Button btnViewAttendance, btnViewNotes, btnViewPerformance, btnAttemptQuiz, btnAnnouncements, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student);

        btnViewAttendance = findViewById(R.id.btnViewAttendance);
        btnViewNotes = findViewById(R.id.btnViewNotes);
        btnViewPerformance = findViewById(R.id.btnViewPerformance);
        btnAttemptQuiz = findViewById(R.id.btnAttemptQuiz);
        btnAnnouncements = findViewById(R.id.btnAnnouncements);
        btnLogout = findViewById(R.id.btnLogout);

        btnViewAttendance.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // TODO: Implement attendance viewing
                Intent intent = new Intent(StudentActivity.this, AttendanceActivity.class);
                startActivity(intent);
            }
        });

        btnViewNotes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StudentActivity.this, NotesActivity.class);
                startActivity(intent);
            }
        });

        btnViewPerformance.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StudentActivity.this, StudentPerformanceActivity.class);
                startActivity(intent);
            }
        });

        btnAttemptQuiz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StudentActivity.this, QuizListActivity.class);
                startActivity(intent);
            }
        });

        btnAnnouncements.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent intent = new Intent(StudentActivity.this, AnnouncementsListActivity.class);
                startActivity(intent);
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StudentActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }
}
