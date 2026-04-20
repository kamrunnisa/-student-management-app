package com.rtes.learnsphere;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuizListActivity extends AppCompatActivity {

    private ListView listView;
    private ArrayAdapter<String> adapter;
    private List<String> quizTitles;
    private List<QuizItem> quizList;
    private ApiService api;
    private SessionManager sessionManager;
    private TextView tvSemesterFilter;
    private Button btnCreateQuiz;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_list);

        api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);
        sessionManager = new SessionManager(this);

        listView = findViewById(R.id.listViewQuizzes);
        tvSemesterFilter = findViewById(R.id.tvSemesterFilter);
        btnCreateQuiz = findViewById(R.id.btnCreateQuiz);
        quizTitles = new ArrayList<>();
        quizList = new ArrayList<>();

        // Show current semester filter
        String semester = sessionManager.getSemester();
        String department = sessionManager.getDepartment();
        if (semester != null && department != null) {
            tvSemesterFilter.setText("Showing quizzes for Semester " + semester + " - " + department);
        } else {
            tvSemesterFilter.setText("Showing all available quizzes");
        }

        // Show/hide Create Quiz button based on user role
        String userRole = sessionManager.getRole();
        if ("Teacher".equals(userRole) || "Admin".equals(userRole)) {
            btnCreateQuiz.setVisibility(View.VISIBLE);
            btnCreateQuiz.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(QuizListActivity.this, CreateQuizActivity.class);
                    startActivity(intent);
                }
            });
        } else {
            btnCreateQuiz.setVisibility(View.GONE);
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, quizTitles);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < quizList.size()) {
                    QuizItem selectedQuiz = quizList.get(position);
                    startQuiz(selectedQuiz);
                }
            }
        });

        loadQuizzes();
    }

    private void loadQuizzes() {
        Toast.makeText(this, "Loading quizzes...", Toast.LENGTH_SHORT).show();

        api.listQuizzes().enqueue(new Callback<QuizListResponse>() {
            @Override
            public void onResponse(Call<QuizListResponse> call, Response<QuizListResponse> response) {
                QuizListResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok && res.quizzes != null) {
                    quizTitles.clear();
                    quizList.clear();

                    // Group quizzes by semester
                    Map<String, List<QuizItem>> semesterGroups = new HashMap<>();

                    for (QuizItem quiz : res.quizzes) {
                        String semesterKey = quiz.semester + " - " + quiz.department;
                        if (!semesterGroups.containsKey(semesterKey)) {
                            semesterGroups.put(semesterKey, new ArrayList<>());
                        }
                        semesterGroups.get(semesterKey).add(quiz);
                    }

                    // Add semester headers and quizzes
                    for (Map.Entry<String, List<QuizItem>> entry : semesterGroups.entrySet()) {
                        String semesterKey = entry.getKey();
                        List<QuizItem> quizzes = entry.getValue();

                        // Add semester header
                        quizTitles.add("📚 " + semesterKey);
                        quizList.add(null); // null for header

                        // Add quizzes for this semester
                        for (QuizItem quiz : quizzes) {
                            quizTitles.add("  📝 " + quiz.title);
                            quizList.add(quiz);
                        }
                    }

                    adapter.notifyDataSetChanged();
                    Toast.makeText(QuizListActivity.this, "Found " + res.quizzes.size() + " quizzes", Toast.LENGTH_SHORT).show();
                } else {
                    String errorMsg = "Failed to load quizzes";
                    if (res != null && res.error != null) {
                        errorMsg += ": " + res.error;
                    }
                    Toast.makeText(QuizListActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<QuizListResponse> call, Throwable t) {
                Toast.makeText(QuizListActivity.this, "Connection failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startQuiz(QuizItem quiz) {
        Intent intent = new Intent(this, QuizAttemptActivity.class);
        intent.putExtra("quiz_id", quiz.id);
        intent.putExtra("quiz_title", quiz.title);
        intent.putExtra("quiz_questions", new ArrayList<>(quiz.questions));
        startActivity(intent);
    }
}