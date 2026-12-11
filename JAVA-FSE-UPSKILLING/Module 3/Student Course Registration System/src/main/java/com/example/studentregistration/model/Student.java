package com.example.studentregistration.model;

import java.util.regex.Pattern;

public class Student {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private int id;
    private String name;
    private String email;
    private String major;

    public Student(String name, String email, String major) {
        this(0, name, email, major);
    }

    public Student(int id, String name, String email, String major) {
        setId(id);
        setName(name);
        setEmail(email);
        setMajor(major);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("Student ID cannot be negative.");
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireText(name, "Student name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        String normalizedEmail = requireText(email, "Student email");
        if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        this.email = normalizedEmail;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = requireText(major, "Student major");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "', email='" + email
                + "', major='" + major + "'}";
    }
}
