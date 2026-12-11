package com.example.studentregistration;

import com.example.studentregistration.dao.RegistrationDAO;
import com.example.studentregistration.model.Course;
import com.example.studentregistration.model.Registration;
import com.example.studentregistration.model.Student;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private final Scanner scanner = new Scanner(System.in);
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        System.out.println("Student Course Registration System");
        boolean running = true;
        while (running) {
            printMenu();
            if (!scanner.hasNextLine()) {
                System.out.println();
                System.out.println("Input ended. Goodbye.");
                break;
            }
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        addStudent();
                        break;
                    case "2":
                        printStudents(registrationDAO.getStudents());
                        break;
                    case "3":
                        addCourse();
                        break;
                    case "4":
                        printCourses(registrationDAO.getCourses());
                        break;
                    case "5":
                        registerStudent();
                        break;
                    case "6":
                        updateCourse();
                        break;
                    case "7":
                        updateRegistrationStatus();
                        break;
                    case "8":
                        printRegistrations(registrationDAO.getRegistrations());
                        break;
                    case "0":
                        running = false;
                        System.out.println("Goodbye.");
                        break;
                    default:
                        System.out.println("Choose a menu option from 0 to 8.");
                }
            } catch (SQLException exception) {
                System.err.println("Database operation failed: " + exception.getMessage());
            } catch (IllegalArgumentException exception) {
                System.err.println("Input or operation error: " + exception.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1. Add student");
        System.out.println("2. View students");
        System.out.println("3. Add course");
        System.out.println("4. View courses");
        System.out.println("5. Register student for a course");
        System.out.println("6. Update course details");
        System.out.println("7. Update registration status");
        System.out.println("8. View registrations");
        System.out.println("0. Exit");
        System.out.print("Select an option: ");
    }

    private void addStudent() throws SQLException {
        String name = prompt("Name: ");
        String email = prompt("Email: ");
        String major = prompt("Major: ");
        int id = registrationDAO.addStudent(new Student(name, email, major));
        System.out.println("Student added with ID " + id + ".");
    }

    private void addCourse() throws SQLException {
        String title = prompt("Course title: ");
        String instructor = prompt("Instructor: ");
        int capacity = readPositiveInt("Capacity: ");
        int id = registrationDAO.addCourse(new Course(title, instructor, capacity));
        System.out.println("Course added with ID " + id + ".");
    }

    private void registerStudent() throws SQLException {
        int studentId = readPositiveInt("Student ID: ");
        int courseId = readPositiveInt("Course ID: ");
        int registrationId = registrationDAO.registerStudent(studentId, courseId);
        System.out.println("Registration created with ID " + registrationId + ".");
    }

    private void updateCourse() throws SQLException {
        int courseId = readPositiveInt("Course ID to update: ");
        String title = prompt("New course title: ");
        String instructor = prompt("New instructor: ");
        int capacity = readPositiveInt("New capacity: ");
        registrationDAO.updateCourse(courseId, new Course(title, instructor, capacity));
        System.out.println("Course updated.");
    }

    private void updateRegistrationStatus() throws SQLException {
        int registrationId = readPositiveInt("Registration ID: ");
        String value = prompt("Status (ACTIVE or CANCELLED): ").toUpperCase();
        Registration.Status status;
        try {
            status = Registration.Status.valueOf(value);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Status must be ACTIVE or CANCELLED.");
        }
        registrationDAO.updateRegistrationStatus(registrationId, status);
        System.out.println("Registration status updated.");
    }

    private void printStudents(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        for (Student student : students) {
            System.out.println(student);
        }
    }

    private void printCourses(List<Course> courses) {
        if (courses.isEmpty()) {
            System.out.println("No courses found.");
            return;
        }
        for (Course course : courses) {
            System.out.println(course);
        }
    }

    private void printRegistrations(List<Registration> registrations) {
        if (registrations.isEmpty()) {
            System.out.println("No registrations found.");
            return;
        }
        for (Registration registration : registrations) {
            System.out.println(registration);
        }
    }

    private String prompt(String label) {
        System.out.print(label);
        return scanner.nextLine().trim();
    }

    private int readPositiveInt(String label) {
        String value = prompt(label);
        try {
            int parsed = Integer.parseInt(value);
            if (parsed <= 0) {
                throw new NumberFormatException("not positive");
            }
            return parsed;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(label.trim() + " must be a positive whole number.");
        }
    }
}
