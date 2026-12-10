package ar.edu.itec.repository;

import java.time.LocalDateTime;

import ar.edu.itec.model.entity.Student;

public interface StudentRepository {
    void save(Student student);

    Student findByDni(String dni);

    boolean existsByDni(String dni);

    void update(Student student);

    void setLastUpdatedAt(String dni, LocalDateTime dateTime);

    LocalDateTime getLastUpdatedAt(String dni);
}
