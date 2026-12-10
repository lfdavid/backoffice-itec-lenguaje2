package ar.edu.itec.repository.impl;

import java.util.ArrayList;
import java.util.List;

import ar.edu.itec.model.entity.StudentEnrollment;
import ar.edu.itec.model.enums.CourseStatus;
import ar.edu.itec.repository.StudentEnrollmentRepository;
import ar.edu.itec.repository.SubjectSectionRepository;

public class StudentEnrollmentRepositoryImpl implements StudentEnrollmentRepository {

    private final List<StudentEnrollment> enrollments = new ArrayList<StudentEnrollment>();
    private final SubjectSectionRepository subjectSectionRepository;

    public StudentEnrollmentRepositoryImpl(SubjectSectionRepository subjectSectionRepository) {
        this.subjectSectionRepository = subjectSectionRepository;
        seedEnrollments();
    }

    /**
     * Seed de prueba para US-INS-01:
     * David tiene LENG1 aprobada para poder probar la inscripción a una materia
     * que tenga LENG1 como correlativa.
     */
    private void seedEnrollments() {
        if (!enrollments.isEmpty()) {
            return;
        }
        StudentEnrollment davidLeng1 = new StudentEnrollment("40000001", "LENG1-1A", CourseStatus.APPROVED);
        davidLeng1.setFinalGrade("10");
        save(davidLeng1);
    }

    @Override
    public void save(StudentEnrollment enrollment) {
        if (enrollment == null) {
            return;
        }
        enrollments.add(enrollment);
    }

    @Override
    public List<StudentEnrollment> findAll() {
        return new ArrayList<StudentEnrollment>(enrollments);
    }

    @Override
    public boolean existsByStudentAndSubjectCode(String studentDni, String subjectCode) {
        String dniKey = normalize(studentDni);
        String subjectKey = normalize(subjectCode);
        if (dniKey == null || subjectKey == null) {
            return false;
        }
        for (StudentEnrollment enrollment : enrollments) {
            if (!dniKey.equals(normalize(enrollment.getStudentDni()))) {
                continue;
            }
            String enrollmentSubjectCode = resolveSubjectCode(enrollment.getSubjectSectionCode());
            if (subjectKey.equals(normalize(enrollmentSubjectCode))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean existsByStudentAndSubjectCodeAndStatus(String studentDni, String subjectCode, CourseStatus status) {
        String dniKey = normalize(studentDni);
        String subjectKey = normalize(subjectCode);
        if (dniKey == null || subjectKey == null || status == null) {
            return false;
        }
        for (StudentEnrollment enrollment : enrollments) {
            if (!dniKey.equals(normalize(enrollment.getStudentDni()))) {
                continue;
            }
            if (status != enrollment.getCourseStatus()) {
                continue;
            }
            String enrollmentSubjectCode = resolveSubjectCode(enrollment.getSubjectSectionCode());
            if (subjectKey.equals(normalize(enrollmentSubjectCode))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<StudentEnrollment> findBySubjectSectionCode(String subjectSectionCode) {
        List<StudentEnrollment> result = new ArrayList<StudentEnrollment>();
        String sectionKey = normalize(subjectSectionCode);
        if (sectionKey == null) {
            return result;
        }
        for (StudentEnrollment enrollment : enrollments) {
            if (sectionKey.equals(normalize(enrollment.getSubjectSectionCode()))) {
                result.add(enrollment);
            }
        }
        return result;
    }

    @Override
    public StudentEnrollment findByStudentDniAndSubjectSectionCode(String studentDni, String subjectSectionCode) {
        String dniKey = normalize(studentDni);
        String sectionKey = normalize(subjectSectionCode);
        if (dniKey == null || sectionKey == null) {
            return null;
        }
        for (StudentEnrollment enrollment : enrollments) {
            if (dniKey.equals(normalize(enrollment.getStudentDni()))
                    && sectionKey.equals(normalize(enrollment.getSubjectSectionCode()))) {
                return enrollment;
            }
        }
        return null;
    }

    private String resolveSubjectCode(String subjectSectionCode) {
        if (subjectSectionRepository == null || normalize(subjectSectionCode) == null) {
            return null;
        }
        if (subjectSectionRepository.findByCode(subjectSectionCode) == null) {
            return null;
        }
        return subjectSectionRepository.findByCode(subjectSectionCode).getSubjectCode();
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return null;
        }
        return normalized;
    }
}
