package ar.edu.itec.controller;

import java.util.List;

import ar.edu.itec.model.entity.Subject;
import ar.edu.itec.service.SubjectService;

public class SubjectController {

    private final SubjectService subjectService;

    public SubjectController(SubjectService subjectService) {
        this.subjectService = subjectService;
    }

    public List<String> createSubject(String code, String name) {
        return subjectService.createSubject(code, name);
    }

    public Subject findByCode(String code) {
        return subjectService.findByCode(code);
    }

    public List<Subject> findAll() {
        return subjectService.findAll();
    }

    public List<String> getLastSearchErrors() {
        return subjectService.getLastSearchErrors();
    }

    public List<String> updateSubject(String currentCode, String code, String name) {
        return subjectService.updateSubject(currentCode, code, name);
    }

    public List<String> deactivateSubject(String code) {
        return subjectService.deactivateSubject(code);
    }

    public List<String> activateSubject(String code) {
        return subjectService.activateSubject(code);
    }

    public List<String> addPrerequisite(String subjectCode, String prerequisiteCode) {
        return subjectService.addPrerequisite(subjectCode, prerequisiteCode);
    }

    public String validateCode(String code) {
        return subjectService.validateCode(code);
    }

    public String validateName(String name) {
        return subjectService.validateName(name);
    }

    public String validateCodeForSearch(String code) {
        return subjectService.validateCodeForSearch(code);
    }

    public boolean existsByCode(String code) {
        return subjectService.existsByCode(code);
    }
}
