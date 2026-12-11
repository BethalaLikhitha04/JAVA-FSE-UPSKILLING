package com.example.studentregistration.model;

public class Course {
    private int id;
    private String title;
    private String instructor;
    private int capacity;

    public Course(String title, String instructor, int capacity) {
        this(0, title, instructor, capacity);
    }

    public Course(int id, String title, String instructor, int capacity) {
        setId(id);
        setTitle(title);
        setInstructor(instructor);
        setCapacity(capacity);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("Course ID cannot be negative.");
        }
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = requireText(title, "Course title");
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = requireText(instructor, "Instructor");
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Course capacity must be greater than zero.");
        }
        this.capacity = capacity;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return "Course{id=" + id + ", title='" + title + "', instructor='"
                + instructor + "', capacity=" + capacity + "}";
    }
}
