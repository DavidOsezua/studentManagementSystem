package com.unionsystems.sms.course;

import com.unionsystems.sms.student.StudentBasicDto;

import java.util.Set;
import java.util.stream.Collectors;

public record CourseResponseDto(
        Long id,
        String courseCode,
        String courseTitle,
        Set<StudentBasicDto> students
) {
    public static CourseResponseDto fromCourse(Courses course) {
        Set<StudentBasicDto> studentDtos = course.getStudents().stream()
                .map(StudentBasicDto::fromStudent)
                .collect(Collectors.toSet());

        return new CourseResponseDto(
                course.getId(),
                course.getCourseCode(),
                course.getCourseTitle(),
                studentDtos
        );
    }
}