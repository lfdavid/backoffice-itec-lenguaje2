package ar.edu.itec.repository.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ar.edu.itec.model.entity.Subject;
import ar.edu.itec.model.entity.SubjectAssignment;
import ar.edu.itec.model.enums.TeachingRole;
import ar.edu.itec.repository.SubjectRepository;

public class SubjectRepositoryImpl implements SubjectRepository {

    private final Map<String, Subject> subjects = new HashMap<String, Subject>();
    private final List<SubjectAssignment> assignments = new ArrayList<SubjectAssignment>();

    public SubjectRepositoryImpl() {
        seedSubjects();
    }

    /**
     * Materias precargadas para permitir probar la asignación (US-PROF-04)
     * mientras US-MAT-01 no esté implementado.
     */
    private void seedSubjects() {
        if (!subjects.isEmpty()) {
            return;
        }
        save(new Subject("Programación I", true));
        save(new Subject("Base de Datos I", true));
        save(new Subject("Matemática I", true));
        save(new Subject("Sistemas Operativos", false)); // inactiva para pruebas
    }

    @Override
    public Subject findByName(String name) {
        String key = normalize(name);
        if (key == null) {
            return null;
        }
        return subjects.get(key);
    }

    @Override
    public void save(Subject subject) {
        if (subject == null || normalize(subject.getName()) == null) {
            return;
        }
        subjects.put(normalize(subject.getName()), subject);
    }

    @Override
    public void addAssignment(SubjectAssignment assignment) {
        if (assignment == null) {
            return;
        }
        String subjectKey = normalize(assignment.getSubjectName());
        String dniKey = normalizeDni(assignment.getProfessorDni());
        if (subjectKey == null || dniKey == null) {
            return;
        }
        if (existsAssignment(subjectKey, dniKey)) {
            return;
        }
        assignments.add(new SubjectAssignment(subjectKey, dniKey, assignment.getRole()));
    }

    @Override
    public List<SubjectAssignment> findAssignmentsBySubject(String subjectName) {
        List<SubjectAssignment> result = new ArrayList<SubjectAssignment>();
        String key = normalize(subjectName);
        if (key == null) {
            return result;
        }
        for (SubjectAssignment assignment : assignments) {
            if (key.equals(normalize(assignment.getSubjectName()))) {
                result.add(assignment);
            }
        }
        return result;
    }

    @Override
    public boolean existsAssignment(String subjectName, String professorDni) {
        String subjectKey = normalize(subjectName);
        String dniKey = normalizeDni(professorDni);
        if (subjectKey == null || dniKey == null) {
            return false;
        }
        for (SubjectAssignment assignment : assignments) {
            if (subjectKey.equals(normalize(assignment.getSubjectName()))
                    && dniKey.equals(normalizeDni(assignment.getProfessorDni()))) {
                return true;
            }
        }
        return false;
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

    private String normalizeDni(String value) {
        return normalize(value);
    }
}
