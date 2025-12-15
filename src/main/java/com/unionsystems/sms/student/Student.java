package com.unionsystems.sms.student;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.unionsystems.sms.course.Courses;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "Student", uniqueConstraints = @UniqueConstraint(name = "EMAIL_AND_MATNUMBER_UNQ", columnNames = {"EMAIL","MAT_NUMBER"}))
public class Student {

    @Id
    @GeneratedValue
    @EqualsAndHashCode.Include
    private Integer id;

    private String firstName;

    private String lastName;

    @Column(unique = true, name = "EMAIL")
    private String email;

    @Column(name ="MAT_NUMBER", unique = true)
    private String matNumber;

    private Integer age;

    @JsonIgnore
    @ManyToMany
    @JoinTable(
            name = "student_courses",
            joinColumns = @JoinColumn(name="student_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id")
    )
    private Set<Courses> courses = new HashSet<>();
}