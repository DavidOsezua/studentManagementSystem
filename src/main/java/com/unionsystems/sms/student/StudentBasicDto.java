package com.unionsystems.sms.student;

public record StudentBasicDto(
        Integer id,
        String firstName,
        String lastName,
        String email,
        String matNumber,
        Integer age
) {
    public static StudentBasicDto fromStudent(Student student) {
        return new StudentBasicDto(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getMatNumber(),
                student.getAge()
        );
    }
}