package ar.edu.itec.service;

import java.util.List;

import ar.edu.itec.model.entity.Student;

public interface StudentService {
    List<String> createStudent(String name, String surname, String dni, String email, String phoneNumber);

    Student findByDni(String dni);

    List<String> getLastSearchErrors();

    String validateName(String name);

    String validateSurname(String surname);

    String validateDni(String dni);

    String validateEmail(String email);

    String validatePhoneNumber(String phoneNumber);

    String validateDniForSearch(String dni);

    boolean existsByDni(String dni);
}
