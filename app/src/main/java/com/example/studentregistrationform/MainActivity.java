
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
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    EditText etName, etReg_No, etEmail;

    RadioGroup rgGender, rgStudyMode;

    Spinner spProgramme;

    Switch switchNotification;

    Button btnSubmit, btnViewStudents;

    // Database helper
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_main);

        // Initialise database
        databaseHelper = DatabaseHelper.getInstance(this);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        // Connect form components
        etName = findViewById(R.id.etName);
        etReg_No = findViewById(R.id.etRegNo);
        etEmail = findViewById(R.id.etEmail);

        rgGender = findViewById(R.id.rgGender);
        rgStudyMode = findViewById(R.id.rgStudyMode);

        spProgramme = findViewById(R.id.spProgramme);

        switchNotification = findViewById(R.id.swNotifications);

        btnSubmit = findViewById(R.id.btnSubmit);

        // Connect View Registered Students button
        btnViewStudents = findViewById(R.id.btnViewStudents);

        // Populate Spinner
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

        // Submit button functionality
        btnSubmit.setOnClickListener(v -> {

            String name = etName.getText().toString().trim();
            String regNo = etReg_No.getText().toString().trim();
            String email = etEmail.getText().toString().trim();

            // Validate name
            if (name.isEmpty()) {
                etName.setError("Enter student name");
                etName.requestFocus();
                return;
            }

            // Validate registration number
            if (regNo.isEmpty()) {
                etReg_No.setError("Enter registration number");
                etReg_No.requestFocus();
                return;
            }

            // Validate email
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Enter a valid email address");
                etEmail.requestFocus();
                return;
            }

            // Validate gender
            int genderId = rgGender.getCheckedRadioButtonId();

            if (genderId == -1) {
                Toast.makeText(this, "Please select gender",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate programme
            if (spProgramme.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Select study programme",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate study mode
            int studyModeId = rgStudyMode.getCheckedRadioButtonId();

            if (studyModeId == -1) {
                Toast.makeText(this, "Select study mode",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Get selected radio button values
            RadioButton genderButton = findViewById(genderId);
            RadioButton studyModeButton = findViewById(studyModeId);

            String gender = genderButton.getText().toString();
            String programme = spProgramme.getSelectedItem().toString();
            String studyMode = studyModeButton.getText().toString();

            boolean notifications = switchNotification.isChecked();

            // Prepare student information for PHP
            JSONObject studentData = new JSONObject();

            try {
                studentData.put("full_name", name);
                studentData.put("registration_number", regNo);
                studentData.put("email", email);
                studentData.put("gender", gender);
                studentData.put("programme", programme);
                studentData.put("study_mode", studyMode);
                studentData.put("notifications", notifications ? 1 : 0);

            } catch (Exception e) {

                Toast.makeText(this,
                        "Could not prepare student information.",
                        Toast.LENGTH_LONG).show();

                return;
            }

            // Prevent multiple submissions
            btnSubmit.setEnabled(false);

            Toast.makeText(this,
                    "Submitting registration...",
                    Toast.LENGTH_SHORT).show();

            // Send student information to PHP server
            ApiClient.post("register.php", studentData,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(String response) {

                            btnSubmit.setEnabled(true);

                            try {
                                JSONObject result = new JSONObject(response);

                                if (result.optBoolean("success")) {

                                    // Save a local SQLite backup
                                    databaseHelper.insertStudent(
                                            name,
                                            regNo,
                                            email,
                                            gender,
                                            programme,
                                            studyMode,
                                            notifications
                                    );

                                    Toast.makeText(MainActivity.this,
                                            "Student registered successfully on the server!",
                                            Toast.LENGTH_LONG).show();

                                    // Clear registration form
                                    etName.setText("");
                                    etReg_No.setText("");
                                    etEmail.setText("");

                                    rgGender.clearCheck();
                                    rgStudyMode.clearCheck();

                                    spProgramme.setSelection(0);
                                    switchNotification.setChecked(false);

                                    // Open registered students screen
                                    startActivity(new Intent(
                                            MainActivity.this,
                                            StudentsActivity.class
                                    ));

                                } else {

                                    Toast.makeText(MainActivity.this,
                                            result.optString("message",
                                                    "Registration failed."),
                                            Toast.LENGTH_LONG).show();
                                }

                            } catch (Exception e) {

                                Toast.makeText(MainActivity.this,
                                        "Invalid response from server.",
                                        Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            btnSubmit.setEnabled(true);

                            Toast.makeText(MainActivity.this,
                                    "Server registration failed: " + error,
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });

        // View registered students without submitting
        btnViewStudents.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    StudentsActivity.class
            );

            startActivity(intent);
        });
    }
}
