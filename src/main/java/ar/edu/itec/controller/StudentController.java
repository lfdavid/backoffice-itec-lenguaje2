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

    public String validateName(String name) {
        return studentService.validateName(name);
    }

    public String validateSurname(String surname) {
        return studentService.validateSurname(surname);
    }

    public String validateDni(String dni) {
        return studentService.validateDni(dni);
    }

    public String validateEmail(String email) {
        return studentService.validateEmail(email);
    }

    public String validatePhoneNumber(String phoneNumber) {
        return studentService.validatePhoneNumber(phoneNumber);
    }

    public String validateDniForSearch(String dni) {
        return studentService.validateDniForSearch(dni);
    }

    public boolean existsByDni(String dni) {
        return studentService.existsByDni(dni);
    }
}
