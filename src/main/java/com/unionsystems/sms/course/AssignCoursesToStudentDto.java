package com.unionsystems.sms.course;

import java.util.List;

public record AssignCoursesToStudentDto(
        Integer studentId,
        List<Long> courseIds
) {}