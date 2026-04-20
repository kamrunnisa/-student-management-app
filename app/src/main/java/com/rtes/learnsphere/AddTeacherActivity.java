package com.rtes.learnsphere;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.HashMap;
import java.util.Map;

public class AddTeacherActivity extends AppCompatActivity {

    private EditText etTeacherName, etTeacherEmail, etTeacherPassword, etTeacherSubject;
    private AutoCompleteTextView spinnerSemester, spinnerDepartment;
    private Button btnAddTeacher;
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_teacher);

        api = ApiClient.getClient().create(ApiService.class);

        etTeacherName = findViewById(R.id.etTeacherName);
        etTeacherEmail = findViewById(R.id.etTeacherEmail);
        etTeacherPassword = findViewById(R.id.etTeacherPassword);
        etTeacherSubject = findViewById(R.id.etTeacherSubject);
        spinnerSemester = findViewById(R.id.spinnerSemester);
        spinnerDepartment = findViewById(R.id.spinnerDepartment);
        btnAddTeacher = findViewById(R.id.btnAddTeacher);

        setupSpinners();

        btnAddTeacher.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addTeacher();
            }
        });
    }

    private void setupSpinners() {
        // Semester options
        String[] semesters = {"1", "2", "3", "4", "5", "6", "7", "8"};
        ArrayAdapter<String> semesterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, semesters);
        spinnerSemester.setAdapter(semesterAdapter);

        // Department options
        String[] departments = {"CSE", "IT", "ECE", "ME", "CE", "EE"};
        ArrayAdapter<String> departmentAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, departments);
        spinnerDepartment.setAdapter(departmentAdapter);
    }

    private void addTeacher() {
        String name = etTeacherName.getText().toString().trim();
        String email = etTeacherEmail.getText().toString().trim();
        String password = etTeacherPassword.getText().toString().trim();
        String subject = etTeacherSubject.getText().toString().trim();
        String semester = spinnerSemester.getText().toString().trim();
        String department = spinnerDepartment.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) ||
                TextUtils.isEmpty(password) || TextUtils.isEmpty(subject) ||
                TextUtils.isEmpty(semester) || TextUtils.isEmpty(department)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        RegisterTeacherRequest body = new RegisterTeacherRequest();
        body.name = name;
        body.email = email;
        body.password = password;
        body.subject = subject;
        body.semester = semester;
        body.department = department;
        api.registerTeacher(body).enqueue(new Callback<SimpleResponse>() {
            @Override public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                SimpleResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok) {
                    Toast.makeText(AddTeacherActivity.this, "Teacher added successfully", Toast.LENGTH_SHORT).show();
                    clearFields();
                } else {
                    Toast.makeText(AddTeacherActivity.this, "Failed to create teacher", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<SimpleResponse> call, Throwable t) {
                Toast.makeText(AddTeacherActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void clearFields() {
        etTeacherName.setText("");
        etTeacherEmail.setText("");
        etTeacherPassword.setText("");
        etTeacherSubject.setText("");
        spinnerSemester.setText("");
        spinnerDepartment.setText("");
    }
}