package ar.edu.itec.repository;

import java.util.List;

import ar.edu.itec.model.entity.Subject;
import ar.edu.itec.model.entity.SubjectAssignment;

public interface SubjectRepository {
    Subject findByName(String name);

    void save(Subject subject);

    void addAssignment(SubjectAssignment assignment);

    List<SubjectAssignment> findAssignmentsBySubject(String subjectName);

    boolean existsAssignment(String subjectName, String professorDni);
}
