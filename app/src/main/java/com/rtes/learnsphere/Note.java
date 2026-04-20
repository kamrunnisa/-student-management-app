package com.rtes.learnsphere;

public class Note {
    private int id;
    private String title;
    private String description;
    private String subject;
    private String downloadUrl;

    public Note() {}

    public Note(int id, String title, String description, String subject, String downloadUrl) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.subject = subject;
        this.downloadUrl = downloadUrl;
    }

    public Note(String title, String description, String subject, String downloadUrl) {
        this.id = 0;
        this.title = title;
        this.description = description;
        this.subject = subject;
        this.downloadUrl = downloadUrl;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }
}