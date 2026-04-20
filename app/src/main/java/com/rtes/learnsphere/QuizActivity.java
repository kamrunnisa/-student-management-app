package com.rtes.learnsphere;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuizActivity extends AppCompatActivity {

    private TextView tvQuestion;
    private RadioGroup radioGroup;
    private RadioButton radioOption1, radioOption2, radioOption3, radioOption4;
    private Button btnNext, btnSubmit;
    private EditText etQuizTitle;
    private Button btnCreateQuiz;

    private FirebaseFirestore db;
    private int currentQuestion = 0;
    private int score = 0;
    private String[] questions = {
            "What is the capital of India?",
            "Which is the largest planet in our solar system?",
            "What is 2 + 2?",
            "Who wrote 'Romeo and Juliet'?"
    };
    private String[][] options = {
            {"Mumbai", "Delhi", "Kolkata", "Chennai"},
            {"Earth", "Jupiter", "Saturn", "Mars"},
            {"3", "4", "5", "6"},
            {"Charles Dickens", "William Shakespeare", "Mark Twain", "Jane Austen"}
    };
    private int[] correctAnswers = {1, 1, 1, 1}; // 0-based index

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // Initialize all UI elements first
        tvQuestion = findViewById(R.id.tvQuestion);
        radioGroup = findViewById(R.id.radioGroup);
        radioOption1 = findViewById(R.id.radioOption1);
        radioOption2 = findViewById(R.id.radioOption2);
        radioOption3 = findViewById(R.id.radioOption3);
        radioOption4 = findViewById(R.id.radioOption4);
        btnNext = findViewById(R.id.btnNext);
        btnSubmit = findViewById(R.id.btnSubmit);
        etQuizTitle = findViewById(R.id.etQuizTitle);
        btnCreateQuiz = findViewById(R.id.btnCreateQuiz);

        // Set up button click listeners for ALL users
        btnCreateQuiz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(QuizActivity.this, "Button clicked!", Toast.LENGTH_SHORT).show();
                createQuiz();
            }
        });

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAnswer();
                nextQuestion();
            }
        });

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAnswer();
                submitQuiz();
            }
        });

        // Check user role - only students can attempt quizzes
        SessionManager sessionManager = new SessionManager(this);
        String userRole = sessionManager.getRole();

        if ("Teacher".equals(userRole) || "Admin".equals(userRole)) {
            // Teachers and Admins can only create quizzes, not attempt them
            showTeacherMode();
            return;
        }

        displayQuestion();
    }

    private void displayQuestion() {
        if (currentQuestion < questions.length) {
            tvQuestion.setText(questions[currentQuestion]);
            radioOption1.setText(options[currentQuestion][0]);
            radioOption2.setText(options[currentQuestion][1]);
            radioOption3.setText(options[currentQuestion][2]);
            radioOption4.setText(options[currentQuestion][3]);
            radioGroup.clearCheck();

            if (currentQuestion == questions.length - 1) {
                btnNext.setVisibility(View.GONE);
                btnSubmit.setVisibility(View.VISIBLE);
            } else {
                btnNext.setVisibility(View.VISIBLE);
                btnSubmit.setVisibility(View.GONE);
            }
        }
    }

    private void checkAnswer() {
        int selectedId = radioGroup.getCheckedRadioButtonId();
        if (selectedId != -1) {
            int selectedAnswer = 0;
            if (selectedId == R.id.radioOption1) selectedAnswer = 0;
            else if (selectedId == R.id.radioOption2) selectedAnswer = 1;
            else if (selectedId == R.id.radioOption3) selectedAnswer = 2;
            else if (selectedId == R.id.radioOption4) selectedAnswer = 3;

            if (selectedAnswer == correctAnswers[currentQuestion]) {
                score++;
            }
        }
    }

    private void nextQuestion() {
        currentQuestion++;
        displayQuestion();
    }

    private void submitQuiz() {
        int percentage = (score * 100) / questions.length;
        Toast.makeText(this, "Quiz completed! Score: " + percentage + "%", Toast.LENGTH_LONG).show();

        // Save quiz result to Firebase
        saveQuizResult(percentage);

        // Reset for next attempt
        currentQuestion = 0;
        score = 0;
        displayQuestion();
    }

    private void saveQuizResult(int percentage) {
        Map<String, Object> quizResult = new HashMap<>();
        quizResult.put("studentId", FirebaseAuth.getInstance().getCurrentUser().getUid());
        quizResult.put("score", percentage);
        quizResult.put("timestamp", System.currentTimeMillis());

        db.collection("quiz_results")
                .add(quizResult)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Quiz result saved", Toast.LENGTH_SHORT).show();
                });
    }

    private void createQuiz() {
        Toast.makeText(this, "Create Quiz button clicked!", Toast.LENGTH_SHORT).show();

        String quizTitle = etQuizTitle.getText().toString().trim();
        if (TextUtils.isEmpty(quizTitle)) {
            Toast.makeText(this, "Please enter quiz title", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get semester and department from session, use defaults if null
        SessionManager sessionManager = new SessionManager(this);
        String semester = sessionManager.getSemester();
        String department = sessionManager.getDepartment();

        // Use default values if semester/department are null
        if (semester == null) {
            semester = "1"; // Default semester
        }
        if (department == null) {
            department = "CSE"; // Default department
        }

        Toast.makeText(this, "Creating quiz: " + quizTitle + " (Semester: " + semester + ", Department: " + department + ")", Toast.LENGTH_LONG).show();

        try {
            // Create quiz request
            CreateQuizRequest request = new CreateQuizRequest();
            request.title = quizTitle;
            request.semester = semester;
            request.department = department;

            // Create sample questions for the quiz
            List<QuizQuestion> questions = new ArrayList<>();

            // Add sample question 1
            QuizQuestion q1 = new QuizQuestion();
            q1.question = "What is the capital of India?";
            q1.options = Arrays.asList("Mumbai", "Delhi", "Kolkata", "Chennai");
            q1.correctAnswer = 1; // Delhi is at index 1
            questions.add(q1);

            // Add sample question 2
            QuizQuestion q2 = new QuizQuestion();
            q2.question = "Which is the largest planet in our solar system?";
            q2.options = Arrays.asList("Earth", "Jupiter", "Saturn", "Mars");
            q2.correctAnswer = 1; // Jupiter is at index 1
            questions.add(q2);

            request.questions = questions;

            Toast.makeText(this, "Sending API request...", Toast.LENGTH_SHORT).show();

            // Create API service and send request
            ApiService api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);
            api.createQuiz(request).enqueue(new Callback<SimpleResponse>() {
                @Override
                public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                    Toast.makeText(QuizActivity.this, "API Response received", Toast.LENGTH_SHORT).show();
                    SimpleResponse res = response.body();
                    if (response.isSuccessful() && res != null && res.ok) {
                        Toast.makeText(QuizActivity.this, "Quiz created successfully!", Toast.LENGTH_SHORT).show();
                        etQuizTitle.setText("");
                    } else {
                        String errorMsg = "Failed to create quiz";
                        if (res != null && res.error != null) {
                            errorMsg += ": " + res.error;
                        }
                        Toast.makeText(QuizActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<SimpleResponse> call, Throwable t) {
                    Toast.makeText(QuizActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, "Error creating quiz: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showTeacherMode() {
        // Hide quiz attempt elements
        tvQuestion.setVisibility(View.GONE);
        radioGroup.setVisibility(View.GONE);
        btnNext.setVisibility(View.GONE);
        btnSubmit.setVisibility(View.GONE);

        // Show only quiz creation elements
        etQuizTitle.setVisibility(View.VISIBLE);
        btnCreateQuiz.setVisibility(View.VISIBLE);

        // Show message
        Toast.makeText(this, "Teachers can only create quizzes, not attempt them", Toast.LENGTH_LONG).show();
    }
}