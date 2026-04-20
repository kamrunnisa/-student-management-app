package com.rtes.learnsphere;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateQuizActivity extends AppCompatActivity {

    private EditText etQuizTitle;
    private EditText etSemester;
    private EditText etDepartment;
    private Button btnAddQuestion, btnCreateQuiz, btnSaveQuiz;
    private LinearLayout questionsContainer;
    private List<QuestionData> questions;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_quiz);

        sessionManager = new SessionManager(this);
        questions = new ArrayList<>();

        etQuizTitle = findViewById(R.id.etQuizTitle);
        etSemester = findViewById(R.id.etSemester);
        etDepartment = findViewById(R.id.etDepartment);
        btnAddQuestion = findViewById(R.id.btnAddQuestion);
        btnCreateQuiz = findViewById(R.id.btnCreateQuiz);
        btnSaveQuiz = findViewById(R.id.btnSaveQuiz);
        questionsContainer = findViewById(R.id.questionsContainer);

        btnAddQuestion.setOnClickListener(v -> addQuestion());
        btnCreateQuiz.setOnClickListener(v -> createQuiz());
        btnSaveQuiz.setOnClickListener(v -> saveQuiz());
    }

    private void addQuestion() {
        // Create question view
        View questionView = getLayoutInflater().inflate(R.layout.item_question_creation, questionsContainer, false);

        EditText etQuestion = questionView.findViewById(R.id.etQuestion);
        EditText etOption1 = questionView.findViewById(R.id.etOption1);
        EditText etOption2 = questionView.findViewById(R.id.etOption2);
        EditText etOption3 = questionView.findViewById(R.id.etOption3);
        EditText etOption4 = questionView.findViewById(R.id.etOption4);
        RadioGroup radioGroupCorrect = questionView.findViewById(R.id.radioGroupCorrect);
        Button btnRemoveQuestion = questionView.findViewById(R.id.btnRemoveQuestion);

        // Set question number
        TextView tvQuestionNumber = questionView.findViewById(R.id.tvQuestionNumber);
        tvQuestionNumber.setText("Question " + (questionsContainer.getChildCount() + 1));

        btnRemoveQuestion.setOnClickListener(v -> {
            questionsContainer.removeView(questionView);
            updateQuestionNumbers();
        });

        questionsContainer.addView(questionView);

        Toast.makeText(this, "Question " + questionsContainer.getChildCount() + " added!", Toast.LENGTH_SHORT).show();
    }

    private void updateQuestionNumbers() {
        for (int i = 0; i < questionsContainer.getChildCount(); i++) {
            View questionView = questionsContainer.getChildAt(i);
            TextView tvQuestionNumber = questionView.findViewById(R.id.tvQuestionNumber);
            tvQuestionNumber.setText("Question " + (i + 1));
        }
    }

    private void createQuiz() {
        String quizTitle = etQuizTitle.getText().toString().trim();
        if (TextUtils.isEmpty(quizTitle)) {
            Toast.makeText(this, "Please enter quiz title", Toast.LENGTH_SHORT).show();
            return;
        }

        if (questionsContainer.getChildCount() == 0) {
            Toast.makeText(this, "Please add at least one question", Toast.LENGTH_SHORT).show();
            return;
        }

        // Collect all questions
        List<QuizQuestion> quizQuestions = new ArrayList<>();

        for (int i = 0; i < questionsContainer.getChildCount(); i++) {
            View questionView = questionsContainer.getChildAt(i);

            EditText etQuestion = questionView.findViewById(R.id.etQuestion);
            EditText etOption1 = questionView.findViewById(R.id.etOption1);
            EditText etOption2 = questionView.findViewById(R.id.etOption2);
            EditText etOption3 = questionView.findViewById(R.id.etOption3);
            EditText etOption4 = questionView.findViewById(R.id.etOption4);
            RadioGroup radioGroupCorrect = questionView.findViewById(R.id.radioGroupCorrect);

            String question = etQuestion.getText().toString().trim();
            String option1 = etOption1.getText().toString().trim();
            String option2 = etOption2.getText().toString().trim();
            String option3 = etOption3.getText().toString().trim();
            String option4 = etOption4.getText().toString().trim();

            if (TextUtils.isEmpty(question) || TextUtils.isEmpty(option1) ||
                    TextUtils.isEmpty(option2) || TextUtils.isEmpty(option3) || TextUtils.isEmpty(option4)) {
                Toast.makeText(this, "Please fill all fields for Question " + (i + 1), Toast.LENGTH_SHORT).show();
                return;
            }

            int selectedId = radioGroupCorrect.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Please select correct answer for Question " + (i + 1), Toast.LENGTH_SHORT).show();
                return;
            }

            int correctAnswer = 0;
            if (selectedId == R.id.radioCorrect2) correctAnswer = 1;
            else if (selectedId == R.id.radioCorrect3) correctAnswer = 2;
            else if (selectedId == R.id.radioCorrect4) correctAnswer = 3;

            QuizQuestion quizQuestion = new QuizQuestion();
            quizQuestion.question = question;
            quizQuestion.options = Arrays.asList(option1, option2, option3, option4);
            quizQuestion.correctAnswer = correctAnswer;

            quizQuestions.add(quizQuestion);
        }

        // Get semester and department (prefer explicit inputs)
        String semester = etSemester.getText().toString().trim();
        String department = etDepartment.getText().toString().trim();
        if (TextUtils.isEmpty(semester)) {
            semester = sessionManager.getSemester();
        }
        if (TextUtils.isEmpty(department)) {
            department = sessionManager.getDepartment();
        }
        if (TextUtils.isEmpty(semester) || TextUtils.isEmpty(department)) {
            Toast.makeText(this, "Please enter semester and department", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create quiz request
        CreateQuizRequest request = new CreateQuizRequest();
        request.title = quizTitle;
        request.semester = semester;
        request.department = department;
        request.questions = quizQuestions;

        Toast.makeText(this, "Creating quiz...", Toast.LENGTH_SHORT).show();

        // Send to backend
        ApiService api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);
        api.createQuiz(request).enqueue(new Callback<SimpleResponse>() {
            @Override
            public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                SimpleResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok) {
                    Toast.makeText(CreateQuizActivity.this, "Quiz created successfully!", Toast.LENGTH_SHORT).show();
                    finish(); // Go back to quiz list
                } else {
                    String errorMsg = "Failed to create quiz";
                    if (res != null && res.error != null) {
                        errorMsg += ": " + res.error;
                    }
                    Toast.makeText(CreateQuizActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<SimpleResponse> call, Throwable t) {
                Toast.makeText(CreateQuizActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveQuiz() {
        // For future: Save as draft functionality
        Toast.makeText(this, "Save as draft feature coming soon!", Toast.LENGTH_SHORT).show();
    }
}