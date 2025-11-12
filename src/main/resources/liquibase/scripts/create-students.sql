-- liquibase formatted sql

-- changeset tim:create_students
CREATE TABLE students_new (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    age INT
);
