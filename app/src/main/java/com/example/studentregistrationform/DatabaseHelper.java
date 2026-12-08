package com.example.studentregistrationform;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME =
            "student_registrationform.db";

    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_STUDENTS = "students";

    private static DatabaseHelper instance;
    private SQLiteDatabase mDatabase;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
            // Open database connection immediately so Database Inspector keeps it alive
            instance.getWritableDatabase();
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        setWriteAheadLoggingEnabled(true);
    }

    @Override
    public synchronized SQLiteDatabase getWritableDatabase() {
        if (mDatabase == null || !mDatabase.isOpen()) {
            mDatabase = super.getWritableDatabase();
        }
        return mDatabase;
    }

    @Override
    public synchronized SQLiteDatabase getReadableDatabase() {
        if (mDatabase == null || !mDatabase.isOpen()) {
            mDatabase = super.getReadableDatabase();
        }
        return mDatabase;
    }

    // Create database table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_STUDENTS + " (" +
                "student_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "full_name TEXT NOT NULL, " +
                "registration_number TEXT NOT NULL UNIQUE, " +
                "email TEXT NOT NULL, " +
                "gender TEXT NOT NULL, " +
                "programme TEXT NOT NULL, " +
                "study_mode TEXT NOT NULL, " +
                "notifications INTEGER NOT NULL" +
                ")";

        db.execSQL(createTable);
    }

    // Upgrade database
    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        // Database upgrade instructions can be added here later.
    }

    // Insert student information
    public boolean insertStudent(
            String name,
            String registrationNumber,
            String email,
            String gender,
            String programme,
            String studyMode,
            boolean notifications
    ) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("full_name", name);
        values.put("registration_number", registrationNumber);
        values.put("email", email);
        values.put("gender", gender);
        values.put("programme", programme);
        values.put("study_mode", studyMode);
        values.put("notifications", notifications ? 1 : 0);

        long result = db.insert(TABLE_STUDENTS, null, values);

        return result != -1;
    }

    // Retrieve all registered students
    public ArrayList<String> getAllStudents() {

        ArrayList<String> students = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_STUDENTS +
                        " ORDER BY student_id DESC",
                null
        );

        if (cursor.moveToFirst()) {

            do {

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow("full_name"));

                String regNo = cursor.getString(
                        cursor.getColumnIndexOrThrow("registration_number"));

                String email = cursor.getString(
                        cursor.getColumnIndexOrThrow("email"));

                String gender = cursor.getString(
                        cursor.getColumnIndexOrThrow("gender"));

                String programme = cursor.getString(
                        cursor.getColumnIndexOrThrow("programme"));

                String studyMode = cursor.getString(
                        cursor.getColumnIndexOrThrow("study_mode"));

                int notificationValue = cursor.getInt(
                        cursor.getColumnIndexOrThrow("notifications"));

                String notificationStatus =
                        notificationValue == 1 ? "Enabled" : "Disabled";

                students.add(
                        "Name: " + name +
                                "\nRegistration Number: " + regNo +
                                "\nEmail: " + email +
                                "\nGender: " + gender +
                                "\nProgramme: " + programme +
                                "\nStudy Mode: " + studyMode +
                                "\nNotifications: " + notificationStatus
                );

            } while (cursor.moveToNext());
        }

        cursor.close();

        return students;
    }

    // Search students by name or registration number
    public ArrayList<String> searchStudents(String keyword) {

        ArrayList<String> students = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_STUDENTS +
                        " WHERE full_name LIKE ? OR registration_number LIKE ?" +
                        " ORDER BY student_id DESC",
                new String[]{"%" + keyword + "%", "%" + keyword + "%"}
        );

        if (cursor.moveToFirst()) {

            do {

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow("full_name"));

                String regNo = cursor.getString(
                        cursor.getColumnIndexOrThrow("registration_number"));

                String email = cursor.getString(
                        cursor.getColumnIndexOrThrow("email"));

                String gender = cursor.getString(
                        cursor.getColumnIndexOrThrow("gender"));

                String programme = cursor.getString(
                        cursor.getColumnIndexOrThrow("programme"));

                String studyMode = cursor.getString(
                        cursor.getColumnIndexOrThrow("study_mode"));

                int notificationValue = cursor.getInt(
                        cursor.getColumnIndexOrThrow("notifications"));

                String notificationStatus =
                        notificationValue == 1 ? "Enabled" : "Disabled";

                students.add(
                        "Name: " + name +
                                "\nRegistration Number: " + regNo +
                                "\nEmail: " + email +
                                "\nGender: " + gender +
                                "\nProgramme: " + programme +
                                "\nStudy Mode: " + studyMode +
                                "\nNotifications: " + notificationStatus
                );

            } while (cursor.moveToNext());
        }

        cursor.close();

        return students;
    }

    // Delete a student using their registration number
    public boolean deleteStudent(String registrationNumber) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_STUDENTS,
                "registration_number = ?",
                new String[]{registrationNumber}
        );

        return result > 0;
    }

    // Update existing student information
    public boolean updateStudent(
            String registrationNumber,
            String name,
            String email,
            String gender,
            String programme,
            String studyMode,
            boolean notifications
    ) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("full_name", name);
        values.put("email", email);
        values.put("gender", gender);
        values.put("programme", programme);
        values.put("study_mode", studyMode);
        values.put("notifications", notifications ? 1 : 0);

        int result = db.update(
                TABLE_STUDENTS,
                values,
                "registration_number = ?",
                new String[]{registrationNumber}
        );

        return result > 0;
    }

    // Retrieve one student using registration number
    public ContentValues getStudentByRegistrationNumber(
            String registrationNumber) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_STUDENTS,
                null,
                "registration_number = ?",
                new String[]{registrationNumber},
                null,
                null,
                null
        );

        ContentValues student = null;

        if (cursor.moveToFirst()) {

            student = new ContentValues();

            student.put("full_name",
                    cursor.getString(cursor.getColumnIndexOrThrow("full_name")));

            student.put("registration_number",
                    cursor.getString(cursor.getColumnIndexOrThrow("registration_number")));

            student.put("email",
                    cursor.getString(cursor.getColumnIndexOrThrow("email")));

            student.put("gender",
                    cursor.getString(cursor.getColumnIndexOrThrow("gender")));

            student.put("programme",
                    cursor.getString(cursor.getColumnIndexOrThrow("programme")));

            student.put("study_mode",
                    cursor.getString(cursor.getColumnIndexOrThrow("study_mode")));

            student.put("notifications",
                    cursor.getInt(cursor.getColumnIndexOrThrow("notifications")));
        }

        cursor.close();

        return student;
    }

}
