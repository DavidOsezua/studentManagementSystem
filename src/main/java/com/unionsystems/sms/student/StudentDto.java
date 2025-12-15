package com.unionsystems.sms.student;

import java.util.Set;

public record StudentDto(
        String firstName,
        String lastName,
        String email,
        String matNumber,
        Set<Long> courseIds
) {}