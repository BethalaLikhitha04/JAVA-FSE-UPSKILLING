CREATE DATABASE IF NOT EXISTS student_registration
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE student_registration;

CREATE TABLE IF NOT EXISTS students (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL,
    major VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_students_email (email),
    CONSTRAINT chk_students_name CHECK (CHAR_LENGTH(TRIM(name)) > 0),
    CONSTRAINT chk_students_major CHECK (CHAR_LENGTH(TRIM(major)) > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS courses (
    id INT NOT NULL AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    instructor VARCHAR(100) NOT NULL,
    capacity INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_courses_capacity CHECK (capacity > 0),
    CONSTRAINT chk_courses_title CHECK (CHAR_LENGTH(TRIM(title)) > 0),
    CONSTRAINT chk_courses_instructor CHECK (CHAR_LENGTH(TRIM(instructor)) > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS registrations (
    id INT NOT NULL AUTO_INCREMENT,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    registered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ENUM('ACTIVE', 'CANCELLED') NOT NULL DEFAULT 'ACTIVE',
    PRIMARY KEY (id),
    UNIQUE KEY uq_registrations_student_course (student_id, course_id),
    KEY idx_registrations_course_status (course_id, status),
    CONSTRAINT fk_registrations_student FOREIGN KEY (student_id)
        REFERENCES students (id) ON DELETE CASCADE,
    CONSTRAINT fk_registrations_course FOREIGN KEY (course_id)
        REFERENCES courses (id) ON DELETE CASCADE
) ENGINE=InnoDB;

DELIMITER //

CREATE TRIGGER registrations_capacity_before_insert
BEFORE INSERT ON registrations
FOR EACH ROW
BEGIN
    DECLARE course_capacity INT DEFAULT NULL;
    DECLARE active_count INT DEFAULT 0;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET course_capacity = NULL;

    IF NEW.status = 'ACTIVE' THEN
        SELECT capacity INTO course_capacity
        FROM courses
        WHERE id = NEW.course_id
        FOR UPDATE;

        IF course_capacity IS NULL THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Course does not exist';
        END IF;

        SELECT COUNT(*) INTO active_count
        FROM registrations
        WHERE course_id = NEW.course_id AND status = 'ACTIVE';

        IF active_count >= course_capacity THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Course enrollment capacity reached';
        END IF;
    END IF;
END//

CREATE TRIGGER registrations_capacity_before_update
BEFORE UPDATE ON registrations
FOR EACH ROW
BEGIN
    DECLARE course_capacity INT DEFAULT NULL;
    DECLARE active_count INT DEFAULT 0;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET course_capacity = NULL;

    IF NEW.status = 'ACTIVE'
       AND (OLD.status <> 'ACTIVE' OR NEW.course_id <> OLD.course_id) THEN
        SELECT capacity INTO course_capacity
        FROM courses
        WHERE id = NEW.course_id
        FOR UPDATE;

        IF course_capacity IS NULL THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Course does not exist';
        END IF;

        SELECT COUNT(*) INTO active_count
        FROM registrations
        WHERE course_id = NEW.course_id AND status = 'ACTIVE';

        IF active_count >= course_capacity THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Course enrollment capacity reached';
        END IF;
    END IF;
END//

CREATE TRIGGER courses_capacity_before_update
BEFORE UPDATE ON courses
FOR EACH ROW
BEGIN
    DECLARE active_count INT DEFAULT 0;

    SELECT COUNT(*) INTO active_count
    FROM registrations
    WHERE course_id = OLD.id AND status = 'ACTIVE';

    IF NEW.capacity < active_count THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Capacity cannot be lower than active enrollments';
    END IF;
END//

DELIMITER ;

INSERT IGNORE INTO students (id, name, email, major) VALUES
    (1, 'Rohan Verma', 'rohan.verma@example.edu', 'Computer Science'),
    (2, 'Ananya Rao', 'ananya.rao@example.edu', 'Information Systems');

INSERT IGNORE INTO courses (id, title, instructor, capacity) VALUES
    (1, 'Introduction to Databases', 'Sample Instructor', 30),
    (2, 'Object-Oriented Programming', 'Demo Faculty', 25);

INSERT IGNORE INTO registrations (id, student_id, course_id, status) VALUES
    (1, 1, 1, 'ACTIVE'),
    (2, 2, 2, 'ACTIVE');
