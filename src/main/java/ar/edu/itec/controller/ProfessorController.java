package ar.edu.itec.controller;

import java.util.List;

import ar.edu.itec.model.entity.Professor;
import ar.edu.itec.service.ProfessorService;

public class ProfessorController {

    private final ProfessorService professorService;

    public ProfessorController(ProfessorService professorService) {
        this.professorService = professorService;
    }

    public List<String> createProfessor(String name, String surname, String dni, String email, String phoneNumber) {
        return professorService.createProfessor(name, surname, dni, email, phoneNumber);
    }

    public Professor findByDni(String dni) {
        return professorService.findByDni(dni);
    }

    public List<String> getLastSearchErrors() {
        return professorService.getLastSearchErrors();
    }

    public List<String> updateProfessor(String dni, String name, String surname, String email, String phoneNumber) {
        return professorService.updateProfessor(dni, name, surname, email, phoneNumber);
    }

    public List<String> deactivateProfessor(String dni) {
        return professorService.deactivateProfessor(dni);
    }

    public List<String> activateProfessor(String dni) {
        return professorService.activateProfessor(dni);
    }

    public List<String> assignProfessorToSubject(String professorDni, String subjectName) {
        return professorService.assignProfessorToSubject(professorDni, subjectName);
    }

    public List<String> getSubjectSheet(String subjectName) {
        return professorService.getSubjectSheet(subjectName);
    }

    public String validateName(String name) {
        return professorService.validateName(name);
    }

    public String validateSurname(String surname) {
        return professorService.validateSurname(surname);
    }

    public String validateDni(String dni) {
        return professorService.validateDni(dni);
    }

    public String validateEmail(String email) {
        return professorService.validateEmail(email);
    }

    public String validatePhoneNumber(String phoneNumber) {
        return professorService.validatePhoneNumber(phoneNumber);
    }

    public String validateDniForSearch(String dni) {
        return professorService.validateDniForSearch(dni);
    }

    public boolean existsByDni(String dni) {
        return professorService.existsByDni(dni);
    }
}
