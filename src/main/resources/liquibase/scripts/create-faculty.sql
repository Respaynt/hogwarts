-- liquibase formatted sql

-- changeset tim:create_faculty
CREATE TABLE faculty (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    color VARCHAR(100)
);
