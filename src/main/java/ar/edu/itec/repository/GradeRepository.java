package ar.edu.itec.repository;

import java.util.List;

import ar.edu.itec.model.entity.Grade;

public interface GradeRepository {
    void save(Grade grade);

    List<Grade> findAll();
}
