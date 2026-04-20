package com.rtes.learnsphere;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.app.DownloadManager;
import android.os.Environment;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.List;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

    private List<Note> notesList;
    private ApiService api;
    private SessionManager sessionManager;

    public NotesAdapter(List<Note> notesList) {
        this.notesList = notesList;
    }

    public void setApiService(ApiService api, SessionManager sessionManager) {
        this.api = api;
        this.sessionManager = sessionManager;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notesList.get(position);
        holder.title.setText(note.getTitle());
        holder.description.setText(note.getDescription());
        holder.subject.setText(note.getSubject());

        // Set up View PDF button
        holder.btnViewPDF.setOnClickListener(v -> {
            String url = note.getDownloadUrl();

            // Debug: Log the URL being used
            android.util.Log.d("NotesAdapter", "Attempting to view PDF: " + note.getTitle() + ", URL: " + url);

            if (url == null || url.isEmpty() || !url.startsWith("http")) {
                String errorMsg = "Download URL not available";
                if (url != null && !url.isEmpty() && !url.startsWith("http")) {
                    errorMsg = "Invalid URL format: " + url;
                }
                Toast.makeText(holder.itemView.getContext(), errorMsg, Toast.LENGTH_SHORT).show();
                return;
            }

            // Track PDF view for students
            if (api != null && sessionManager != null && "Student".equals(sessionManager.getRole()) && note.getId() > 0) {
                trackPdfView(note.getId());
            }

            try {
                // Create intent with proper flags
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(Uri.parse(url), "application/pdf");
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                // Check if PDF viewer exists
                if (intent.resolveActivity(holder.itemView.getContext().getPackageManager()) != null) {
                    holder.itemView.getContext().startActivity(Intent.createChooser(intent, "Open PDF with"));
                } else {
                    // No PDF app found - open in browser
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    holder.itemView.getContext().startActivity(browserIntent);
                }
            } catch (Exception e) {
                android.util.Log.e("NotesAdapter", "Error opening PDF", e);
                Toast.makeText(holder.itemView.getContext(), "Cannot open PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        // Set up Download PDF button
        holder.btnDownloadPDF.setOnClickListener(v -> {
            String url = note.getDownloadUrl();

            // Debug: Log the URL being used for download
            android.util.Log.d("NotesAdapter", "Attempting to download PDF: " + note.getTitle() + ", URL: " + url);

            if (url != null && !url.isEmpty() && url.startsWith("http")) {
                // Additional validation: Check if URL looks valid
                if (url.contains("download.php") || url.contains(".pdf") || url.contains("notes/")) {
                    android.util.Log.d("NotesAdapter", "URL appears to be a valid PDF download URL");
                } else {
                    android.util.Log.w("NotesAdapter", "URL might not be a valid PDF download URL: " + url);
                }
                try {
                    // Track PDF view for students
                    if (api != null && sessionManager != null && sessionManager.getRole() != null && sessionManager.getRole().equals("Student")) {
                        if (note.getId() > 0) {
                            trackPdfView(note.getId());
                        }
                    }

                    // Start download
                    DownloadManager downloadManager = (DownloadManager) holder.itemView.getContext().getSystemService(android.content.Context.DOWNLOAD_SERVICE);
                    DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));

                    // Clean the title for filename
                    String cleanTitle = note.getTitle().replaceAll("[^a-zA-Z0-9._-]", "_");
                    String fileName = cleanTitle + ".pdf";

                    request.setTitle("Downloading: " + note.getTitle());
                    request.setDescription("PDF: " + note.getTitle());
                    request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                    request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);

                    // Add headers for better compatibility
                    request.addRequestHeader("User-Agent", "LearnSphere Android App");
                    request.addRequestHeader("Accept", "application/pdf, */*");

                    // Set allowed network types
                    request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI | DownloadManager.Request.NETWORK_MOBILE);

                    // Set MIME type
                    request.setMimeType("application/pdf");

                    try {
                        long downloadId = downloadManager.enqueue(request);
                        Toast.makeText(holder.itemView.getContext(), "Download started: " + note.getTitle(), Toast.LENGTH_SHORT).show();
                        android.util.Log.d("NotesAdapter", "Download started with ID: " + downloadId + " for file: " + fileName + " from URL: " + url);
                    } catch (Exception e) {
                        android.util.Log.e("NotesAdapter", "DownloadManager failed, trying alternative method", e);
                        // Fallback: Try to open in browser for download
                        try {
                            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                            browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            holder.itemView.getContext().startActivity(browserIntent);
                            Toast.makeText(holder.itemView.getContext(), "Opening in browser for download", Toast.LENGTH_SHORT).show();
                        } catch (Exception browserError) {
                            Toast.makeText(holder.itemView.getContext(), "Download failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            android.util.Log.e("NotesAdapter", "Both download methods failed", browserError);
                        }
                    }
                } catch (Exception e) {
                    Toast.makeText(holder.itemView.getContext(), "Download failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            } else {
                String errorMsg = "Download URL not available";
                if (url != null && !url.isEmpty() && !url.startsWith("http")) {
                    errorMsg = "Invalid URL format: " + url;
                }
                Toast.makeText(holder.itemView.getContext(), errorMsg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return notesList.size();
    }

    private void trackPdfView(int noteId) {
        if (api == null || sessionManager == null) return;

        TrackViewRequest request = new TrackViewRequest();
        request.note_id = noteId;
        request.view_duration = 0; // We'll track duration in a future enhancement

        api.trackPdfView(request).enqueue(new Callback<SimpleResponse>() {
            @Override
            public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                // Debug: Show success message temporarily
                if (response.isSuccessful() && response.body() != null && response.body().ok) {
                    // Successfully tracked - you can remove this toast later
                    // Toast.makeText(context, "PDF view tracked", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<SimpleResponse> call, Throwable t) {
                // Debug: Show error message temporarily
                // Toast.makeText(context, "Failed to track PDF view: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView title, description, subject;
        Button btnViewPDF, btnDownloadPDF;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvNoteTitle);
            description = itemView.findViewById(R.id.tvNoteDescription);
            subject = itemView.findViewById(R.id.tvNoteSubject);
            btnViewPDF = itemView.findViewById(R.id.btnViewPDF);
            btnDownloadPDF = itemView.findViewById(R.id.btnDownloadPDF);
        }
    }
}