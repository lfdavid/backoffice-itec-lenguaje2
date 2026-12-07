package ar.edu.itec.repository;

import ar.edu.itec.model.entity.Subject;

public interface SubjectRepository {
    Subject findByCode(String code);

    boolean existsByCode(String code);

    void save(Subject subject);

    void update(String currentCode, Subject subject);

    boolean existsAssignment(String subjectCode, String professorDni);

    void assignProfessor(String subjectCode, String professorDni);
}
