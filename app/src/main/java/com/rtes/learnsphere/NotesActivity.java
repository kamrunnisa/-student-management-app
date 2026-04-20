package com.rtes.learnsphere;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.List;

public class NotesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NotesAdapter adapter;
    private List<Note> notesList;
    private ApiService api;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        sessionManager = new SessionManager(this);
        api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);
        notesList = new ArrayList<>();

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new NotesAdapter(notesList);
        adapter.setApiService(api, sessionManager);
        recyclerView.setAdapter(adapter);

        loadNotes();
    }

    private void loadNotes() {
        String token = sessionManager.getToken();
        if (token == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading message
        Toast.makeText(this, "Loading notes...", Toast.LENGTH_SHORT).show();

        api.listNotes().enqueue(new Callback<NotesListResponse>() {
            @Override public void onResponse(Call<NotesListResponse> call, Response<NotesListResponse> response) {
                NotesListResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok) {
                    notesList.clear();
                    if (res.notes != null && !res.notes.isEmpty()) {
                        for (NoteItem n : res.notes) {
                            String download = (n.id > 0) ? ApiClient.BASE_URL + "notes/download.php?id=" + n.id : n.download_url;
                            // Ensure auth token is included for protected downloads/views
                            String token = sessionManager.getToken();
                            if (download != null && download.startsWith("http") && token != null && !download.contains("token=")) {
                                download += (download.contains("?") ? "&" : "?") + "token=" + token;
                            }
                            // Debug: Log the URL being used
                            android.util.Log.d("NotesActivity", "Note: " + n.title + ", ID: " + n.id + ", URL: " + download);
                            android.util.Log.d("NotesActivity", "BASE_URL: " + ApiClient.BASE_URL);
                            Note note = new Note(n.id, n.title, n.description, n.subject, download);
                            notesList.add(note);
                        }
                        adapter.notifyDataSetChanged();
                        Toast.makeText(NotesActivity.this, "Found " + res.notes.size() + " notes", Toast.LENGTH_SHORT).show();
                    } else {
                        // Show debug info
                        String debugInfo = "No notes found for your semester and department. ";
                        if (res.debug != null) {
                            debugInfo += "User: " + res.debug.user_name + " (" + res.debug.user_role +
                                    "), Semester: " + res.debug.user_semester + ", Department: " + res.debug.user_department;
                        }
                        Toast.makeText(NotesActivity.this, debugInfo, Toast.LENGTH_LONG).show();
                    }
                } else {
                    String errorMsg = "Failed to load notes";
                    if (res != null && res.error != null) {
                        errorMsg += ": " + res.error;
                    }
                    Toast.makeText(NotesActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<NotesListResponse> call, Throwable t) {
                String errorMsg = "Connection failed";
                if (t.getMessage() != null) {
                    if (t.getMessage().contains("jsonReader_set_element")) {
                        errorMsg = "Server response format error. Please try again.";
                    } else if (t.getMessage().contains("timeout")) {
                        errorMsg = "Connection timeout. Please check your network.";
                    } else if (t.getMessage().contains("UnknownHostException")) {
                        errorMsg = "Cannot connect to server. Please check your network settings.";
                    } else {
                        errorMsg = "Connection failed: " + t.getMessage();
                    }
                }
                Toast.makeText(NotesActivity.this, errorMsg, Toast.LENGTH_LONG).show();
            }
        });
    }
}