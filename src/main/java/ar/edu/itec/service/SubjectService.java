package ar.edu.itec.service;

import java.util.List;

import ar.edu.itec.model.entity.Subject;

public interface SubjectService {
    List<String> createSubject(String code, String name);

    Subject findByCode(String code);

    List<String> getLastSearchErrors();

    List<String> updateSubject(String currentCode, String code, String name);

    String validateCode(String code);

    String validateName(String name);

    String validateCodeForSearch(String code);

    boolean existsByCode(String code);
}
