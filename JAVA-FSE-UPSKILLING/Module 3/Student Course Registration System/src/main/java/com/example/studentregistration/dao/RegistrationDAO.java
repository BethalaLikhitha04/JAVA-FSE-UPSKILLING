package com.example.studentregistration.dao;

import com.example.studentregistration.db.DatabaseConnection;
import com.example.studentregistration.model.Course;
import com.example.studentregistration.model.Registration;
import com.example.studentregistration.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class RegistrationDAO {
    public int addStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (name, email, major) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, student.getName());
            statement.setString(2, student.getEmail());
            statement.setString(3, student.getMajor());
            statement.executeUpdate();
            return getGeneratedId(statement, "student");
        }
    }

    public List<Student> getStudents() throws SQLException {
        String sql = "SELECT id, name, email, major FROM students ORDER BY id";
        List<Student> students = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                students.add(new Student(results.getInt("id"), results.getString("name"),
                        results.getString("email"), results.getString("major")));
            }
        }
        return students;
    }

    public int addCourse(Course course) throws SQLException {
        String sql = "INSERT INTO courses (title, instructor, capacity) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, course.getTitle());
            statement.setString(2, course.getInstructor());
            statement.setInt(3, course.getCapacity());
            statement.executeUpdate();
            return getGeneratedId(statement, "course");
        }
    }

    public List<Course> getCourses() throws SQLException {
        String sql = "SELECT id, title, instructor, capacity FROM courses ORDER BY id";
        List<Course> courses = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                courses.add(new Course(results.getInt("id"), results.getString("title"),
                        results.getString("instructor"), results.getInt("capacity")));
            }
        }
        return courses;
    }

    public int registerStudent(int studentId, int courseId) throws SQLException {
        requirePositiveId(studentId, "Student ID");
        requirePositiveId(courseId, "Course ID");

        String courseSql = "SELECT capacity FROM courses WHERE id = ? FOR UPDATE";
        String countSql = "SELECT COUNT(*) FROM registrations "
                + "WHERE course_id = ? AND status = 'ACTIVE'";
        String insertSql = "INSERT INTO registrations (student_id, course_id, status) "
                + "VALUES (?, ?, 'ACTIVE')";

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int capacity;
                try (PreparedStatement courseStatement = connection.prepareStatement(courseSql)) {
                    courseStatement.setInt(1, courseId);
                    try (ResultSet course = courseStatement.executeQuery()) {
                        if (!course.next()) {
                            throw new IllegalArgumentException("Course " + courseId + " does not exist.");
                        }
                        capacity = course.getInt("capacity");
                    }
                }

                int activeRegistrations;
                try (PreparedStatement countStatement = connection.prepareStatement(countSql)) {
                    countStatement.setInt(1, courseId);
                    try (ResultSet count = countStatement.executeQuery()) {
                        count.next();
                        activeRegistrations = count.getInt(1);
                    }
                }
                if (activeRegistrations >= capacity) {
                    throw new IllegalArgumentException("This course has reached its enrollment capacity.");
                }

                try (PreparedStatement insertStatement = connection.prepareStatement(
                        insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    insertStatement.setInt(1, studentId);
                    insertStatement.setInt(2, courseId);
                    insertStatement.executeUpdate();
                    int registrationId = getGeneratedId(insertStatement, "registration");
                    connection.commit();
                    return registrationId;
                }
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void updateCourse(int courseId, Course course) throws SQLException {
        requirePositiveId(courseId, "Course ID");
        String lockSql = "SELECT capacity FROM courses WHERE id = ? FOR UPDATE";
        String countSql = "SELECT COUNT(*) FROM registrations "
                + "WHERE course_id = ? AND status = 'ACTIVE'";
        String updateSql = "UPDATE courses SET title = ?, instructor = ?, capacity = ? WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement lockStatement = connection.prepareStatement(lockSql)) {
                    lockStatement.setInt(1, courseId);
                    try (ResultSet existing = lockStatement.executeQuery()) {
                        if (!existing.next()) {
                            throw new IllegalArgumentException("Course " + courseId + " does not exist.");
                        }
                    }
                }

                try (PreparedStatement countStatement = connection.prepareStatement(countSql)) {
                    countStatement.setInt(1, courseId);
                    try (ResultSet count = countStatement.executeQuery()) {
                        count.next();
                        if (course.getCapacity() < count.getInt(1)) {
                            throw new IllegalArgumentException(
                                    "Capacity cannot be lower than the number of active registrations.");
                        }
                    }
                }

                try (PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
                    updateStatement.setString(1, course.getTitle());
                    updateStatement.setString(2, course.getInstructor());
                    updateStatement.setInt(3, course.getCapacity());
                    updateStatement.setInt(4, courseId);
                    updateStatement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void updateRegistrationStatus(int registrationId, Registration.Status status)
            throws SQLException {
        requirePositiveId(registrationId, "Registration ID");
        if (status == null) {
            throw new IllegalArgumentException("Registration status is required.");
        }
        String sql = "UPDATE registrations SET status = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            statement.setInt(2, registrationId);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "Registration " + registrationId + " does not exist.");
            }
        }
    }

    public List<Registration> getRegistrations() throws SQLException {
        String sql = "SELECT id, student_id, course_id, registered_at, status "
                + "FROM registrations ORDER BY id";
        List<Registration> registrations = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                Timestamp registeredAt = results.getTimestamp("registered_at");
                registrations.add(new Registration(results.getInt("id"),
                        results.getInt("student_id"), results.getInt("course_id"),
                        registeredAt.toLocalDateTime(),
                        Registration.Status.valueOf(results.getString("status"))));
            }
        }
        return registrations;
    }

    private static int getGeneratedId(PreparedStatement statement, String entityName)
            throws SQLException {
        try (ResultSet keys = statement.getGeneratedKeys()) {
            if (!keys.next()) {
                throw new SQLException("MySQL did not return the new " + entityName + " ID.");
            }
            return keys.getInt(1);
        }
    }

    private static void requirePositiveId(int id, String fieldName) {
        if (id <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero.");
        }
    }

    private static void rollback(Connection connection, Exception originalException)
            throws SQLException {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            originalException.addSuppressed(rollbackException);
        }
    }
}
