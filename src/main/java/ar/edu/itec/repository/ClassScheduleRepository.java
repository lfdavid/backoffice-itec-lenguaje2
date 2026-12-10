package ar.edu.itec.repository;

import java.util.List;

import ar.edu.itec.model.entity.ClassSchedule;

public interface ClassScheduleRepository {
    ClassSchedule findByCode(String code);

    List<ClassSchedule> findAll();

    List<ClassSchedule> findBySubjectSectionCode(String subjectSectionCode);
}
