package ar.edu.itec.repository;

import ar.edu.itec.model.entity.Subject;

public interface SubjectRepository {
    Subject findByName(String name);

    void save(Subject subject);

    boolean existsAssignment(String subjectName, String professorDni);

    void assignProfessor(String subjectName, String professorDni);
}
