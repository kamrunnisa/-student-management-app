# LearnSphere - Educational Management App

## Overview
LearnSphere is a comprehensive educational management application designed for RTE'S Rural Engineering College, Hulkoti. The app provides role-based access for Admin, Teacher, and Student users with specific features tailored to each role.

## Features

### Admin Features
- Add new teachers to the system
- Post college announcements
- Administrative oversight functions

### Teacher Features
- Add students to their classes
- Upload PDF notes and study materials
- Conduct quizzes and assessments
- Track student performance with detailed analytics
- View performance graphs and statistics

### Student Features
- View attendance records
- Access uploaded notes and study materials
- Track personal performance
- Attempt quizzes and assessments
- View performance trends

## Technical Stack
- **Frontend**: Android Studio with Java
- **Backend**: Firebase (Authentication, Firestore, Storage)
- **Charts**: MPAndroidChart for performance visualization
- **Architecture**: MVC pattern with Firebase integration

## Project Structure
```
app/
├── src/main/java/com/rtes/learnsphere/
│   ├── MainActivity.java
│   ├── LoginActivity.java
│   ├── AdminActivity.java
│   ├── TeacherActivity.java
│   ├── StudentActivity.java
│   ├── AddTeacherActivity.java
│   ├── AddStudentActivity.java
│   ├── UploadNotesActivity.java
│   ├── QuizActivity.java
│   ├── PerformanceActivity.java
│   ├── AnnouncementActivity.java
│   ├── NotesActivity.java
│   ├── StudentPerformanceActivity.java
│   ├── AttendanceActivity.java
│   ├── Note.java
│   └── NotesAdapter.java
├── src/main/res/
│   ├── layout/ (All activity layouts)
│   ├── values/ (colors, strings, themes)
│   └── drawable/ (icons and backgrounds)
└── google-services.json
```

## Setup Instructions

### Prerequisites
- Android Studio Arctic Fox or later
- Firebase project setup
- Android SDK 24 or higher

### Installation Steps

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd LearnSphere
   ```

2. **Firebase Setup**
   - Create a new Firebase project at https://console.firebase.google.com
   - Enable Authentication (Email/Password)
   - Enable Firestore Database
   - Enable Firebase Storage
   - Download `google-services.json` and replace the existing one in `app/` directory

3. **Build Configuration**
   - Open the project in Android Studio
   - Sync Gradle files
   - Build the project

4. **Run the Application**
   - Connect an Android device or start an emulator
   - Run the app from Android Studio

## Firebase Collections Structure

### Users Collection
```json
{
  "users": {
    "userId": {
      "name": "string",
      "email": "string",
      "role": "Admin|Teacher|Student",
      "subject": "string (for teachers)",
      "rollNo": "string (for students)",
      "class": "string (for students)",
      "createdAt": "timestamp"
    }
  }
}
```

### Notes Collection
```json
{
  "notes": {
    "noteId": {
      "title": "string",
      "description": "string",
      "subject": "string",
      "downloadUrl": "string",
      "uploadedBy": "userId",
      "uploadedAt": "timestamp"
    }
  }
}
```

### Quiz Results Collection
```json
{
  "quiz_results": {
    "resultId": {
      "studentId": "userId",
      "score": "number",
      "timestamp": "timestamp"
    }
  }
}
```

### Announcements Collection
```json
{
  "announcements": {
    "announcementId": {
      "title": "string",
      "content": "string",
      "postedBy": "userId",
      "postedAt": "timestamp"
    }
  }
}
```

## Key Features Implementation

### Role-Based Authentication
- Secure login system with role verification
- Different dashboards for each user type
- Firebase Authentication integration

### Performance Tracking
- Real-time performance analytics
- Interactive charts using MPAndroidChart
- Student progress monitoring
- Teacher performance insights

### File Management
- PDF upload functionality
- Firebase Storage integration
- Secure file access and download

### Quiz System
- Dynamic quiz creation
- Real-time scoring
- Performance tracking
- Results storage and analytics

## Dependencies

```gradle
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.10.0'
implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
implementation 'androidx.navigation:navigation-fragment:2.7.4'
implementation 'androidx.navigation:navigation-ui:2.7.4'

// Firebase
implementation platform('com.google.firebase:firebase-bom:32.7.0')
implementation 'com.google.firebase:firebase-auth'
implementation 'com.google.firebase:firebase-firestore'
implementation 'com.google.firebase:firebase-storage'
implementation 'com.google.firebase:firebase-analytics'

// Charts
implementation 'com.github.PhilJay:MPAndroidChart:v3.1.0'

// Image loading
implementation 'com.github.bumptech.glide:glide:4.16.0'
```

## Security Considerations
- Firebase Authentication for secure user management
- Role-based access control
- Secure file storage with Firebase Storage
- Data validation and sanitization

## Future Enhancements
- Push notifications for announcements
- Offline mode support
- Advanced analytics dashboard
- Video lecture integration
- Assignment submission system
- Grade book functionality

## Support
For technical support or questions, please contact the development team.

## License
This project is developed for RTE'S Rural Engineering College, Hulkoti.
