package com.rtes.learnsphere;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentsListActivity extends AppCompatActivity {

    private ListView listView;
    private ArrayAdapter<String> adapter;
    private List<String> items;
    private ApiService api;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_students_list);

        sessionManager = new SessionManager(this);
        api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);
        listView = findViewById(R.id.listViewStudents);
        items = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        listView.setAdapter(adapter);

        loadStudents();
    }

    private void loadStudents() {
        String token = sessionManager.getToken();
        if (token == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        api.listStudents().enqueue(new Callback<StudentsListResponse>() {
            @Override
            public void onResponse(Call<StudentsListResponse> call, Response<StudentsListResponse> response) {
                StudentsListResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok && res.students != null) {
                    items.clear();
                    for (StudentItem s : res.students) {
                        String info = "Name: " + s.name + "\n" +
                                "Email: " + s.email + "\n" +
                                "Roll No: " + (s.roll_no != null ? s.roll_no : "N/A") + "\n" +
                                "Class: " + (s.student_class != null ? s.student_class : "N/A") + "\n" +
                                "Semester: " + (s.semester != null ? s.semester : "N/A") + "\n" +
                                "Department: " + (s.department != null ? s.department : "N/A");
                        items.add(info);
                    }
                    adapter.notifyDataSetChanged();
                    if (items.isEmpty()) {
                        Toast.makeText(StudentsListActivity.this, "No students found", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(StudentsListActivity.this, "Loaded " + items.size() + " students", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Failed to load students";
                    if (res != null && res.error != null) {
                        errorMsg += ": " + res.error;
                    }
                    Toast.makeText(StudentsListActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<StudentsListResponse> call, Throwable t) {
                Toast.makeText(StudentsListActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}