package com.unionsystems.sms.student;

import com.unionsystems.sms.course.CourseBasicDto;

import java.util.Set;
import java.util.stream.Collectors;

public record StudentResponseDto(
        Integer id,
        String firstName,
        String lastName,
        String email,
        String matNumber,
        Integer age,
        Set<CourseBasicDto> courses
) {
    public static StudentResponseDto fromStudent(Student student) {
        Set<CourseBasicDto> courseDtos = student.getCourses().stream()
                .map(CourseBasicDto::fromCourse)
                .collect(Collectors.toSet());

        return new StudentResponseDto(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getMatNumber(),
                student.getAge(),
                courseDtos
        );
    }
}