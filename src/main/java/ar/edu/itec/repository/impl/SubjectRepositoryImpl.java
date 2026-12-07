package ar.edu.itec.repository.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
     * y facilitar pruebas manuales de MAT.
     */
    private void seedSubjects() {
        if (!subjects.isEmpty()) {
            return;
        }
        save(new Subject("PROG1", "Programación I", true));
        save(new Subject("BD1", "Base de Datos I", true));
        save(new Subject("MAT1", "Matemática I", true));
        save(new Subject("SO1", "Sistemas Operativos", false)); // inactiva para pruebas
    }

    @Override
    public Subject findByCode(String code) {
        String key = normalize(code);
        if (key == null) {
            return null;
        }
        return subjects.get(key);
    }

    @Override
    public boolean existsByCode(String code) {
        return findByCode(code) != null;
    }

    @Override
    public void save(Subject subject) {
        if (subject == null || normalize(subject.getCode()) == null) {
            return;
        }
        subjects.put(normalize(subject.getCode()), subject);
    }

    @Override
    public void update(String currentCode, Subject subject) {
        if (subject == null || normalize(subject.getCode()) == null) {
            return;
        }
        String currentKey = normalize(currentCode);
        String newKey = normalize(subject.getCode());
        if (currentKey != null && !currentKey.equals(newKey)) {
            subjects.remove(currentKey);
            replaceCodeReferences(currentKey, newKey);
        }
        subjects.put(newKey, subject);
    }

    @Override
    public boolean existsAssignment(String subjectCode, String professorDni) {
        Subject subject = findByCode(subjectCode);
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
    public void assignProfessor(String subjectCode, String professorDni) {
        Subject subject = findByCode(subjectCode);
        String dniKey = normalizeDni(professorDni);
        if (subject == null || dniKey == null) {
            return;
        }
        if (existsAssignment(subjectCode, dniKey)) {
            return;
        }
        subject.getProfessorDnis().add(dniKey);
    }

    @Override
    public boolean existsPrerequisite(String subjectCode, String prerequisiteCode) {
        Subject subject = findByCode(subjectCode);
        String prerequisiteKey = normalize(prerequisiteCode);
        if (subject == null || prerequisiteKey == null) {
            return false;
        }
        for (String existing : subject.getPrerequisiteCodes()) {
            if (prerequisiteKey.equals(normalize(existing))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void addPrerequisite(String subjectCode, String prerequisiteCode) {
        Subject subject = findByCode(subjectCode);
        Subject prerequisite = findByCode(prerequisiteCode);
        if (subject == null || prerequisite == null) {
            return;
        }
        String prerequisiteKey = normalize(prerequisite.getCode());
        if (existsPrerequisite(subjectCode, prerequisiteKey)) {
            return;
        }
        subject.getPrerequisiteCodes().add(prerequisiteKey);
    }

    @Override
    public List<String> getPrerequisiteCodes(String subjectCode) {
        Subject subject = findByCode(subjectCode);
        if (subject == null) {
            return new ArrayList<String>();
        }
        return new ArrayList<String>(subject.getPrerequisiteCodes());
    }

    private void replaceCodeReferences(String oldCodeKey, String newCodeKey) {
        for (Subject subject : subjects.values()) {
            List<String> codes = subject.getPrerequisiteCodes();
            for (int i = 0; i < codes.size(); i++) {
                if (oldCodeKey.equals(normalize(codes.get(i)))) {
                    codes.set(i, newCodeKey);
                }
            }
        }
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
