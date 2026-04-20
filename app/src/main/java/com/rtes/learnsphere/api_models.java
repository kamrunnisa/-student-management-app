package com.rtes.learnsphere;

import java.util.List;

class LoginRequest { String email; String password; }
class LoginResponse { boolean ok; String token; User user; String error; }
class User { String uid; String name; String email; String role; String subject; String rollNo; String studentClass; String semester; String department; }

class RegisterStudentRequest { String name; String email; String password; String rollNo; String studentClass; String semester; String department; }
class RegisterTeacherRequest { String name; String email; String password; String subject; String semester; String department; }

class SimpleResponse { boolean ok; String error; String uid; }

class UploadNoteResponse { boolean ok; String downloadUrl; String error; }
class NotesListResponse { boolean ok; List<NoteItem> notes; String error; DebugInfo debug; }
class DebugInfo { String user_role; String user_name; String user_semester; String user_department; int notes_count; }
class NoteItem { int id; String title; String description; String subject; String semester; String department; String download_url; String uploaded_at; }

class AnnouncementRequest { String title; String content; String postedBy; }
class AnnouncementsListResponse { boolean ok; java.util.List<AnnouncementItem> announcements; String error; }
class AnnouncementItem { int id; String title; String content; String posted_by; String posted_at; }
class CreateQuizRequest { String title; List<QuizQuestion> questions; String semester; String department; }
class QuizQuestion implements java.io.Serializable { String question; List<String> options; int correctAnswer; }
class QuizResultRequest { int quizId; int score; int totalQuestions; long timestamp; }
class QuizResultsResponse { boolean ok; List<QuizResultItem> results; String error; }
class QuizResultItem { int score; int total_questions; long timestamp; }
class QuizListResponse { boolean ok; List<QuizItem> quizzes; String error; }
class QuizItem implements java.io.Serializable { int id; String title; List<QuizQuestion> questions; String semester; String department; String created_at; }
class QuestionData { String question; List<String> options; int correctAnswer; }

class AttendanceRequest { String studentId; int totalDays; int presentDays; int absentDays; float percentage; long lastUpdated; String semester; String department; }

class AttendanceGetResponse { boolean ok; AttendanceItem attendance; String error; }
class AttendanceItem { String student_id; int total_days; int present_days; int absent_days; float percentage; long last_updated; String semester; String department; }

// Analytics Models
class NotesPerformanceResponse { boolean ok; PerformanceSummary summary; List<TopStudent> top_students; List<TrendData> trend_data; String error; }
class PerformanceSummary { int total_students; int total_notes_viewed; int total_views; float avg_daily_views; }
class TopStudent { String student_name; String student_id; String semester; String department; int total_views; int notes_viewed; String last_activity; }
class TrendData { String date; int views; int unique_students; int unique_notes; }

// Performance Summary Models
class PerformanceSummaryResponse { boolean ok; List<PerformanceData> data; int count; float avg; String error; }
class PerformanceData { int score; long timestamp; String student_name; }

// PDF View Tracking Models
class TrackViewRequest { int note_id; int view_duration; }

// Student Performance by Roll Number Models
class StudentPerformanceByRollResponse {
    boolean ok;
    StudentInfo student;
    PerformanceMetrics performance;
    List<ChartDataPoint> chart_data;
    List<String> chart_labels;
    List<QuizScore> quiz_data;
    List<ViewRecord> raw_view_data;
    String error;
}
class StudentInfo { String name; String roll_no; String email; String semester; String department; }
class PerformanceMetrics {
    int total_views;
    int total_duration;
    float avg_daily_views;
    float avg_view_duration;
    int notes_viewed_count;
    List<String> notes_viewed;
    int quiz_count;
    float avg_quiz_score;
}
class ChartDataPoint { int x; int y; String date; }
class QuizScore { int score; long timestamp; }
class ViewRecord { String note_title; String subject; String viewed_at; int view_duration; String view_date; }

// PDF Views Response Models
class PdfViewsResponse {
    boolean ok;
    List<ChartDataPoint> chart_data;
    List<String> chart_labels;
    PdfViewMetrics metrics;
    String error;
}
class PdfViewMetrics {
    int total_views;
    int unique_notes_viewed;
    float avg_view_duration;
}

// Students List Response Models
class StudentsListResponse {
    boolean ok;
    java.util.List<StudentItem> students;
    String error;
}
class StudentItem {
    String uid;
    String name;
    String email;
    String roll_no;
    String student_class;
    String semester;
    String department;
    String created_at;
}

// Teachers List Response Models
class TeachersListResponse {
    boolean ok;
    java.util.List<TeacherItem> teachers;
    String error;
}
class TeacherItem {
    String uid;
    String name;
    String email;
    String subject;
    String semester;
    String department;
    String created_at;
}

// Admin Stats Response Models
class AdminStatsResponse {
    boolean ok;
    int student_count;
    int teacher_count;
    int announcement_count;
    String error;
}