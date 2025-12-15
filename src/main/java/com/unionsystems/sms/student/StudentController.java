package com.unionsystems.sms.student;

import com.unionsystems.sms.FileUploadService;
import com.unionsystems.sms.course.AssignCoursesToStudentDto;
import com.unionsystems.sms.course.CourseBasicDto;
import com.unionsystems.sms.course.CourseService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@RestController
@RequestMapping("/api/v1/students")
public class StudentController {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;
    private final StudentService studentService;
    private final CourseService courseService;
    private final FileUploadService fileUploadService;

    public StudentController(StudentRepository studentRepository,
                             StudentMapper studentMapper,
                             StudentService studentService,
                             CourseService courseService, FileUploadService fileUploadService) {
        this.studentRepository = studentRepository;
        this.studentMapper = studentMapper;
        this.studentService = studentService;
        this.courseService = courseService;
        this.fileUploadService = fileUploadService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponseDto addStudent(@RequestBody StudentDto dto){
        return studentService.addStudent(dto);
    }

    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<StudentResponseDto> addBulkStudents(@RequestBody BulkStudentDto bulkDto) {
        return studentService.addBulkStudents(bulkDto);
    }

    @PostMapping("/upload-csv")
    @ResponseStatus(HttpStatus.CREATED)
    public List<StudentResponseDto> uploadStudentsCSV(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new RuntimeException("File is empty");
            }

            if (!file.getOriginalFilename().endsWith(".csv")) {
                throw new RuntimeException("Only CSV files are allowed");
            }

            List<StudentDto> students = fileUploadService.parseCSV(file);
            BulkStudentDto bulkDto = new BulkStudentDto(students);

            return studentService.addBulkStudents(bulkDto);

        } catch (IOException e) {
            throw new RuntimeException("Failed to process CSV file: " + e.getMessage());
        }
    }


    @PostMapping("/upload-excel")
    @ResponseStatus(HttpStatus.CREATED)
    public List<StudentResponseDto> uploadStudentsExcel(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new RuntimeException("File is empty");
            }

            String filename = file.getOriginalFilename();
            if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
                throw new RuntimeException("Only Excel files (.xlsx, .xls) are allowed");
            }

            List<StudentDto> students = fileUploadService.parseExcel(file);
            BulkStudentDto bulkDto = new BulkStudentDto(students);

            return studentService.addBulkStudents(bulkDto);

        } catch (IOException e) {
            throw new RuntimeException("Failed to process Excel file: " + e.getMessage());
        }
    }

    @GetMapping
    public List<StudentResponseDto> getAllStudents(){
        return studentService.getAllStudents();
    }

    @GetMapping("/basic")
    public List<StudentBasicDto> getAllStudentsBasic(){
        return studentService.getAllStudentsBasic();
    }

    @GetMapping("/download")
    public ResponseEntity<Resource> downloadAllStudents() {
        List<StudentResponseDto> students = studentService.getAllStudents();

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(outputStream);

        // CSV Header
        writer.println("ID,First Name,Last Name,Email,Mat Number,Age,Courses");

        // CSV Data
        for (StudentResponseDto student : students) {
            String courses = student.courses().stream()
                    .map(course -> course.courseCode() + ":" + course.courseTitle())
                    .reduce((c1, c2) -> c1 + "; " + c2)
                    .orElse("");

            writer.println(String.format("%d,%s,%s,%s,%s,%s,\"%s\"",
                    student.id(),
                    student.firstName(),
                    student.lastName(),
                    student.email(),
                    student.matNumber(),
                    student.age() != null ? student.age() : "",
                    courses));
        }

        writer.flush();
        writer.close();

        ByteArrayInputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
        InputStreamResource resource = new InputStreamResource(inputStream);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=students.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(resource);
    }

    @GetMapping("/{student-id}")
    public StudentResponseDto getStudentById(@PathVariable("student-id") Integer id){
        return studentService.getStudentById(id);
    }

    @GetMapping("/search/{student-name}")
    public List<StudentResponseDto> getStudentsByName(@PathVariable("student-name") String firstName){
        return studentService.getStudentsByName(firstName);
    }

    @DeleteMapping("/{student-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("student-id") Integer id){
        studentService.delete(id);
    }

    @PostMapping("/assign-courses")
    @ResponseStatus(HttpStatus.OK)
    public StudentResponseDto assignCoursesToStudent(@RequestBody AssignCoursesToStudentDto dto) {
        return courseService.assignCoursesToStudent(dto);
    }

    @PostMapping("/remove-courses")
    @ResponseStatus(HttpStatus.OK)
    public StudentResponseDto removeCoursesFromStudent(@RequestBody AssignCoursesToStudentDto dto) {
        return courseService.removeCoursesFromStudent(dto.studentId(), dto.courseIds());
    }

    @GetMapping("/{student-id}/courses")
    public List<CourseBasicDto> getCoursesByStudent(@PathVariable("student-id") Integer studentId) {
        return courseService.getCoursesByStudent(studentId);
    }
}