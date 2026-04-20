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

public class TeachersListActivity extends AppCompatActivity {

    private ListView listView;
    private ArrayAdapter<String> adapter;
    private List<String> items;
    private ApiService api;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teachers_list);

        sessionManager = new SessionManager(this);
        api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);
        listView = findViewById(R.id.listViewTeachers);
        items = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        listView.setAdapter(adapter);

        loadTeachers();
    }

    private void loadTeachers() {
        String token = sessionManager.getToken();
        if (token == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        api.listTeachers().enqueue(new Callback<TeachersListResponse>() {
            @Override
            public void onResponse(Call<TeachersListResponse> call, Response<TeachersListResponse> response) {
                TeachersListResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok && res.teachers != null) {
                    items.clear();
                    for (TeacherItem t : res.teachers) {
                        String info = "Name: " + t.name + "\n" +
                                "Email: " + t.email + "\n" +
                                "Subject: " + (t.subject != null ? t.subject : "N/A") + "\n" +
                                "Semester: " + (t.semester != null ? t.semester : "N/A") + "\n" +
                                "Department: " + (t.department != null ? t.department : "N/A");
                        items.add(info);
                    }
                    adapter.notifyDataSetChanged();
                    if (items.isEmpty()) {
                        Toast.makeText(TeachersListActivity.this, "No teachers found", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(TeachersListActivity.this, "Loaded " + items.size() + " teachers", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Failed to load teachers";
                    if (res != null && res.error != null) {
                        errorMsg += ": " + res.error;
                    }
                    Toast.makeText(TeachersListActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TeachersListResponse> call, Throwable t) {
                Toast.makeText(TeachersListActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}