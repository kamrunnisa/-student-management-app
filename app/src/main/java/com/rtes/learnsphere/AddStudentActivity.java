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

public class AddStudentActivity extends AppCompatActivity {

    private EditText etStudentName, etStudentEmail, etStudentPassword, etStudentRollNo, etStudentClass;
    private AutoCompleteTextView spinnerSemester, spinnerDepartment;
    private Button btnAddStudent;
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);

        etStudentName = findViewById(R.id.etStudentName);
        etStudentEmail = findViewById(R.id.etStudentEmail);
        etStudentPassword = findViewById(R.id.etStudentPassword);
        etStudentRollNo = findViewById(R.id.etStudentRollNo);
        etStudentClass = findViewById(R.id.etStudentClass);
        spinnerSemester = findViewById(R.id.spinnerSemester);
        spinnerDepartment = findViewById(R.id.spinnerDepartment);
        btnAddStudent = findViewById(R.id.btnAddStudent);

        setupSpinners();

        btnAddStudent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addStudent();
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

    private void addStudent() {
        String name = etStudentName.getText().toString().trim();
        String email = etStudentEmail.getText().toString().trim();
        String password = etStudentPassword.getText().toString().trim();
        String rollNo = etStudentRollNo.getText().toString().trim();
        String studentClass = etStudentClass.getText().toString().trim();
        String semester = spinnerSemester.getText().toString().trim();
        String department = spinnerDepartment.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) ||
                TextUtils.isEmpty(password) || TextUtils.isEmpty(rollNo) ||
                TextUtils.isEmpty(studentClass) || TextUtils.isEmpty(semester) ||
                TextUtils.isEmpty(department)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        RegisterStudentRequest body = new RegisterStudentRequest();
        body.name = name;
        body.email = email;
        body.password = password;
        body.rollNo = rollNo;
        body.studentClass = studentClass;
        body.semester = semester;
        body.department = department;
        api.registerStudent(body).enqueue(new Callback<SimpleResponse>() {
            @Override public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                SimpleResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok) {
                    Toast.makeText(AddStudentActivity.this, "Student added successfully", Toast.LENGTH_SHORT).show();
                    clearFields();
                } else {
                    Toast.makeText(AddStudentActivity.this, "Failed to create student", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<SimpleResponse> call, Throwable t) {
                Toast.makeText(AddStudentActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void clearFields() {
        etStudentName.setText("");
        etStudentEmail.setText("");
        etStudentPassword.setText("");
        etStudentRollNo.setText("");
        etStudentClass.setText("");
        spinnerSemester.setText("");
        spinnerDepartment.setText("");
    }
}