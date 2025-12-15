package com.unionsystems.sms.student;

import com.unionsystems.sms.student.StudentDto;

import java.util.List;

public record BulkStudentDto(
        List<StudentDto> students
) {}