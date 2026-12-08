package com.example.studentregistrationform;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    Button btnDashboardRegister;
    Button btnDashboardViewStudents;
    Button btnDashboardSearch;
    Button btnViewAllStudents;

    TextView tvTotalStudents;
    TextView tvNewRegistrations;
    TextView tvNoRecentStudents;

    LinearLayout recentStudentsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Connect dashboard views
        btnDashboardRegister = findViewById(R.id.btnDashboardRegister);
        btnDashboardViewStudents = findViewById(R.id.btnDashboardViewStudents);
        btnDashboardSearch = findViewById(R.id.btnDashboardSearch);
        btnViewAllStudents = findViewById(R.id.btnViewAllStudents);

        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        tvNewRegistrations = findViewById(R.id.tvNewRegistrations);

        recentStudentsContainer =
                findViewById(R.id.recentStudentsContainer);

        tvNoRecentStudents =
                findViewById(R.id.tvNoRecentStudents);

        // Register Student button
        btnDashboardRegister.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    MainActivity.class
            );
            startActivity(intent);
        });

        // View Students button
        btnDashboardViewStudents.setOnClickListener(v -> {
            openStudentsScreen(false);
        });

        // Search Students button
        btnDashboardSearch.setOnClickListener(v -> {
            openStudentsScreen(true);
        });

        // View All Students button
        btnViewAllStudents.setOnClickListener(v -> {
            openStudentsScreen(false);
        });

        // Connect Bottom Navigation
        TextView navHome = findViewById(R.id.navHome);
        TextView navRegister = findViewById(R.id.navRegister);
        TextView navStudents = findViewById(R.id.navStudents);
        TextView navSettings = findViewById(R.id.navSettings);

        // Home navigation
        navHome.setOnClickListener(v -> {
            // Already on the dashboard
        });

        // Register navigation
        navRegister.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    MainActivity.class
            );
            startActivity(intent);
        });

        // Students navigation
        navStudents.setOnClickListener(v -> {
            openStudentsScreen(false);
        });

        // Settings navigation
        navSettings.setOnClickListener(v -> {
            Toast.makeText(
                    DashboardActivity.this,
                    "Settings screen coming soon.",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Load dashboard information
        loadDashboardStatistics();
    }

    private void openStudentsScreen(boolean openSearch) {

        Intent intent = new Intent(
                DashboardActivity.this,
                StudentsActivity.class
        );

        if (openSearch) {
            intent.putExtra("open_search", true);
        }

        startActivity(intent);
    }

    private void loadDashboardStatistics() {

        tvTotalStudents.setText("...");
        tvNewRegistrations.setText("...");

        ApiClient.get("get_students.php", new ApiClient.ApiCallback() {

            @Override
            public void onSuccess(String response) {

                try {
                    JSONObject result = new JSONObject(response);

                    if (!result.optBoolean("success")) {
                        showStatisticsError();
                        return;
                    }

                    JSONArray students =
                            result.getJSONArray("students");

                    int totalStudents = students.length();
                    int registeredToday = 0;

                    String today = new SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.getDefault()
                    ).format(new Date());

                    for (int i = 0; i < students.length(); i++) {

                        JSONObject student =
                                students.getJSONObject(i);

                        String createdAt =
                                student.optString("created_at", "");

                        if (createdAt.length() >= 10 &&
                                createdAt.substring(0, 10).equals(today)) {

                            registeredToday++;
                        }
                    }

                    // Update statistics
                    tvTotalStudents.setText(
                            String.valueOf(totalStudents)
                    );

                    tvNewRegistrations.setText(
                            String.valueOf(registeredToday)
                    );

                    // Display recent registrations
                    displayRecentRegistrations(students);

                } catch (Exception e) {
                    showStatisticsError();
                }
            }

            @Override
            public void onError(String error) {
                showStatisticsError();
            }
        });
    }

    private void displayRecentRegistrations(JSONArray students) {

        recentStudentsContainer.removeAllViews();

        if (students.length() == 0) {
            recentStudentsContainer.addView(tvNoRecentStudents);
            return;
        }

        // Display a maximum of five recent students
        int limit = Math.min(students.length(), 5);

        for (int i = 0; i < limit; i++) {

            try {
                JSONObject student = students.getJSONObject(i);

                String name =
                        student.optString("full_name", "Unknown");

                String registrationNumber =
                        student.optString("registration_number", "N/A");

                String programme =
                        student.optString("programme", "N/A");

                String createdAt =
                        student.optString("created_at", "");

                String registrationDate = "Not available";

                if (createdAt.length() >= 10) {
                    registrationDate = createdAt.substring(0, 10);
                }

                // Create student item
                LinearLayout studentItem = new LinearLayout(this);

                studentItem.setOrientation(LinearLayout.VERTICAL);
                studentItem.setPadding(8, 14, 8, 14);

                // Student name
                TextView tvName = new TextView(this);

                tvName.setText(name);
                tvName.setTextSize(16);
                tvName.setTextColor(
                        android.graphics.Color.parseColor("#123B63")
                );
                tvName.setTypeface(null, Typeface.BOLD);

                studentItem.addView(tvName);

                // Registration number
                TextView tvRegistration = new TextView(this);

                tvRegistration.setText(
                        "Registration No: " + registrationNumber
                );

                tvRegistration.setTextSize(13);
                tvRegistration.setTextColor(
                        android.graphics.Color.parseColor("#555555")
                );

                LinearLayout.LayoutParams registrationParams =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );

                registrationParams.topMargin = 5;

                studentItem.addView(
                        tvRegistration,
                        registrationParams
                );

                // Programme
                TextView tvProgramme = new TextView(this);

                tvProgramme.setText("Programme: " + programme);
                tvProgramme.setTextSize(13);
                tvProgramme.setTextColor(
                        android.graphics.Color.parseColor("#555555")
                );

                studentItem.addView(tvProgramme);

                // Registration date
                TextView tvDate = new TextView(this);

                tvDate.setText(
                        "Registered: " + registrationDate
                );

                tvDate.setTextSize(12);
                tvDate.setTextColor(
                        android.graphics.Color.parseColor("#8064B5")
                );

                studentItem.addView(tvDate);

                recentStudentsContainer.addView(studentItem);

                // Add divider between students
                if (i < limit - 1) {

                    View divider = new View(this);

                    divider.setBackgroundColor(
                            android.graphics.Color.parseColor("#E5E1ED")
                    );

                    LinearLayout.LayoutParams dividerParams =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    1
                            );

                    recentStudentsContainer.addView(
                            divider,
                            dividerParams
                    );
                }

            } catch (Exception e) {
                Toast.makeText(
                        this,
                        "Unable to display a student record.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }

    private void showStatisticsError() {

        tvTotalStudents.setText("--");
        tvNewRegistrations.setText("--");

        recentStudentsContainer.removeAllViews();
        recentStudentsContainer.addView(tvNoRecentStudents);

        Toast.makeText(
                DashboardActivity.this,
                "Unable to load dashboard information. Check your server connection.",
                Toast.LENGTH_LONG
        ).show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (tvTotalStudents != null) {
            loadDashboardStatistics();
        }
    }
}
