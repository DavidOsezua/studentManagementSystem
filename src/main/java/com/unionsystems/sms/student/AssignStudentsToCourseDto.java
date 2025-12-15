package com.unionsystems.sms.student;

import java.util.List;

public record AssignStudentsToCourseDto(
        Long courseId,
        List<Integer> studentIds
) {}