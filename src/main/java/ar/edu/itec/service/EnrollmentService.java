package ar.edu.itec.service;

import java.util.List;

import ar.edu.itec.model.entity.StudentEnrollment;
import ar.edu.itec.model.enums.CourseStatus;

public interface EnrollmentService {
    List<String> enrollStudentInSection(String studentDni, String subjectSectionCode);

    List<StudentEnrollment> listEnrollments();

    List<String> updateCourseStatus(String studentDni, String subjectSectionCode, CourseStatus newStatus);
}
