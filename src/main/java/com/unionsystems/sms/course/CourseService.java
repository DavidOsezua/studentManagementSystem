package com.unionsystems.sms.course;

import com.unionsystems.sms.student.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    public CourseService(CourseRepository courseRepository, StudentRepository studentRepository) {
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
    }

    public CourseResponseDto createCourse(CourseDto dto) {
        Courses course = new Courses();
        course.setCourseCode(dto.courseCode());
        course.setCourseTitle(dto.courseTitle());

        Courses savedCourse = courseRepository.save(course);
        return CourseResponseDto.fromCourse(savedCourse);
    }

    @Transactional
    public CourseResponseDto assignStudentsToCourse(AssignStudentsToCourseDto dto) {
        Courses course = courseRepository.findById(dto.courseId())
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + dto.courseId()));

        List<Student> students = studentRepository.findAllById(dto.studentIds());

        if (students.size() != dto.studentIds().size()) {
            throw new RuntimeException("Some student IDs were not found");
        }

        for (Student student : students) {
            student.getCourses().add(course);
            course.getStudents().add(student);
        }

        studentRepository.saveAll(students);
        Courses updatedCourse = courseRepository.save(course);

        return CourseResponseDto.fromCourse(updatedCourse);
    }

    @Transactional
    public StudentResponseDto assignCoursesToStudent(AssignCoursesToStudentDto dto) {
        Student student = studentRepository.findById(dto.studentId())
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + dto.studentId()));

        List<Courses> courses = courseRepository.findAllById(dto.courseIds());

        if (courses.size() != dto.courseIds().size()) {
            throw new RuntimeException("Some course IDs were not found");
        }

        for (Courses course : courses) {
            student.getCourses().add(course);
            course.getStudents().add(student);
        }

        courseRepository.saveAll(courses);
        Student updatedStudent = studentRepository.save(student);

        return StudentResponseDto.fromStudent(updatedStudent);
    }

    @Transactional
    public CourseResponseDto removeStudentsFromCourse(Long courseId, List<Integer> studentIds) {
        Courses course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));

        List<Student> students = studentRepository.findAllById(studentIds);

        for (Student student : students) {
            student.getCourses().remove(course);
            course.getStudents().remove(student);
        }

        studentRepository.saveAll(students);
        Courses updatedCourse = courseRepository.save(course);

        return CourseResponseDto.fromCourse(updatedCourse);
    }

    @Transactional
    public StudentResponseDto removeCoursesFromStudent(Integer studentId, List<Long> courseIds) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + studentId));

        List<Courses> courses = courseRepository.findAllById(courseIds);

        for (Courses course : courses) {
            student.getCourses().remove(course);
            course.getStudents().remove(student);
        }

        courseRepository.saveAll(courses);
        Student updatedStudent = studentRepository.save(student);

        return StudentResponseDto.fromStudent(updatedStudent);
    }

    public List<StudentBasicDto> getStudentsByCourse(Long courseId) {
        Courses course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));

        return course.getStudents().stream()
                .map(StudentBasicDto::fromStudent)
                .collect(Collectors.toList());
    }

    public List<CourseBasicDto> getCoursesByStudent(Integer studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + studentId));

        return student.getCourses().stream()
                .map(CourseBasicDto::fromCourse)
                .collect(Collectors.toList());
    }

    public List<CourseResponseDto> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(CourseResponseDto::fromCourse)
                .collect(Collectors.toList());
    }

    public List<CourseBasicDto> getAllCoursesBasic() {
        return courseRepository.findAll().stream()
                .map(CourseBasicDto::fromCourse)
                .collect(Collectors.toList());
    }

    public CourseResponseDto getCourseById(Long courseId) {
        Courses course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));
        return CourseResponseDto.fromCourse(course);
    }
}