package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final String PREFS_NAME = "StudentCounterPrefs";
    private static final String KEY_LAST_COUNTER = "last_counter_value";

    private TextInputLayout tilStudentName, tilSection;
    private TextInputEditText etStudentName, etSection;
    private Button btnSaveStudent, btnViewStudents;
    private TextView tvNextDocId;
    private ProgressBar progressBar;

    private FirebaseFirestore db;
    private SharedPreferences sharedPreferences;
    private int currentCounter = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI components
        tilStudentName = findViewById(R.id.tilStudentName);
        tilSection = findViewById(R.id.tilSection);
        etStudentName = findViewById(R.id.etStudentName);
        etSection = findViewById(R.id.etSection);
        btnSaveStudent = findViewById(R.id.btnSaveStudent);
        btnViewStudents = findViewById(R.id.btnViewStudents);
        tvNextDocId = findViewById(R.id.tvNextDocId);
        progressBar = findViewById(R.id.progressBar);

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        currentCounter = sharedPreferences.getInt(KEY_LAST_COUNTER, 0);
        updateNextIdDisplay();

        initFirebase();
        syncCounterWithFirestore();

        btnSaveStudent.setOnClickListener(v -> saveStudent());
        btnViewStudents.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ViewStudentsActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        syncCounterWithFirestore();
    }

    private void initFirebase() {
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this);
            }
            db = FirebaseFirestore.getInstance();
        } catch (Exception e) {
            Log.e(TAG, "Firebase init error", e);
        }
    }

    /**
     * Synchronizes local counter with Cloud Firestore documents
     * to ensure document IDs are strictly sequential across app restarts and reinstalls.
     */
    private void syncCounterWithFirestore() {
        if (db == null) {
            initFirebase();
        }
        if (db == null) return;

        // Query Firestore students collection to find the highest document counter index
        db.collection("students")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int maxIndex = 0;
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        String id = doc.getId();
                        if (id.startsWith("Student-")) {
                            try {
                                String numPart = id.replace("Student-", "");
                                int num = Integer.parseInt(numPart);
                                if (num > maxIndex) {
                                    maxIndex = num;
                                }
                            } catch (NumberFormatException ignored) {
                            }
                        }
                    }

                    if (maxIndex > currentCounter) {
                        currentCounter = maxIndex;
                        sharedPreferences.edit().putInt(KEY_LAST_COUNTER, currentCounter).apply();
                    }
                    updateNextIdDisplay();
                })
                .addOnFailureListener(e -> Log.e(TAG, "Failed to sync counter from Firestore", e));
    }

    private void updateNextIdDisplay() {
        int nextId = currentCounter + 1;
        String formattedNextId = String.format(Locale.US, "Student-%02d", nextId);
        tvNextDocId.setText(formattedNextId);
    }

    private void saveStudent() {
        // Reset errors
        tilStudentName.setError(null);
        tilSection.setError(null);

        String name = etStudentName.getText() != null ? etStudentName.getText().toString().trim() : "";
        String section = etSection.getText() != null ? etSection.getText().toString().trim() : "";

        // Input Validation
        boolean isValid = true;
        if (TextUtils.isEmpty(name)) {
            tilStudentName.setError("Student Name is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(section)) {
            tilSection.setError("Section is required");
            isValid = false;
        }

        if (!isValid) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (db == null) {
            initFirebase();
        }
        if (db == null) {
            Toast.makeText(this, "Firestore is not connected. Please check configuration.", Toast.LENGTH_LONG).show();
            return;
        }

        // Show Progress Bar
        progressBar.setVisibility(View.VISIBLE);
        btnSaveStudent.setEnabled(false);

        // Calculate Next Sequential Document ID
        final int nextCounter = currentCounter + 1;
        final String docId = String.format(Locale.US, "Student-%02d", nextCounter);

        // Prepare Data Object
        Map<String, Object> studentMap = new HashMap<>();
        studentMap.put("name", name);
        studentMap.put("section", section);
        studentMap.put("timestamp", FieldValue.serverTimestamp());

        // Perform Firestore Write
        db.collection("students")
                .document(docId)
                .set(studentMap)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    btnSaveStudent.setEnabled(true);

                    // Increment and persist counter only AFTER successful Firestore write
                    currentCounter = nextCounter;
                    sharedPreferences.edit().putInt(KEY_LAST_COUNTER, currentCounter).apply();

                    // Update metadata counter document in Firestore
                    Map<String, Object> meta = new HashMap<>();
                    meta.put("lastCount", currentCounter);
                    db.collection("metadata").document("student_counter").set(meta);

                    Toast.makeText(MainActivity.this,
                            "Record saved successfully as " + docId + "!",
                            Toast.LENGTH_LONG).show();

                    // Clear Input Fields
                    etStudentName.setText("");
                    etSection.setText("");

                    // Update UI Preview
                    updateNextIdDisplay();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSaveStudent.setEnabled(true);

                    Toast.makeText(MainActivity.this,
                            "Failed to save student record: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Firestore write error", e);
                });
    }
}
