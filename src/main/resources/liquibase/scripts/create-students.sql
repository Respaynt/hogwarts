-- liquibase formatted sql

-- changeset tim:create_students
CREATE TABLE students (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    age INT
);
