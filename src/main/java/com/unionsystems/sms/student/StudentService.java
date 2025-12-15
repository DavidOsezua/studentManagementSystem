package com.unionsystems.sms.student;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;

    public StudentService(StudentRepository studentRepository, StudentMapper studentMapper) {
        this.studentRepository = studentRepository;
        this.studentMapper = studentMapper;
    }

    public StudentResponseDto addStudent(StudentDto dto){
        var student = studentMapper.toStudent(dto);
        Student savedStudent = studentRepository.save(student);
        return StudentResponseDto.fromStudent(savedStudent);
    }

    @Transactional
    public List<StudentResponseDto> addBulkStudents(BulkStudentDto bulkDto) {
        List<Student> students = bulkDto.students().stream()
                .map(studentMapper::toStudent)
                .collect(Collectors.toList());

        List<Student> savedStudents = studentRepository.saveAll(students);

        return savedStudents.stream()
                .map(StudentResponseDto::fromStudent)
                .collect(Collectors.toList());
    }

    public List<StudentResponseDto> getAllStudents(){
        return studentRepository.findAll().stream()
                .map(StudentResponseDto::fromStudent)
                .collect(Collectors.toList());
    }

    public List<StudentBasicDto> getAllStudentsBasic(){
        return studentRepository.findAll().stream()
                .map(StudentBasicDto::fromStudent)
                .collect(Collectors.toList());
    }

    public StudentResponseDto getStudentById(Integer id){
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));
        return StudentResponseDto.fromStudent(student);
    }

    public List<StudentResponseDto> getStudentsByName(String firstName){
        return studentRepository.findAllByFirstNameContaining(firstName).stream()
                .map(StudentResponseDto::fromStudent)
                .collect(Collectors.toList());
    }

    public void delete(Integer id){
        studentRepository.deleteById(id);
    }
}