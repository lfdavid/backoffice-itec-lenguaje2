package ar.edu.itec.repository;

import java.util.List;

import ar.edu.itec.model.entity.SubjectSection;

public interface SubjectSectionRepository {
    SubjectSection findByCode(String code);

    List<SubjectSection> findAll();

    List<SubjectSection> findBySubjectCode(String subjectCode);
}
