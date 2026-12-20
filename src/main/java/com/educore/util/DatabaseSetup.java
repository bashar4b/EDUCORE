package com.educore.util;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseSetup {

    public static void createTables() {
        String studentsSql = "CREATE TABLE IF NOT EXISTS students ("
                + "student_id TEXT PRIMARY KEY, "
                + "first_name TEXT NOT NULL, "
                + "last_name TEXT NOT NULL, "
                + "email TEXT NOT NULL, "
                + "phone TEXT NOT NULL, "
                + "class_name TEXT NOT NULL)";

        String teachersSql = "CREATE TABLE IF NOT EXISTS teachers ("
                + "teacher_id TEXT PRIMARY KEY, "
                + "first_name TEXT NOT NULL, "
                + "last_name TEXT NOT NULL, "
                + "email TEXT NOT NULL, "
                + "phone TEXT NOT NULL, "
                + "subject TEXT NOT NULL)";

        String parentsSql = "CREATE TABLE IF NOT EXISTS parents ("
                + "parent_id TEXT PRIMARY KEY, "
                + "first_name TEXT NOT NULL, "
                + "last_name TEXT NOT NULL, "
                + "email TEXT NOT NULL, "
                + "phone TEXT NOT NULL)";

        String linkSql = "CREATE TABLE IF NOT EXISTS parent_students ("
                + "parent_id TEXT NOT NULL, "
                + "student_id TEXT NOT NULL, "
                + "PRIMARY KEY (parent_id, student_id))";

        String adminsSql = "CREATE TABLE IF NOT EXISTS admins ("
                + "admin_id TEXT PRIMARY KEY, "
                + "first_name TEXT NOT NULL, "
                + "last_name TEXT NOT NULL, "
                + "email TEXT NOT NULL, "
                + "phone TEXT NOT NULL)";

        String classroomsSql = "CREATE TABLE IF NOT EXISTS classrooms ("
                + "class_id TEXT PRIMARY KEY, "
                + "name TEXT NOT NULL)";

        String subjectsSql = "CREATE TABLE IF NOT EXISTS subjects ("
                + "subject_id TEXT PRIMARY KEY, "
                + "name TEXT NOT NULL)";

        String schedulesSql = "CREATE TABLE IF NOT EXISTS schedules ("
                + "schedule_id TEXT PRIMARY KEY, "
                + "class_id TEXT NOT NULL, "
                + "subject_id TEXT NOT NULL, "
                + "teacher_id TEXT NOT NULL, "
                + "day TEXT NOT NULL, "
                + "start_time TEXT NOT NULL, "
                + "end_time TEXT NOT NULL)";

        String homeworkSql = "CREATE TABLE IF NOT EXISTS homework ("
                + "homework_id TEXT PRIMARY KEY, "
                + "class_id TEXT NOT NULL, "
                + "subject_id TEXT NOT NULL, "
                + "teacher_id TEXT NOT NULL, "
                + "title TEXT NOT NULL, "
                + "description TEXT NOT NULL, "
                + "due_date TEXT NOT NULL)";

        String examsSql = "CREATE TABLE IF NOT EXISTS exams ("
                + "exam_id TEXT PRIMARY KEY, "
                + "class_id TEXT NOT NULL, "
                + "subject_id TEXT NOT NULL, "
                + "title TEXT NOT NULL, "
                + "exam_date TEXT NOT NULL, "
                + "max_score REAL NOT NULL)";

        String gradesSql = "CREATE TABLE IF NOT EXISTS grades ("
                + "grade_id TEXT PRIMARY KEY, "
                + "exam_id TEXT NOT NULL, "
                + "student_id TEXT NOT NULL, "
                + "score REAL NOT NULL, "
                + "UNIQUE (exam_id, student_id))";

        String attendanceSql = "CREATE TABLE IF NOT EXISTS attendance ("
                + "attendance_id TEXT PRIMARY KEY, "
                + "student_id TEXT NOT NULL, "
                + "date TEXT NOT NULL, "
                + "status TEXT NOT NULL, "
                + "UNIQUE (student_id, date))";

        // ===== الجداول الجديدة =====

        String gateLogsSql = "CREATE TABLE IF NOT EXISTS gate_logs ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "student_id TEXT NOT NULL, "
                + "event_type TEXT NOT NULL, "
                + "event_time TEXT NOT NULL)";

        String earlyDeparturesSql = "CREATE TABLE IF NOT EXISTS early_departures ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "student_id TEXT NOT NULL, "
                + "reason TEXT NOT NULL, "
                + "departure_time TEXT NOT NULL, "
                + "status TEXT NOT NULL)";

        String notificationsSql = "CREATE TABLE IF NOT EXISTS notifications ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "parent_id TEXT NOT NULL, "
                + "message TEXT NOT NULL, "
                + "created_at TEXT NOT NULL, "
                + "is_read INTEGER NOT NULL DEFAULT 0)";

        String teacherEvaluationsSql = "CREATE TABLE IF NOT EXISTS teacher_evaluations ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "teacher_id TEXT NOT NULL, "
                + "score INTEGER NOT NULL, "
                + "comment TEXT NOT NULL DEFAULT '', "
                + "evaluation_date TEXT NOT NULL)";

        String userAccountsSql = "CREATE TABLE IF NOT EXISTS user_accounts ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL UNIQUE, "
                + "password_hash TEXT NOT NULL, "
                + "role TEXT NOT NULL, "
                + "person_id TEXT NOT NULL)";

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(studentsSql);
            statement.execute(teachersSql);
            statement.execute(parentsSql);
            statement.execute(linkSql);
            statement.execute(adminsSql);
            statement.execute(classroomsSql);
            statement.execute(subjectsSql);
            statement.execute(schedulesSql);
            statement.execute(homeworkSql);
            statement.execute(examsSql);
            statement.execute(gradesSql);
            statement.execute(attendanceSql);

            statement.execute(gateLogsSql);
            statement.execute(earlyDeparturesSql);
            statement.execute(notificationsSql);
            statement.execute(teacherEvaluationsSql);
            statement.execute(userAccountsSql);
        } catch (SQLException e) {
            throw new RuntimeException("Cannot create tables", e);
        }
    }
}