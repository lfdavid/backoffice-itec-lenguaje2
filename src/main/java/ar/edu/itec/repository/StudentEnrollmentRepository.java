package ar.edu.itec.repository;

import java.util.List;

import ar.edu.itec.model.entity.StudentEnrollment;
import ar.edu.itec.model.enums.CourseStatus;

public interface StudentEnrollmentRepository {
    void save(StudentEnrollment enrollment);

    List<StudentEnrollment> findAll();

    boolean existsByStudentAndSubjectCode(String studentDni, String subjectCode);

    boolean existsByStudentAndSubjectCodeAndStatus(String studentDni, String subjectCode, CourseStatus status);

    List<StudentEnrollment> findBySubjectSectionCode(String subjectSectionCode);

    StudentEnrollment findByStudentDniAndSubjectSectionCode(String studentDni, String subjectSectionCode);
}
