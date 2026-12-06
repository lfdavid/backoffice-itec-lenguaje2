package ar.edu.itec.repository.impl;

import java.util.HashMap;
import java.util.Map;

import ar.edu.itec.model.entity.Professor;
import ar.edu.itec.repository.ProfessorRepository;

public class ProfessorRepositoryImpl implements ProfessorRepository {

    private final Map<String, Professor> professors = new HashMap<>();

    public ProfessorRepositoryImpl() {
        seedProfessors();
    }

    /**
     * Carga profesores de prueba en memoria (alineados con UserRepositoryImpl).
     */
    private void seedProfessors() {
        if (!professors.isEmpty()) {
            return;
        }
        save(new Professor("Damian", "Betancur", "20000001", "damian.betancur@itec.edu.ar", "555-2001", true));
        save(new Professor("Ricardo", "Piriz", "20000002", "ricardo.piriz@itec.edu.ar", "555-2002", true));
        save(new Professor("Jose", "Benitez", "20000003", "jose.benitez@itec.edu.ar", "555-2003", true));
    }

    @Override
    public void save(Professor professor) {
        if (professor == null || professor.getDni() == null) {
            return;
        }
        professors.put(normalizeDni(professor.getDni()), professor);
    }

    @Override
    public Professor findByDni(String dni) {
        String key = normalizeDni(dni);
        if (key == null) {
            return null;
        }
        return professors.get(key);
    }

    @Override
    public boolean existsByDni(String dni) {
        String key = normalizeDni(dni);
        return key != null && professors.containsKey(key);
    }

    @Override
    public void update(Professor professor) {
        save(professor);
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
