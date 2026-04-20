package com.rtes.learnsphere;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface ApiService {
    // Auth
    @POST("auth/login.php")
    Call<LoginResponse> login(@Body LoginRequest body);

    // Register
    @POST("users/register_student.php")
    Call<SimpleResponse> registerStudent(@Body RegisterStudentRequest body);

    @POST("users/register_teacher.php")
    Call<SimpleResponse> registerTeacher(@Body RegisterTeacherRequest body);

    // Notes
    @Multipart
    @POST("notes/upload.php")
    Call<UploadNoteResponse> uploadNote(
            @Part("title") RequestBody title,
            @Part("description") RequestBody description,
            @Part("subject") RequestBody subject,
            @Part("semester") RequestBody semester,
            @Part("department") RequestBody department,
            @Part MultipartBody.Part file
    );

    @GET("notes/list.php")
    Call<NotesListResponse> listNotes();

    @GET("test_notes.php")
    Call<NotesListResponse> getTestNotes();

    // Announcements
    @POST("announcements/create.php")
    Call<SimpleResponse> createAnnouncement(@Body AnnouncementRequest body);

    @GET("announcements/list.php")
    Call<AnnouncementsListResponse> listAnnouncements();

    // Quiz
    @POST("quiz/create.php")
    Call<SimpleResponse> createQuiz(@Body CreateQuizRequest body);

    @GET("quiz/list.php")
    Call<QuizListResponse> listQuizzes();

    @POST("quiz/results_add.php")
    Call<SimpleResponse> addQuizResult(@Body QuizResultRequest body);

    @GET("quiz/results_list.php")
    Call<QuizResultsResponse> listQuizResults(@Query("studentId") String studentId, @Query("token") String token);

    // Attendance
    @POST("attendance/save.php")
    Call<SimpleResponse> saveAttendance(@Body AttendanceRequest body);

    @GET("attendance/get.php")
    Call<AttendanceGetResponse> getAttendance(@Query("studentId") String studentId);

    // Analytics
    @GET("analytics/notes_performance.php")
    Call<NotesPerformanceResponse> getNotesPerformance();

    @GET("performance/summary.php")
    Call<PerformanceSummaryResponse> getPerformanceSummary();

    @GET("test_performance.php")
    Call<PerformanceSummaryResponse> getTestPerformance();

    @GET("test_simple.php")
    Call<PerformanceSummaryResponse> getSimplePerformance();

    // PDF View Tracking
    @POST("notes/track_view.php")
    Call<SimpleResponse> trackPdfView(@Body TrackViewRequest body);

    // Student Performance by Roll Number (for teachers)
    @GET("performance/student_by_roll.php")
    Call<StudentPerformanceByRollResponse> getStudentPerformanceByRoll(@Query("roll_no") String rollNo);

    // Test Student Performance (for testing)
    @GET("test_student_performance.php")
    Call<StudentPerformanceByRollResponse> getTestStudentPerformance();

    // PDF View Analytics
    @GET("performance/pdf_views.php")
    Call<PdfViewsResponse> getPdfViews(@Query("student_id") String studentId);

    // Admin - List Students
    @GET("users/list_students.php")
    default Call<StudentsListResponse> listStudents() {
        return null;
    }

    // Admin - List Teachers
    @GET("users/list_teachers.php")
    Call<TeachersListResponse> listTeachers();

    // Admin - Get Stats
    @GET("admin/stats.php")
    Call<AdminStatsResponse> getAdminStats();
}

