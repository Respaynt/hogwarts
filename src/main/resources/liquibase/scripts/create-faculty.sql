-- liquibase formatted sql

-- changeset tim:create_faculty
CREATE TABLE faculty_new (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    color VARCHAR(100)
);
