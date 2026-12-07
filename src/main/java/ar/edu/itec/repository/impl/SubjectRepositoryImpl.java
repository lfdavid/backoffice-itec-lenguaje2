package ar.edu.itec.repository.impl;

import java.util.HashMap;
import java.util.Map;

import ar.edu.itec.model.entity.Subject;
import ar.edu.itec.repository.SubjectRepository;

public class SubjectRepositoryImpl implements SubjectRepository {

    private final Map<String, Subject> subjects = new HashMap<String, Subject>();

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
    public boolean existsAssignment(String subjectName, String professorDni) {
        Subject subject = findByName(subjectName);
        String dniKey = normalizeDni(professorDni);
        if (subject == null || dniKey == null) {
            return false;
        }
        for (String assignedDni : subject.getProfessorDnis()) {
            if (dniKey.equals(normalizeDni(assignedDni))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void assignProfessor(String subjectName, String professorDni) {
        Subject subject = findByName(subjectName);
        String dniKey = normalizeDni(professorDni);
        if (subject == null || dniKey == null) {
            return;
        }
        if (existsAssignment(subjectName, dniKey)) {
            return;
        }
        subject.getProfessorDnis().add(dniKey);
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
