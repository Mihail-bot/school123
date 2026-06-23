select * from student;

select * from student where age >9 and age<20;

select student.name from student;

select student.name from student where name LIKE ('%o%');

select  student.name from student where age<student.id;

select student.* from student order by age