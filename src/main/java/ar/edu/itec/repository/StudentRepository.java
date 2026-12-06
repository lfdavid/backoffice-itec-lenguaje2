package ar.edu.itec.repository;

import ar.edu.itec.model.entity.Student;

public interface StudentRepository {
    void save(Student student);

    Student findByDni(String dni);

    boolean existsByDni(String dni);
}
