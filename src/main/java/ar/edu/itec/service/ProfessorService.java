package ar.edu.itec.service;

import java.util.List;

import ar.edu.itec.model.entity.Professor;

public interface ProfessorService {
    List<String> createProfessor(String name, String surname, String dni, String email, String phoneNumber);

    Professor findByDni(String dni);

    List<String> getLastSearchErrors();

    List<String> updateProfessor(String dni, String name, String surname, String email, String phoneNumber);

    List<String> deactivateProfessor(String dni);

    List<String> activateProfessor(String dni);

    List<String> assignProfessorToSubject(String professorDni, String subjectCode);

    List<String> getSubjectSheet(String subjectCode);

    String validateName(String name);

    String validateSurname(String surname);

    String validateDni(String dni);

    String validateEmail(String email);

    String validatePhoneNumber(String phoneNumber);

    String validateDniForSearch(String dni);

    boolean existsByDni(String dni);
}
