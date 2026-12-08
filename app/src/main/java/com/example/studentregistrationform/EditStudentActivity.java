
package com.example.studentregistrationform;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;
import android.content.ContentValues;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class EditStudentActivity extends AppCompatActivity {

    EditText etName, etReg_No, etEmail;
    RadioGroup rgGender, rgStudyMode;
    Spinner spProgramme;
    Switch switchNotification;
    Button btnSubmit;

    DatabaseHelper databaseHelper;
    String originalRegistrationNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_student);

        databaseHelper = DatabaseHelper.getInstance(this);

        etName = findViewById(R.id.etName);
        etReg_No = findViewById(R.id.etRegNo);
        etEmail = findViewById(R.id.etEmail);

        rgGender = findViewById(R.id.rgGender);
        rgStudyMode = findViewById(R.id.rgStudyMode);

        spProgramme = findViewById(R.id.spProgramme);
        switchNotification = findViewById(R.id.swNotifications);
        btnSubmit = findViewById(R.id.btnSubmit);

        originalRegistrationNumber =
                getIntent().getStringExtra("registration_number");

        etReg_No.setEnabled(false);

        String[] programmes = {
                "Select Study Programme",
                "Software Engineering",
                "Computer Science",
                "Information Technology",
                "Business Information Technology",
                "Education"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                programmes
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spProgramme.setAdapter(adapter);

        loadStudentDetails();

        btnSubmit.setOnClickListener(v -> updateStudent());
    }

    // Load student details from MySQL
    private void loadStudentDetails() {

        if (originalRegistrationNumber == null) {
            Toast.makeText(this,
                    "Student record not found",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        try {
            String encodedRegNo = URLEncoder.encode(
                    originalRegistrationNumber,
                    StandardCharsets.UTF_8.name()
            );

            String endpoint = "get_students.php?search=" + encodedRegNo;

            ApiClient.get(endpoint, new ApiClient.ApiCallback() {

                @Override
                public void onSuccess(String response) {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);

                        if (!jsonResponse.optBoolean("success")) {
                            loadFromLocalDatabase();
                            return;
                        }

                        JSONArray students =
                                jsonResponse.getJSONArray("students");

                        JSONObject selectedStudent = null;

                        for (int i = 0; i < students.length(); i++) {
                            JSONObject student = students.getJSONObject(i);

                            if (originalRegistrationNumber.equals(
                                    student.optString("registration_number"))) {
                                selectedStudent = student;
                                break;
                            }
                        }

                        if (selectedStudent == null) {
                            loadFromLocalDatabase();
                            return;
                        }

                        displayStudentDetails(selectedStudent);
                        cacheStudent(selectedStudent);

                    } catch (Exception e) {
                        loadFromLocalDatabase();
                    }
                }

                @Override
                public void onError(String error) {
                    loadFromLocalDatabase();

                    Toast.makeText(EditStudentActivity.this,
                            "Server unavailable. Showing local backup.",
                            Toast.LENGTH_LONG).show();
                }
            });

        } catch (Exception e) {
            loadFromLocalDatabase();
        }
    }

    // Display details received from the server
    private void displayStudentDetails(JSONObject student) {

        etName.setText(student.optString("full_name"));
        etReg_No.setText(student.optString("registration_number"));
        etEmail.setText(student.optString("email"));

        selectRadioButton(rgGender, student.optString("gender"));
        selectRadioButton(rgStudyMode, student.optString("study_mode"));

        String programme = student.optString("programme");

        for (int i = 0; i < spProgramme.getCount(); i++) {
            if (spProgramme.getItemAtPosition(i)
                    .toString().equalsIgnoreCase(programme)) {
                spProgramme.setSelection(i);
                break;
            }
        }

        switchNotification.setChecked(
                student.optInt("notifications", 0) == 1
        );
    }

    // Select radio button
    private void selectRadioButton(RadioGroup group, String value) {

        for (int i = 0; i < group.getChildCount(); i++) {

            RadioButton button =
                    (RadioButton) group.getChildAt(i);

            if (button.getText().toString().equalsIgnoreCase(value)) {
                button.setChecked(true);
                break;
            }
        }
    }

    // Load local SQLite backup if server is unavailable
    private void loadFromLocalDatabase() {

        ContentValues student =
                databaseHelper.getStudentByRegistrationNumber(
                        originalRegistrationNumber
                );

        if (student == null) {
            Toast.makeText(this,
                    "Student record not found",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etName.setText(student.getAsString("full_name"));
        etReg_No.setText(student.getAsString("registration_number"));
        etEmail.setText(student.getAsString("email"));

        selectRadioButton(rgGender, student.getAsString("gender"));
        selectRadioButton(rgStudyMode, student.getAsString("study_mode"));

        String programme = student.getAsString("programme");

        for (int i = 0; i < spProgramme.getCount(); i++) {
            if (spProgramme.getItemAtPosition(i)
                    .toString().equalsIgnoreCase(programme)) {
                spProgramme.setSelection(i);
                break;
            }
        }

        Integer notifications = student.getAsInteger("notifications");

        switchNotification.setChecked(
                notifications != null && notifications == 1
        );
    }

    // Cache server records locally
    private void cacheStudent(JSONObject student) {

        try {
            String regNo = student.getString("registration_number");

            ContentValues existing =
                    databaseHelper.getStudentByRegistrationNumber(regNo);

            String name = student.getString("full_name");
            String email = student.getString("email");
            String gender = student.getString("gender");
            String programme = student.getString("programme");
            String studyMode = student.getString("study_mode");

            boolean notifications =
                    student.optInt("notifications", 0) == 1;

            if (existing == null) {
                databaseHelper.insertStudent(
                        name, regNo, email, gender,
                        programme, studyMode, notifications
                );
            } else {
                databaseHelper.updateStudent(
                        regNo, name, email, gender,
                        programme, studyMode, notifications
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Validate and update student information
    private void updateStudent() {

        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Enter student name");
            etName.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        int genderId = rgGender.getCheckedRadioButtonId();

        if (genderId == -1) {
            Toast.makeText(this,
                    "Please select gender",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (spProgramme.getSelectedItemPosition() == 0) {
            Toast.makeText(this,
                    "Select study programme",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int studyModeId = rgStudyMode.getCheckedRadioButtonId();

        if (studyModeId == -1) {
            Toast.makeText(this,
                    "Select study mode",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton genderButton = findViewById(genderId);
        RadioButton studyModeButton = findViewById(studyModeId);

        String gender = genderButton.getText().toString();
        String programme = spProgramme.getSelectedItem().toString();
        String studyMode = studyModeButton.getText().toString();

        boolean notifications = switchNotification.isChecked();

        try {
            JSONObject studentData = new JSONObject();

            studentData.put("registration_number",
                    originalRegistrationNumber);
            studentData.put("full_name", name);
            studentData.put("email", email);
            studentData.put("gender", gender);
            studentData.put("programme", programme);
            studentData.put("study_mode", studyMode);
            studentData.put("notifications", notifications ? 1 : 0);

            btnSubmit.setEnabled(false);

            ApiClient.post(
                    "update_student.php",
                    studentData,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(String response) {

                            try {
                                JSONObject result = new JSONObject(response);

                                if (result.optBoolean("success")) {

                                    databaseHelper.updateStudent(
                                            originalRegistrationNumber,
                                            name,
                                            email,
                                            gender,
                                            programme,
                                            studyMode,
                                            notifications
                                    );

                                    Toast.makeText(
                                            EditStudentActivity.this,
                                            "Student details updated successfully!",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    setResult(RESULT_OK);
                                    finish();

                                } else {
                                    btnSubmit.setEnabled(true);

                                    Toast.makeText(
                                            EditStudentActivity.this,
                                            result.optString(
                                                    "message",
                                                    "Unable to update student"
                                            ),
                                            Toast.LENGTH_LONG
                                    ).show();
                                }

                            } catch (Exception e) {
                                btnSubmit.setEnabled(true);

                                Toast.makeText(
                                        EditStudentActivity.this,
                                        "Error processing server response",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            btnSubmit.setEnabled(true);

                            Toast.makeText(
                                    EditStudentActivity.this,
                                    "Server update failed: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {
            btnSubmit.setEnabled(true);

            Toast.makeText(this,
                    "Unable to prepare student details",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
