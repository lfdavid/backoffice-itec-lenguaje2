package ar.edu.itec.repository;

import java.util.List;

import ar.edu.itec.model.entity.Subject;

public interface SubjectRepository {
    Subject findByCode(String code);

    List<Subject> findAll();

    boolean existsByCode(String code);

    void save(Subject subject);

    void update(String currentCode, Subject subject);

    boolean existsAssignment(String subjectCode, String professorDni);

    void assignProfessor(String subjectCode, String professorDni);

    boolean existsPrerequisite(String subjectCode, String prerequisiteCode);

    void addPrerequisite(String subjectCode, String prerequisiteCode);

    List<String> getPrerequisiteCodes(String subjectCode);
}
