package com.example.myapplication;

import com.google.firebase.firestore.DocumentId;

public class Student {
    @DocumentId
    private String documentId;
    private String name;
    private String section;

    // Default constructor required for Firebase Firestore
    public Student() {
    }

    public Student(String documentId, String name, String section) {
        this.documentId = documentId;
        this.name = name;
        this.section = section;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }
}
