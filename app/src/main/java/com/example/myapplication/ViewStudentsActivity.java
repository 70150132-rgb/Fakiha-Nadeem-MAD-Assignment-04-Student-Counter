package com.example.myapplication;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ViewStudentsActivity extends AppCompatActivity {

    private static final String TAG = "ViewStudentsActivity";

    private RecyclerView rvStudents;
    private StudentAdapter adapter;
    private ProgressBar progressBarView;
    private TextView tvEmptyState;
    private Button btnRefresh;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_students);

        rvStudents = findViewById(R.id.rvStudents);
        progressBarView = findViewById(R.id.progressBarView);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        btnRefresh = findViewById(R.id.btnRefresh);

        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAdapter(new ArrayList<>());
        rvStudents.setAdapter(adapter);

        initFirebase();

        btnRefresh.setOnClickListener(v -> loadStudentsFromFirestore());

        loadStudentsFromFirestore();
    }

    private void initFirebase() {
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this);
            }
            db = FirebaseFirestore.getInstance();
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firebase", e);
        }
    }

    private void loadStudentsFromFirestore() {
        if (db == null) {
            initFirebase();
        }
        if (db == null) {
            Toast.makeText(this, "Firebase Firestore is not initialized.", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBarView.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);
        rvStudents.setVisibility(View.GONE);

        db.collection("students")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    progressBarView.setVisibility(View.GONE);
                    if (queryDocumentSnapshots.isEmpty()) {
                        tvEmptyState.setVisibility(View.VISIBLE);
                        adapter.setStudentList(new ArrayList<>());
                    } else {
                        List<Student> students = new ArrayList<>();
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            String docId = doc.getId();
                            String name = doc.getString("name");
                            String section = doc.getString("section");
                            if (name != null || section != null) {
                                students.add(new Student(docId, name != null ? name : "N/A", section != null ? section : "N/A"));
                            }
                        }

                        // Sort by document ID numerically (Student-01, Student-02, ...)
                        Collections.sort(students, (s1, s2) -> s1.getDocumentId().compareTo(s2.getDocumentId()));

                        if (students.isEmpty()) {
                            tvEmptyState.setVisibility(View.VISIBLE);
                        } else {
                            rvStudents.setVisibility(View.VISIBLE);
                            adapter.setStudentList(students);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    progressBarView.setVisibility(View.GONE);
                    tvEmptyState.setVisibility(View.VISIBLE);
                    tvEmptyState.setText("Error loading students: " + e.getLocalizedMessage());
                    Toast.makeText(ViewStudentsActivity.this,
                            "Failed to retrieve records: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Read error", e);
                });
    }
}
