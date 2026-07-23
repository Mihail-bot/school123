ALTER TABLE Student
    ADD CONSTRAINT student_age_min CHECK (age >= 16);

-- Имена студентов уникальны и не могут быть NULL
ALTER TABLE Student
    ADD CONSTRAINT student_name_unique UNIQUE (name);

ALTER TABLE Student
    ALTER COLUMN name SET NOT NULL;

-- При создании студента без указания возраста автоматически ставится 20
ALTER TABLE Student
    ALTER COLUMN age SET DEFAULT 20;

-- Пара (название факультета, цвет) должна быть уникальной
ALTER TABLE Faculty
    ADD CONSTRAINT faculty_name_color_unique UNIQUE (name, color);