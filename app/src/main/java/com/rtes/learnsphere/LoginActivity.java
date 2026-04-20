package com.rtes.learnsphere;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private RadioGroup radioGroup;
    private RadioButton radioAdmin, radioTeacher, radioStudent;
    private Button btnLogin;
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        radioGroup = findViewById(R.id.radioGroup);
        radioAdmin = findViewById(R.id.radioAdmin);
        radioTeacher = findViewById(R.id.radioTeacher);
        radioStudent = findViewById(R.id.radioStudent);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String role = getSelectedRole();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        LoginRequest body = new LoginRequest();
        body.email = email;
        body.password = password;
        api.login(body).enqueue(new Callback<LoginResponse>() {
            @Override public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                LoginResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok && res.user != null) {
                    // Save token and basic user info for auth header
                    new SessionManager(getApplicationContext()).saveSession(res.token, res.user.role, res.user.uid);
                    // Always trust server role to avoid mismatches closing the app
                    navigateToRoleActivity(res.user.role);
                } else {
                    String msg = "Login failed";
                    if (res != null && res.error != null && !res.error.isEmpty()) msg = res.error;
                    Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getSelectedRole() {
        int selectedId = radioGroup.getCheckedRadioButtonId();
        if (selectedId == R.id.radioAdmin) return "Admin";
        if (selectedId == R.id.radioTeacher) return "Teacher";
        if (selectedId == R.id.radioStudent) return "Student";
        return "";
    }

    private void navigateToRoleActivity(String role) {
        Intent intent;
        switch (role) {
            case "Admin":
                intent = new Intent(LoginActivity.this, AdminActivity.class);
                break;
            case "Teacher":
                intent = new Intent(LoginActivity.this, TeacherActivity.class);
                break;
            case "Student":
                intent = new Intent(LoginActivity.this, StudentActivity.class);
                break;
            default:
                Toast.makeText(this, "Invalid role", Toast.LENGTH_SHORT).show();
                return;
        }
        startActivity(intent);
        finish();
    }
}
