package com.unionsystems.sms.course;

import com.unionsystems.sms.student.AssignStudentsToCourseDto;
import com.unionsystems.sms.student.StudentBasicDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/courses")
public class CoursesController {

    private final CourseRepository courseRepository;
    private final CourseService courseService;

    public CoursesController(CourseRepository courseRepository, CourseService courseService) {
        this.courseRepository = courseRepository;
        this.courseService = courseService;
    }

    @PostMapping("/createCourse")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponseDto createCourse(@RequestBody CourseDto dto) {
        return courseService.createCourse(dto);
    }

    @GetMapping("/getAllCourses")
    public List<CourseResponseDto> getAllCourses() {
        return courseService.getAllCourses();
    }

    @GetMapping("/basic")
    public List<CourseBasicDto> getAllCoursesBasic() {
        return courseService.getAllCoursesBasic();
    }

    @GetMapping("/{course-id}")
    public CourseResponseDto getCourseById(@PathVariable("course-id") Long courseId) {
        return courseService.getCourseById(courseId);
    }

    @PostMapping("/assign-students")
    @ResponseStatus(HttpStatus.OK)
    public CourseResponseDto assignStudentsToCourse(@RequestBody AssignStudentsToCourseDto dto) {
        return courseService.assignStudentsToCourse(dto);
    }

    @PostMapping("/remove-students")
    @ResponseStatus(HttpStatus.OK)
    public CourseResponseDto removeStudentsFromCourse(@RequestBody AssignStudentsToCourseDto dto) {
        return courseService.removeStudentsFromCourse(dto.courseId(), dto.studentIds());
    }

    @GetMapping("/{course-id}/students")
    public List<StudentBasicDto> getStudentsByCourse(@PathVariable("course-id") Long courseId) {
        return courseService.getStudentsByCourse(courseId);
    }
}