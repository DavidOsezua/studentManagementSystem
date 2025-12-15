package com.unionsystems.sms.student;

import com.unionsystems.sms.course.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;

@Service
public class StudentMapper {

    private final CourseRepository courseRepository;

    public StudentMapper(CourseRepository courseRepository){
        this.courseRepository = courseRepository;
    }

    public Student toStudent(StudentDto dto){
        var student = new Student();
        student.setFirstName(dto.firstName());
        student.setLastName(dto.lastName());
        student.setEmail(dto.email());
        student.setMatNumber(dto.matNumber());

        var courses = new HashSet<>(courseRepository.findAllById(dto.courseIds()));
        student.setCourses(courses);

        return student;
    }
}