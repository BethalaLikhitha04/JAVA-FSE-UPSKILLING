package com.example.studentregistration.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Registration {
    public enum Status {
        ACTIVE,
        CANCELLED
    }

    private int id;
    private int studentId;
    private int courseId;
    private LocalDateTime registeredAt;
    private Status status;

    public Registration(int id, int studentId, int courseId,
                        LocalDateTime registeredAt, Status status) {
        setId(id);
        setStudentId(studentId);
        setCourseId(courseId);
        setRegisteredAt(registeredAt);
        setStatus(status);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Registration ID must be greater than zero.");
        }
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        if (studentId <= 0) {
            throw new IllegalArgumentException("Student ID must be greater than zero.");
        }
        this.studentId = studentId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        if (courseId <= 0) {
            throw new IllegalArgumentException("Course ID must be greater than zero.");
        }
        this.courseId = courseId;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.registeredAt = Objects.requireNonNull(registeredAt, "Registration time is required.");
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = Objects.requireNonNull(status, "Registration status is required.");
    }

    @Override
    public String toString() {
        return "Registration{id=" + id + ", studentId=" + studentId + ", courseId="
                + courseId + ", registeredAt=" + registeredAt + ", status=" + status + "}";
    }
}
