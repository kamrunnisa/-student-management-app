package com.rtes.learnsphere;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UpdateAttendanceActivity extends AppCompatActivity {

    private EditText etStudentId, etTotal, etPresent, etAbsent, etPercentage, etSemester, etDepartment;
    private Button btnSave;
    private ApiService api;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_attendance);

        api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);
        sessionManager = new SessionManager(this);

        etStudentId = findViewById(R.id.etStudentId);
        etTotal = findViewById(R.id.etTotalDays);
        etPresent = findViewById(R.id.etPresentDays);
        etAbsent = findViewById(R.id.etAbsentDays);
        etPercentage = findViewById(R.id.etPercentage);
        etSemester = findViewById(R.id.etSemester);
        etDepartment = findViewById(R.id.etDepartment);
        btnSave = findViewById(R.id.btnSaveAttendance);

        // Pre-fill semester and department from session
        if (sessionManager.getSemester() != null) {
            etSemester.setText(sessionManager.getSemester());
        }
        if (sessionManager.getDepartment() != null) {
            etDepartment.setText(sessionManager.getDepartment());
        }

        // Add text change listeners for automatic percentage calculation
        etTotal.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) { calculatePercentage(); }
        });

        etPresent.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) { calculatePercentage(); }
        });

        etAbsent.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) { calculatePercentage(); }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { save(); }
        });
    }

    private void save() {
        String studentId = etStudentId.getText().toString().trim();
        String totalStr = etTotal.getText().toString().trim();
        String presentStr = etPresent.getText().toString().trim();
        String absentStr = etAbsent.getText().toString().trim();
        String percStr = etPercentage.getText().toString().trim();
        String semester = etSemester.getText().toString().trim();
        String department = etDepartment.getText().toString().trim();

        if (TextUtils.isEmpty(studentId) || TextUtils.isEmpty(totalStr) || TextUtils.isEmpty(presentStr) || TextUtils.isEmpty(absentStr) || TextUtils.isEmpty(percStr) || TextUtils.isEmpty(semester) || TextUtils.isEmpty(department)) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        AttendanceRequest body = new AttendanceRequest();
        body.studentId = studentId;
        body.totalDays = Integer.parseInt(totalStr);
        body.presentDays = Integer.parseInt(presentStr);
        body.absentDays = Integer.parseInt(absentStr);
        body.percentage = Float.parseFloat(percStr);
        body.lastUpdated = System.currentTimeMillis();
        body.semester = semester;
        body.department = department;

        api.saveAttendance(body).enqueue(new Callback<SimpleResponse>() {
            @Override public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                SimpleResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok) {
                    Toast.makeText(UpdateAttendanceActivity.this, "Saved", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(UpdateAttendanceActivity.this, "Failed", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<SimpleResponse> call, Throwable t) {
                Toast.makeText(UpdateAttendanceActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void calculatePercentage() {
        try {
            String totalStr = etTotal.getText().toString().trim();
            String presentStr = etPresent.getText().toString().trim();
            String absentStr = etAbsent.getText().toString().trim();

            if (!TextUtils.isEmpty(totalStr) && !TextUtils.isEmpty(presentStr) && !TextUtils.isEmpty(absentStr)) {
                int total = Integer.parseInt(totalStr);
                int present = Integer.parseInt(presentStr);
                int absent = Integer.parseInt(absentStr);

                // Validate that present + absent = total
                if (present + absent == total && total > 0) {
                    float percentage = (float) present / total * 100;
                    etPercentage.setText(String.format("%.1f", percentage));
                } else if (total > 0) {
                    // Calculate based on present days only
                    float percentage = (float) present / total * 100;
                    etPercentage.setText(String.format("%.1f", percentage));
                }
            }
        } catch (NumberFormatException e) {
            // Invalid number format, don't calculate
        }
    }
}