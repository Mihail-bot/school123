SELECT s.name, s.age, f.name AS faculty_name
FROM Student s
         JOIN Faculty f ON s.faculty_id = f.id;

-- 2. Студенты, у которых есть аватарки (поле avatar не NULL)
SELECT s.*
FROM Student s
WHERE s.avatar IS NOT NULL;