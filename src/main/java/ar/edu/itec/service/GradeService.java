package ar.edu.itec.service;

import java.util.List;

import ar.edu.itec.model.entity.StudentEnrollment;
import ar.edu.itec.model.entity.SubjectSection;
import ar.edu.itec.model.enums.EvaluationType;

public interface GradeService {
    List<String> registerGrade(String professorDni, String subjectSectionCode, String studentDni,
            EvaluationType evaluationType, Integer value);

    List<SubjectSection> findSectionsAssignedToProfessor(String professorDni);

    List<StudentEnrollment> findEnrollmentsBySection(String subjectSectionCode);
}
