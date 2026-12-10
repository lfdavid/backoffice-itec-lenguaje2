package ar.edu.itec.repository.impl;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import ar.edu.itec.model.entity.Student;
import ar.edu.itec.repository.StudentRepository;

public class StudentRepositoryImpl implements StudentRepository {

    private final Map<String, Student> students = new HashMap<>();
    private final Map<String, LocalDateTime> lastUpdatedAtByDni = new HashMap<>();

    public StudentRepositoryImpl() {
        seedStudents();
    }

    /**
     * Carga alumnos de prueba en memoria para que los servicios de búsqueda/gestión
     * trabajen sobre datos precargados (alineados con UserRepositoryImpl).
     */
    private void seedStudents() {
        if (!students.isEmpty()) {
            return;
        }
        save(new Student("David", "Lopez", "40000001", "david.lopez@itec.edu.ar", "555-1001", true));
        save(new Student("Agustin", "Galeano", "40000002", "agustin.galeano@itec.edu.ar", "555-1002", true));
        save(new Student("Lucas", "Prado", "40000003", "lucas.prado@itec.edu.ar", "555-1003", true));
        save(new Student("Ezequiel", "Fontana", "40000004", "ezequiel.fontana@itec.edu.ar", "555-1004", true));
        save(new Student("Usuario", "Inactivo", "40000999", "inactivo@itec.edu.ar", "555-9999", false));
    }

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

    @Override
    public void update(Student student) {
        save(student);
    }

    @Override
    public void setLastUpdatedAt(String dni, LocalDateTime dateTime) {
        String key = normalizeDni(dni);
        if (key == null || dateTime == null) {
            return;
        }
        lastUpdatedAtByDni.put(key, dateTime);
    }

    @Override
    public LocalDateTime getLastUpdatedAt(String dni) {
        String key = normalizeDni(dni);
        if (key == null) {
            return null;
        }
        return lastUpdatedAtByDni.get(key);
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
