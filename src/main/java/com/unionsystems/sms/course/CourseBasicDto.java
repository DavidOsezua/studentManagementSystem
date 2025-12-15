package com.unionsystems.sms.course;

public record CourseBasicDto(
        Long id,
        String courseCode,
        String courseTitle
) {
    public static CourseBasicDto fromCourse(Courses course) {
        return new CourseBasicDto(
                course.getId(),
                course.getCourseCode(),
                course.getCourseTitle()
        );
    }
}