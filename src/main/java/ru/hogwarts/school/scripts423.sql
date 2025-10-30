
SELECT s.name AS student_name, s.age, f.name AS faculty_name
FROM student s
JOIN faculties f ON s.faculty_id = f.id


SELECT s.name, s.age
FROM student s
JOIN avatar a ON s.id = a.student_id;