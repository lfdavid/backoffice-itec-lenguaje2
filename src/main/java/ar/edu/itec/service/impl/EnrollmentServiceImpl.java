package ar.edu.itec.service.impl;

import java.util.ArrayList;
import java.util.List;

import ar.edu.itec.model.entity.Student;
import ar.edu.itec.model.entity.StudentEnrollment;
import ar.edu.itec.model.entity.Subject;
import ar.edu.itec.model.entity.SubjectSection;
import ar.edu.itec.model.enums.CourseStatus;
import ar.edu.itec.repository.StudentEnrollmentRepository;
import ar.edu.itec.repository.StudentRepository;
import ar.edu.itec.repository.SubjectRepository;
import ar.edu.itec.repository.SubjectSectionRepository;
import ar.edu.itec.service.EnrollmentService;

public class EnrollmentServiceImpl implements EnrollmentService {

    private final StudentEnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final SubjectSectionRepository subjectSectionRepository;
    private final SubjectRepository subjectRepository;

    public EnrollmentServiceImpl(StudentEnrollmentRepository enrollmentRepository,
            StudentRepository studentRepository,
            SubjectSectionRepository subjectSectionRepository,
            SubjectRepository subjectRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.subjectSectionRepository = subjectSectionRepository;
        this.subjectRepository = subjectRepository;
    }

    @Override
    public List<String> enrollStudentInSection(String studentDni, String subjectSectionCode) {
        List<String> errors = new ArrayList<String>();
        String dniKey = normalize(studentDni);
        String sectionKey = normalize(subjectSectionCode);

        if (dniKey == null) {
            errors.add("DNI de alumno es obligatorio.");
            return errors;
        }
        if (sectionKey == null) {
            errors.add("La comisión es obligatoria.");
            return errors;
        }

        Student student = studentRepository.findByDni(dniKey);
        if (student == null) {
            errors.add("Alumno no encontrado");
            return errors;
        }
        if (!student.isActive()) {
            errors.add("No se puede inscribir un alumno INACTIVO.");
            return errors;
        }

        SubjectSection section = subjectSectionRepository.findByCode(sectionKey);
        if (section == null) {
            errors.add("Comisión no encontrada");
            return errors;
        }
        if (!section.isActive()) {
            errors.add("No se puede inscribir en una comisión INACTIVA.");
            return errors;
        }

        Subject subject = subjectRepository.findByCode(section.getSubjectCode());
        if (subject == null) {
            errors.add("Materia no encontrada");
            return errors;
        }
        if (!subject.isActive()) {
            errors.add("No se puede inscribir en una materia INACTIVA.");
            return errors;
        }

        if (enrollmentRepository.existsByStudentAndSubjectCodeAndStatus(dniKey, subject.getCode(), CourseStatus.APPROVED)) {
            errors.add("El alumno ya tiene aprobada esta materia (no requiere nueva inscripción).");
            return errors;
        }
        if (enrollmentRepository.existsByStudentAndSubjectCode(dniKey, subject.getCode())) {
            errors.add("El alumno ya se encuentra inscripto en esta materia.");
            return errors;
        }

        List<String> missingPrerequisites = findMissingPrerequisites(dniKey, subject);
        if (!missingPrerequisites.isEmpty()) {
            errors.add("No se puede inscribir: faltan correlativas aprobadas: "
                    + String.join(", ", missingPrerequisites));
            return errors;
        }

        enrollmentRepository.save(new StudentEnrollment(student.getDni(), section.getCode(), CourseStatus.IN_PROGRESS));
        return errors;
    }

    private List<String> findMissingPrerequisites(String studentDni, Subject subject) {
        List<String> missing = new ArrayList<String>();
        List<String> prerequisiteCodes = subject.getPrerequisiteCodes();
        if (prerequisiteCodes == null || prerequisiteCodes.isEmpty()) {
            return missing;
        }
        for (String prerequisiteCode : prerequisiteCodes) {
            boolean approved = enrollmentRepository.existsByStudentAndSubjectCodeAndStatus(
                    studentDni, prerequisiteCode, CourseStatus.APPROVED);
            if (!approved) {
                missing.add(formatSubjectLabel(prerequisiteCode));
            }
        }
        return missing;
    }

    private String formatSubjectLabel(String subjectCode) {
        Subject subject = subjectRepository.findByCode(subjectCode);
        if (subject == null) {
            return subjectCode;
        }
        return subject.getCode() + " - " + subject.getName();
    }

    @Override
    public List<StudentEnrollment> listEnrollments() {
        return enrollmentRepository.findAll();
    }

    @Override
    public List<String> updateCourseStatus(String studentDni, String subjectSectionCode, CourseStatus newStatus) {
        List<String> errors = new ArrayList<String>();
        String dniKey = normalize(studentDni);
        String sectionKey = normalize(subjectSectionCode);
        if (dniKey == null) {
            errors.add("DNI de alumno es obligatorio.");
            return errors;
        }
        if (sectionKey == null) {
            errors.add("La comisión es obligatoria.");
            return errors;
        }
        if (newStatus == null) {
            errors.add("El estado es obligatorio.");
            return errors;
        }
        if (newStatus != CourseStatus.REGULAR && newStatus != CourseStatus.NON_REGULAR) {
            errors.add("Estado inválido. Solo se permite REGULAR o NON_REGULAR.");
            return errors;
        }

        StudentEnrollment enrollment = enrollmentRepository.findByStudentDniAndSubjectSectionCode(dniKey, sectionKey);
        if (enrollment == null) {
            errors.add("Inscripción no encontrada");
            return errors;
        }
        if (enrollment.getCourseStatus() == CourseStatus.APPROVED) {
            errors.add("No se puede cambiar la condición de una inscripción APROBADA.");
            return errors;
        }
        if (enrollment.getCourseStatus() == newStatus) {
            errors.add("La inscripción ya tiene ese estado.");
            return errors;
        }

        enrollment.setCourseStatus(newStatus);
        return errors;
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
