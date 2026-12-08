package ar.edu.itec.controller;

import java.util.List;

import ar.edu.itec.model.entity.Student;
import ar.edu.itec.model.entity.SubjectSection;
import ar.edu.itec.service.EnrollmentService;
import ar.edu.itec.service.StudentService;
import ar.edu.itec.repository.SubjectSectionRepository;

public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final StudentService studentService;
    private final SubjectSectionRepository subjectSectionRepository;

    public EnrollmentController(EnrollmentService enrollmentService, StudentService studentService,
            SubjectSectionRepository subjectSectionRepository) {
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;
        this.subjectSectionRepository = subjectSectionRepository;
    }

    public List<String> enrollStudentInSection(String studentDni, String subjectSectionCode) {
        return enrollmentService.enrollStudentInSection(studentDni, subjectSectionCode);
    }

    public Student findStudentByDni(String dni) {
        return studentService.findByDni(dni);
    }

    public List<String> getLastStudentSearchErrors() {
        return studentService.getLastSearchErrors();
    }

    public List<SubjectSection> findAllSections() {
        return subjectSectionRepository.findAll();
    }
}
