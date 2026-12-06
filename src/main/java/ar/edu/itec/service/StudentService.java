package ar.edu.itec.service;

import java.time.LocalDateTime;
import java.util.List;

import ar.edu.itec.model.entity.Student;

public interface StudentService {
    List<String> createStudent(String name, String surname, String dni, String email, String phoneNumber);

    Student findByDni(String dni);

    List<String> getLastSearchErrors();

    List<String> updateStudent(String dni, String name, String surname, String email, String phoneNumber);

    List<String> deactivateStudent(String dni);

    LocalDateTime getLastUpdatedAt(String dni);

    String validateName(String name);

    String validateSurname(String surname);

    String validateDni(String dni);

    String validateEmail(String email);

    String validatePhoneNumber(String phoneNumber);

    String validateDniForSearch(String dni);

    boolean existsByDni(String dni);
}
