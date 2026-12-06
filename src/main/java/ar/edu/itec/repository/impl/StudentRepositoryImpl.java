package ar.edu.itec.repository.impl;

import java.util.HashMap;
import java.util.Map;

import ar.edu.itec.model.entity.Student;
import ar.edu.itec.repository.StudentRepository;

public class StudentRepositoryImpl implements StudentRepository {

    private final Map<String, Student> students = new HashMap<>();

    @Override
    public void save(Student student) {
        if (student == null || student.getDni() == null) {
            return;
        }
        students.put(normalizeDni(student.getDni()), student);
    }

    @Override
    public Student findByDni(String dni) {
        String key = normalizeDni(dni);
        if (key == null) {
            return null;
        }
        return students.get(key);
    }

    @Override
    public boolean existsByDni(String dni) {
        String key = normalizeDni(dni);
        return key != null && students.containsKey(key);
    }

    private String normalizeDni(String dni) {
        if (dni == null) {
            return null;
        }
        String normalized = dni.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return null;
        }
        return normalized;
    }
}
