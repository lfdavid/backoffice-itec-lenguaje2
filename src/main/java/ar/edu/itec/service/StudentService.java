package ar.edu.itec.service;

import java.util.List;

import ar.edu.itec.model.entity.Student;

public interface StudentService {
    List<String> createStudent(String name, String surname, String dni, String email, String phoneNumber);

    Student findByDni(String dni);

    List<String> getLastSearchErrors();
}
