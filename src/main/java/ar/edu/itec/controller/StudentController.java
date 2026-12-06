package ar.edu.itec.controller;

import java.util.List;

import ar.edu.itec.model.entity.Student;
import ar.edu.itec.service.StudentService;

public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    public List<String> createStudent(String name, String surname, String dni, String email, String phoneNumber) {
        return studentService.createStudent(name, surname, dni, email, phoneNumber);
    }

    public Student findByDni(String dni) {
        return studentService.findByDni(dni);
    }

    public List<String> getLastSearchErrors() {
        return studentService.getLastSearchErrors();
    }
}
