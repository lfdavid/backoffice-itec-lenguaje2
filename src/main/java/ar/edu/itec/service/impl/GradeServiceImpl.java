package ar.edu.itec.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ar.edu.itec.model.entity.Exam;
import ar.edu.itec.model.entity.Grade;
import ar.edu.itec.model.entity.Professor;
import ar.edu.itec.model.entity.StudentEnrollment;
import ar.edu.itec.model.entity.Subject;
import ar.edu.itec.model.entity.SubjectSection;
import ar.edu.itec.model.enums.CourseStatus;
import ar.edu.itec.model.enums.EvaluationType;
import ar.edu.itec.repository.GradeRepository;
import ar.edu.itec.repository.ProfessorRepository;
import ar.edu.itec.repository.StudentEnrollmentRepository;
import ar.edu.itec.repository.SubjectRepository;
import ar.edu.itec.repository.SubjectSectionRepository;
import ar.edu.itec.service.GradeService;

public class GradeServiceImpl implements GradeService {

    private final GradeRepository gradeRepository;
    private final StudentEnrollmentRepository enrollmentRepository;
    private final SubjectSectionRepository sectionRepository;
    private final SubjectRepository subjectRepository;
    private final ProfessorRepository professorRepository;

    public GradeServiceImpl(GradeRepository gradeRepository,
            StudentEnrollmentRepository enrollmentRepository,
            SubjectSectionRepository sectionRepository,
            SubjectRepository subjectRepository,
            ProfessorRepository professorRepository) {
        this.gradeRepository = gradeRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.sectionRepository = sectionRepository;
        this.subjectRepository = subjectRepository;
        this.professorRepository = professorRepository;
    }

    @Override
    public List<SubjectSection> findSectionsAssignedToProfessor(String professorDni) {
        List<SubjectSection> result = new ArrayList<SubjectSection>();
        String dniKey = normalize(professorDni);
        if (dniKey == null) {
            return result;
        }
        for (SubjectSection section : sectionRepository.findAll()) {
            Subject subject = subjectRepository.findByCode(section.getSubjectCode());
            if (subject != null && subjectRepository.existsAssignment(subject.getCode(), dniKey)) {
                result.add(section);
            }
        }
        return result;
    }

    @Override
    public List<StudentEnrollment> findEnrollmentsBySection(String subjectSectionCode) {
        return enrollmentRepository.findBySubjectSectionCode(subjectSectionCode);
    }

    @Override
    public List<String> registerGrade(String professorDni, String subjectSectionCode, String studentDni,
            EvaluationType evaluationType, Integer value) {
        List<String> errors = new ArrayList<String>();
        String dniKey = normalize(professorDni);
        String sectionKey = normalize(subjectSectionCode);
        String studentDniKey = normalize(studentDni);

        if (dniKey == null) {
            errors.add("Docente no autenticado.");
            return errors;
        }
        Professor professor = professorRepository.findByDni(dniKey);
        if (professor == null || !professor.isActive()) {
            errors.add("Docente no encontrado o inactivo.");
            return errors;
        }
        if (sectionKey == null) {
            errors.add("La comisión es obligatoria.");
            return errors;
        }
        SubjectSection section = sectionRepository.findByCode(sectionKey);
        if (section == null) {
            errors.add("Comisión no encontrada");
            return errors;
        }
        Subject subject = subjectRepository.findByCode(section.getSubjectCode());
        if (subject == null) {
            errors.add("Materia no encontrada");
            return errors;
        }
        if (!subjectRepository.existsAssignment(subject.getCode(), dniKey)) {
            errors.add("El docente no está asignado a la materia.");
            return errors;
        }
        if (studentDniKey == null) {
            errors.add("El alumno es obligatorio.");
            return errors;
        }
        StudentEnrollment enrollment = enrollmentRepository.findByStudentDniAndSubjectSectionCode(studentDniKey, section.getCode());
        if (enrollment == null) {
            errors.add("Alumno no inscripto en la comisión.");
            return errors;
        }
        if (evaluationType != EvaluationType.MIDTERM && evaluationType != EvaluationType.FINAL) {
            errors.add("Tipo de evaluación inválido.");
            return errors;
        }
        if (value == null || value.intValue() < 0 || value.intValue() > 10) {
            errors.add("La nota debe ser un número entero entre 0 y 10.");
            return errors;
        }

        if (evaluationType == EvaluationType.FINAL) {
            if (enrollment.getCourseStatus() != CourseStatus.REGULAR) {
                errors.add("Alumno no regular");
                return errors;
            }
            List<String> missingPrerequisites = findMissingPrerequisites(studentDniKey, subject);
            if (!missingPrerequisites.isEmpty()) {
                errors.add("No cumple correlativas: " + String.join(", ", missingPrerequisites));
                return errors;
            }
        }

        Exam exam = new Exam(evaluationType, LocalDate.now(), section.getCode());
        Grade grade = new Grade(studentDniKey, value.intValue(), exam);
        gradeRepository.save(grade);

        if (evaluationType == EvaluationType.FINAL) {
            enrollment.setFinalGrade(String.valueOf(value.intValue()));
            if (value.intValue() >= 6) {
                enrollment.setCourseStatus(CourseStatus.APPROVED);
            }
            // Si es menor a 6, mantiene el estado actual (REGULAR/NON_REGULAR) según decisión.
        }

        return errors;
    }

    private List<String> findMissingPrerequisites(String studentDni, Subject subject) {
        List<String> missing = new ArrayList<String>();
        if (subject == null) {
            return missing;
        }
        List<String> prerequisiteCodes = subject.getPrerequisiteCodes();
        if (prerequisiteCodes == null) {
            return missing;
        }
        for (String prerequisiteCode : prerequisiteCodes) {
            if (prerequisiteCode == null || prerequisiteCode.trim().isEmpty()) {
                continue;
            }
            boolean approved = enrollmentRepository.existsByStudentAndSubjectCodeAndStatus(studentDni,
                    prerequisiteCode, CourseStatus.APPROVED);
            if (!approved) {
                missing.add(prerequisiteCode);
            }
        }
        return missing;
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed;
    }
}
