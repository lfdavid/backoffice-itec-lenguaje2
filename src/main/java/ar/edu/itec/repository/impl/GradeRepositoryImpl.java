package ar.edu.itec.repository.impl;

import java.util.ArrayList;
import java.util.List;

import ar.edu.itec.model.entity.Grade;
import ar.edu.itec.repository.GradeRepository;

public class GradeRepositoryImpl implements GradeRepository {

    private final List<Grade> grades = new ArrayList<Grade>();

    @Override
    public void save(Grade grade) {
        if (grade == null) {
            return;
        }
        grades.add(grade);
    }

    @Override
    public List<Grade> findAll() {
        return new ArrayList<Grade>(grades);
    }
}
