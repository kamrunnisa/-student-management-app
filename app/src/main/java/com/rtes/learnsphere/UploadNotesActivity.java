package com.rtes.learnsphere;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import java.io.File;
import java.io.InputStream;
import java.io.FileOutputStream;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.HashMap;
import java.util.Map;

public class UploadNotesActivity extends AppCompatActivity {

    private static final int PICK_PDF_REQUEST = 1;
    private EditText etNoteTitle, etNoteDescription, etNoteSubject;
    private AutoCompleteTextView spinnerSemester, spinnerDepartment;
    private Button btnSelectFile, btnUploadNote;
    private Uri fileUri;
    private ApiService api;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_notes);

        api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);

        etNoteTitle = findViewById(R.id.etNoteTitle);
        etNoteDescription = findViewById(R.id.etNoteDescription);
        etNoteSubject = findViewById(R.id.etNoteSubject);
        spinnerSemester = findViewById(R.id.spinnerSemester);
        spinnerDepartment = findViewById(R.id.spinnerDepartment);
        btnSelectFile = findViewById(R.id.btnSelectFile);
        btnUploadNote = findViewById(R.id.btnUploadNote);

        setupSpinners();

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Uploading...");

        btnSelectFile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectFile();
            }
        });

        btnUploadNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                uploadNote();
            }
        });
    }

    private void setupSpinners() {
        // Semester options
        String[] semesters = {"1", "2", "3", "4", "5", "6", "7", "8"};
        ArrayAdapter<String> semesterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, semesters);
        spinnerSemester.setAdapter(semesterAdapter);

        // Department options
        String[] departments = {"CSE", "IT", "ECE", "ME", "CE", "EE"};
        ArrayAdapter<String> departmentAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, departments);
        spinnerDepartment.setAdapter(departmentAdapter);
    }

    private void selectFile() {
        Intent intent = new Intent();
        intent.setType("application/pdf");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select PDF"), PICK_PDF_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_PDF_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            fileUri = data.getData();
            btnSelectFile.setText("File Selected");
        }
    }

    private void uploadNote() {
        String title = etNoteTitle.getText().toString().trim();
        String description = etNoteDescription.getText().toString().trim();
        String subject = etNoteSubject.getText().toString().trim();
        String semester = spinnerSemester.getText().toString().trim();
        String department = spinnerDepartment.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(description) || TextUtils.isEmpty(subject) ||
                TextUtils.isEmpty(semester) || TextUtils.isEmpty(department)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fileUri == null) {
            Toast.makeText(this, "Please select a file", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.show();

        try {
            File cacheFile = new File(getCacheDir(), System.currentTimeMillis() + ".pdf");
            try (InputStream in = getContentResolver().openInputStream(fileUri); FileOutputStream out = new FileOutputStream(cacheFile)) {
                byte[] buf = new byte[8192];
                int len;
                while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
            }

            RequestBody titleRb = RequestBody.create(MediaType.parse("text/plain"), title);
            RequestBody descRb = RequestBody.create(MediaType.parse("text/plain"), description);
            RequestBody subjectRb = RequestBody.create(MediaType.parse("text/plain"), subject);
            RequestBody semesterRb = RequestBody.create(MediaType.parse("text/plain"), semester);
            RequestBody departmentRb = RequestBody.create(MediaType.parse("text/plain"), department);
            RequestBody fileRb = RequestBody.create(MediaType.parse("application/pdf"), cacheFile);
            MultipartBody.Part filePart = MultipartBody.Part.createFormData("file", cacheFile.getName(), fileRb);

            api.uploadNote(titleRb, descRb, subjectRb, semesterRb, departmentRb, filePart).enqueue(new Callback<UploadNoteResponse>() {
                @Override public void onResponse(Call<UploadNoteResponse> call, Response<UploadNoteResponse> response) {
                    progressDialog.dismiss();
                    UploadNoteResponse res = response.body();
                    if (response.isSuccessful() && res != null && res.ok) {
                        Toast.makeText(UploadNotesActivity.this, "Note uploaded successfully", Toast.LENGTH_SHORT).show();
                        clearFields();
                    } else {
                        Toast.makeText(UploadNotesActivity.this, "Upload failed", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override public void onFailure(Call<UploadNoteResponse> call, Throwable t) {
                    progressDialog.dismiss();
                    Toast.makeText(UploadNotesActivity.this, "Network error", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            progressDialog.dismiss();
            Toast.makeText(this, "File error", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        etNoteTitle.setText("");
        etNoteDescription.setText("");
        etNoteSubject.setText("");
        spinnerSemester.setText("");
        spinnerDepartment.setText("");
        btnSelectFile.setText("Select PDF File");
        fileUri = null;
    }
}