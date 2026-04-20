package com.rtes.learnsphere;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // If user already logged in, skip Get Started and go to their dashboard
        SessionManager sessionManager = new SessionManager(getApplicationContext());
        String token = sessionManager.getToken();
        String role = sessionManager.getRole();
        if (token != null && !token.isEmpty() && role != null && !role.isEmpty()) {
            Intent intent;
            if ("Admin".equals(role)) {
                intent = new Intent(MainActivity.this, AdminActivity.class);
            } else if ("Teacher".equals(role)) {
                intent = new Intent(MainActivity.this, TeacherActivity.class);
            } else if ("Student".equals(role)) {
                intent = new Intent(MainActivity.this, StudentActivity.class);
            } else {
                intent = new Intent(MainActivity.this, LoginActivity.class);
            }
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        Button btnLogin = findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });
    }
}
