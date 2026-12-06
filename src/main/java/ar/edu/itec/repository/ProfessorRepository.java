package ar.edu.itec.repository;

import ar.edu.itec.model.entity.Professor;

public interface ProfessorRepository {
    void save(Professor professor);

    Professor findByDni(String dni);

    boolean existsByDni(String dni);

    void update(Professor professor);
}
