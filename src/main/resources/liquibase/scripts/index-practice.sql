-- liquibase formatted sql

-- changeset tim:1
CREATE INDEX idx_student_name ON students_new (name);

-- changeset tim:2
CREATE INDEX idx_faculty_name_color ON faculty_new (name, color);