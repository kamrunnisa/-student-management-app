package com.rtes.learnsphere;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuizAttemptActivity extends AppCompatActivity {

    private TextView tvQuizTitle, tvQuestionNumber, tvQuestion;
    private RadioGroup radioGroup;
    private RadioButton radioOption1, radioOption2, radioOption3, radioOption4;
    private Button btnNext, btnSubmit, btnFinish;
    private LinearLayout llResults, llQuizContent;

    private List<QuizQuestion> questions;
    private List<Integer> userAnswers;
    private int currentQuestion = 0;
    private int score = 0;
    private String quizTitle;
    private int quizId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_attempt);

        // Get quiz data from intent
        Intent intent = getIntent();
        quizId = intent.getIntExtra("quiz_id", 0);
        quizTitle = intent.getStringExtra("quiz_title");
        questions = (List<QuizQuestion>) intent.getSerializableExtra("quiz_questions");

        if (questions == null) {
            questions = new ArrayList<>();
        }

        userAnswers = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            userAnswers.add(-1); // -1 means not answered
        }

        initializeViews();
        setupClickListeners();
        displayQuestion();
    }

    private void initializeViews() {
        tvQuizTitle = findViewById(R.id.tvQuizTitle);
        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        tvQuestion = findViewById(R.id.tvQuestion);
        radioGroup = findViewById(R.id.radioGroup);
        radioOption1 = findViewById(R.id.radioOption1);
        radioOption2 = findViewById(R.id.radioOption2);
        radioOption3 = findViewById(R.id.radioOption3);
        radioOption4 = findViewById(R.id.radioOption4);
        btnNext = findViewById(R.id.btnNext);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnFinish = findViewById(R.id.btnFinish);
        llResults = findViewById(R.id.llResults);
        llQuizContent = findViewById(R.id.llQuizContent);

        tvQuizTitle.setText(quizTitle);
    }

    private void setupClickListeners() {
        btnNext.setOnClickListener(v -> {
            saveCurrentAnswer();
            nextQuestion();
        });

        btnSubmit.setOnClickListener(v -> {
            saveCurrentAnswer();
            submitQuiz();
        });

        btnFinish.setOnClickListener(v -> finish());
    }

    private void saveCurrentAnswer() {
        int selectedId = radioGroup.getCheckedRadioButtonId();
        int answer = -1;

        if (selectedId == R.id.radioOption1) answer = 0;
        else if (selectedId == R.id.radioOption2) answer = 1;
        else if (selectedId == R.id.radioOption3) answer = 2;
        else if (selectedId == R.id.radioOption4) answer = 3;

        userAnswers.set(currentQuestion, answer);
    }

    private void displayQuestion() {
        if (currentQuestion < questions.size()) {
            QuizQuestion question = questions.get(currentQuestion);

            tvQuestionNumber.setText("Question " + (currentQuestion + 1) + " of " + questions.size());
            tvQuestion.setText(question.question);

            radioOption1.setText(question.options.get(0));
            radioOption2.setText(question.options.get(1));
            radioOption3.setText(question.options.get(2));
            radioOption4.setText(question.options.get(3));

            radioGroup.clearCheck();

            // Restore previous answer if exists
            int previousAnswer = userAnswers.get(currentQuestion);
            if (previousAnswer >= 0) {
                switch (previousAnswer) {
                    case 0: radioOption1.setChecked(true); break;
                    case 1: radioOption2.setChecked(true); break;
                    case 2: radioOption3.setChecked(true); break;
                    case 3: radioOption4.setChecked(true); break;
                }
            }

            // Show/hide buttons
            btnNext.setVisibility(currentQuestion < questions.size() - 1 ? View.VISIBLE : View.GONE);
            btnSubmit.setVisibility(currentQuestion == questions.size() - 1 ? View.VISIBLE : View.GONE);
        }
    }

    private void nextQuestion() {
        if (currentQuestion < questions.size() - 1) {
            currentQuestion++;
            displayQuestion();
        }
    }

    private void submitQuiz() {
        // Calculate score
        score = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (userAnswers.get(i) == questions.get(i).correctAnswer) {
                score++;
            }
        }

        // Show results
        showResults();

        // Save quiz result to backend
        saveQuizResult();
    }

    private void showResults() {
        llQuizContent.setVisibility(View.GONE);
        llResults.setVisibility(View.VISIBLE);

        TextView tvScore = findViewById(R.id.tvScore);
        TextView tvPercentage = findViewById(R.id.tvPercentage);
        LinearLayout llQuestionResults = findViewById(R.id.llQuestionResults);

        int percentage = (score * 100) / questions.size();

        tvScore.setText("Score: " + score + " out of " + questions.size());
        tvPercentage.setText("Percentage: " + percentage + "%");

        // Show detailed results for each question
        llQuestionResults.removeAllViews();

        for (int i = 0; i < questions.size(); i++) {
            View resultView = getLayoutInflater().inflate(R.layout.item_question_result, llQuestionResults, false);

            TextView tvQNumber = resultView.findViewById(R.id.tvQNumber);
            TextView tvQText = resultView.findViewById(R.id.tvQText);
            TextView tvUserAnswer = resultView.findViewById(R.id.tvUserAnswer);
            TextView tvCorrectAnswer = resultView.findViewById(R.id.tvCorrectAnswer);
            TextView tvStatus = resultView.findViewById(R.id.tvStatus);

            QuizQuestion question = questions.get(i);
            int userAnswer = userAnswers.get(i);
            boolean isCorrect = userAnswer == question.correctAnswer;

            tvQNumber.setText("Q" + (i + 1));
            tvQText.setText(question.question);

            if (userAnswer >= 0) {
                tvUserAnswer.setText("Your Answer: " + question.options.get(userAnswer));
            } else {
                tvUserAnswer.setText("Your Answer: Not answered");
            }

            tvCorrectAnswer.setText("Correct Answer: " + question.options.get(question.correctAnswer));

            if (isCorrect) {
                tvStatus.setText("✓ Correct");
                tvStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            } else {
                tvStatus.setText("✗ Wrong");
                tvStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            }

            llQuestionResults.addView(resultView);
        }
    }

    private void saveQuizResult() {
        SessionManager sessionManager = new SessionManager(this);
        String token = sessionManager.getToken();

        if (token == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();
            return;
        }

        QuizResultRequest request = new QuizResultRequest();
        request.quizId = quizId;
        request.score = score;
        request.totalQuestions = questions.size();
        request.timestamp = System.currentTimeMillis();

        ApiService api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);
        api.addQuizResult(request).enqueue(new Callback<SimpleResponse>() {
            @Override
            public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                SimpleResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok) {
                    Toast.makeText(QuizAttemptActivity.this, "Quiz result saved!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(QuizAttemptActivity.this, "Failed to save result", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<SimpleResponse> call, Throwable t) {
                Toast.makeText(QuizAttemptActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}