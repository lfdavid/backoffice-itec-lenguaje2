package ar.edu.itec.service;

import java.util.List;

public interface EnrollmentService {
    List<String> enrollStudentInSection(String studentDni, String subjectSectionCode);
}
