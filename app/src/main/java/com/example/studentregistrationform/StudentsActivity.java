
package com.example.studentregistrationform;

import android.content.ContentValues;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class StudentsActivity extends AppCompatActivity {

    TextView tvStudentsTitle;
    ListView listViewStudents;
    SearchView searchViewStudents;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_students);

        tvStudentsTitle = findViewById(R.id.tvStudentsTitle);
        listViewStudents = findViewById(R.id.listViewStudents);
        searchViewStudents = findViewById(R.id.searchViewStudents);

        databaseHelper = DatabaseHelper.getInstance(this);

        displayStudents("");

        searchViewStudents.setOnQueryTextListener(
                new SearchView.OnQueryTextListener() {

                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        displayStudents(query);
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        displayStudents(newText);
                        return true;
                    }
                }
        );

        // Tap a student to edit
        listViewStudents.setOnItemClickListener(
                (parent, view, position, id) -> {

                    String selectedStudent =
                            (String) parent.getItemAtPosition(position);

                    String registrationNumber =
                            extractRegistrationNumber(selectedStudent);

                    if (registrationNumber == null) {
                        return;
                    }

                    Intent intent = new Intent(
                            StudentsActivity.this,
                            EditStudentActivity.class
                    );

                    intent.putExtra(
                            "registration_number",
                            registrationNumber
                    );

                    startActivityForResult(intent, 1);
                }
        );

        // Long-press a student to delete
        listViewStudents.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    String selectedStudent =
                            (String) parent.getItemAtPosition(position);

                    String registrationNumber =
                            extractRegistrationNumber(selectedStudent);

                    if (registrationNumber == null) {
                        return true;
                    }

                    new AlertDialog.Builder(StudentsActivity.this)
                            .setTitle("Delete Student")
                            .setMessage(
                                    "Are you sure you want to delete this student?"
                            )
                            .setNegativeButton("Cancel", null)
                            .setPositiveButton("Delete", (dialog, which) -> {

                                deleteStudentFromServer(registrationNumber);

                            })
                            .show();

                    return true;
                }
        );
    }

    // Extract registration number from student card
    private String extractRegistrationNumber(String student) {

        String marker = "Registration Number: ";

        int start = student.indexOf(marker);

        if (start == -1) {
            return null;
        }

        return student.substring(start + marker.length())
                .split("\n")[0].trim();
    }

    // Retrieve students from MySQL
    private void displayStudents(String keyword) {

        try {

            String endpoint = "get_students.php";

            if (keyword != null && !keyword.trim().isEmpty()) {

                String encodedKeyword = URLEncoder.encode(
                        keyword.trim(),
                        StandardCharsets.UTF_8.name()
                );

                endpoint += "?search=" + encodedKeyword;
            }

            ApiClient.get(endpoint, new ApiClient.ApiCallback() {

                @Override
                public void onSuccess(String response) {

                    try {

                        JSONObject jsonResponse =
                                new JSONObject(response);

                        if (!jsonResponse.optBoolean("success")) {
                            showLocalStudents(keyword);
                            return;
                        }

                        JSONArray studentArray =
                                jsonResponse.getJSONArray("students");

                        ArrayList<String> students = new ArrayList<>();

                        for (int i = 0; i < studentArray.length(); i++) {

                            JSONObject student =
                                    studentArray.getJSONObject(i);

                            String name =
                                    student.optString("full_name");

                            String regNo =
                                    student.optString("registration_number");

                            String email =
                                    student.optString("email");

                            String gender =
                                    student.optString("gender");

                            String programme =
                                    student.optString("programme");

                            String studyMode =
                                    student.optString("study_mode");

                            int notificationValue =
                                    student.optInt("notifications", 0);

                            String notifications =
                                    notificationValue == 1
                                            ? "Enabled"
                                            : "Disabled";

                            String studentDetails =
                                    "Name: " + name +
                                            "\nRegistration Number: " + regNo +
                                            "\nEmail: " + email +
                                            "\nGender: " + gender +
                                            "\nProgramme: " + programme +
                                            "\nStudy Mode: " + studyMode +
                                            "\nNotifications: " + notifications;

                            students.add(studentDetails);

                            // Keep a local SQLite backup
                            cacheStudent(student);
                        }

                        StudentAdapter adapter =
                                new StudentAdapter(
                                        StudentsActivity.this,
                                        students
                                );

                        listViewStudents.setAdapter(adapter);

                    } catch (Exception e) {

                        showLocalStudents(keyword);

                        Toast.makeText(
                                StudentsActivity.this,
                                "Error reading server records",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }

                @Override
                public void onError(String error) {

                    showLocalStudents(keyword);

                    Toast.makeText(
                            StudentsActivity.this,
                            "Server unavailable. Showing local backup.",
                            Toast.LENGTH_LONG
                    ).show();
                }
            });

        } catch (Exception e) {

            showLocalStudents(keyword);
        }
    }

    // Save or update a local backup
    private void cacheStudent(JSONObject student) {

        try {

            String regNo =
                    student.getString("registration_number");

            String name = student.getString("full_name");
            String email = student.getString("email");
            String gender = student.getString("gender");
            String programme = student.getString("programme");
            String studyMode = student.getString("study_mode");

            boolean notifications =
                    student.optInt("notifications", 0) == 1;

            ContentValues existing =
                    databaseHelper.getStudentByRegistrationNumber(regNo);

            if (existing == null) {

                databaseHelper.insertStudent(
                        name,
                        regNo,
                        email,
                        gender,
                        programme,
                        studyMode,
                        notifications
                );

            } else {

                databaseHelper.updateStudent(
                        regNo,
                        name,
                        email,
                        gender,
                        programme,
                        studyMode,
                        notifications
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Display SQLite records when the server is unavailable
    private void showLocalStudents(String keyword) {

        ArrayList<String> students;

        if (keyword == null || keyword.trim().isEmpty()) {

            students = databaseHelper.getAllStudents();

        } else {

            students = databaseHelper.searchStudents(
                    keyword.trim()
            );
        }

        StudentAdapter adapter =
                new StudentAdapter(this, students);

        listViewStudents.setAdapter(adapter);
    }

    // Delete student from MySQL first
    private void deleteStudentFromServer(String registrationNumber) {

        try {

            JSONObject requestData = new JSONObject();

            requestData.put(
                    "registration_number",
                    registrationNumber
            );

            Toast.makeText(
                    this,
                    "Deleting student...",
                    Toast.LENGTH_SHORT
            ).show();

            ApiClient.post(
                    "delete_student.php",
                    requestData,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(String response) {

                            try {

                                JSONObject result =
                                        new JSONObject(response);

                                if (result.optBoolean("success")) {

                                    // Delete local backup only after
                                    // successful server deletion
                                    databaseHelper.deleteStudent(
                                            registrationNumber
                                    );

                                    Toast.makeText(
                                            StudentsActivity.this,
                                            "Student deleted successfully!",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    displayStudents(
                                            searchViewStudents.getQuery()
                                                    .toString()
                                    );

                                } else {

                                    Toast.makeText(
                                            StudentsActivity.this,
                                            result.optString(
                                                    "message",
                                                    "Unable to delete student"
                                            ),
                                            Toast.LENGTH_LONG
                                    ).show();
                                }

                            } catch (Exception e) {

                                Toast.makeText(
                                        StudentsActivity.this,
                                        "Unable to process server response",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            Toast.makeText(
                                    StudentsActivity.this,
                                    "MySQL deletion failed: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to prepare deletion request",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Refresh after editing
    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data
    ) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK) {

            displayStudents(
                    searchViewStudents.getQuery().toString()
            );
        }
    }
}
