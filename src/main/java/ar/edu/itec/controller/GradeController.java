package ar.edu.itec.controller;

import java.util.List;

import ar.edu.itec.model.entity.StudentEnrollment;
import ar.edu.itec.model.entity.SubjectSection;
import ar.edu.itec.model.enums.EvaluationType;
import ar.edu.itec.service.GradeService;

public class GradeController {

    private final GradeService gradeService;

    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    public List<String> registerGrade(String professorDni, String subjectSectionCode, String studentDni,
            EvaluationType evaluationType, Integer value) {
        return gradeService.registerGrade(professorDni, subjectSectionCode, studentDni, evaluationType, value);
    }

    public List<SubjectSection> findSectionsAssignedToProfessor(String professorDni) {
        return gradeService.findSectionsAssignedToProfessor(professorDni);
    }

    public List<StudentEnrollment> findEnrollmentsBySection(String subjectSectionCode) {
        return gradeService.findEnrollmentsBySection(subjectSectionCode);
    }
}
