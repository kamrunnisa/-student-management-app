package com.rtes.learnsphere;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnnouncementActivity extends AppCompatActivity {

    private EditText etAnnouncementTitle, etAnnouncementContent;
    private Button btnPostAnnouncement;
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_announcement);

        api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);

        etAnnouncementTitle = findViewById(R.id.etAnnouncementTitle);
        etAnnouncementContent = findViewById(R.id.etAnnouncementContent);
        btnPostAnnouncement = findViewById(R.id.btnPostAnnouncement);

        btnPostAnnouncement.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                postAnnouncement();
            }
        });
    }

    private void postAnnouncement() {
        String title = etAnnouncementTitle.getText().toString().trim();
        String content = etAnnouncementContent.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(content)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        AnnouncementRequest body = new AnnouncementRequest();
        body.title = title;
        body.content = content;
        api.createAnnouncement(body).enqueue(new Callback<SimpleResponse>() {
            @Override public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                SimpleResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok) {
                    Toast.makeText(AnnouncementActivity.this, "Announcement posted successfully", Toast.LENGTH_SHORT).show();
                    clearFields();
                } else {
                    Toast.makeText(AnnouncementActivity.this, "Failed to post announcement", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<SimpleResponse> call, Throwable t) {
                Toast.makeText(AnnouncementActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void clearFields() {
        etAnnouncementTitle.setText("");
        etAnnouncementContent.setText("");
    }
}
