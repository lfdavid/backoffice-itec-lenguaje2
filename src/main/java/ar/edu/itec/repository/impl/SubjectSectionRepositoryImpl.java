package ar.edu.itec.repository.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ar.edu.itec.model.entity.SubjectSection;
import ar.edu.itec.repository.SubjectSectionRepository;

public class SubjectSectionRepositoryImpl implements SubjectSectionRepository {

    private final Map<String, SubjectSection> sections = new HashMap<String, SubjectSection>();

    public SubjectSectionRepositoryImpl() {
        seedSections();
    }

    /**
     * Comisiones de prueba para poder inscribir alumnos por comisión (US-INS-01).
     * Se crean una comisión ACTIVA por materia existente.
     */
    private void seedSections() {
        if (!sections.isEmpty()) {
            return;
        }
        save(new SubjectSection("IP-1A", "IP", true));
        save(new SubjectSection("LENG1-1A", "LENG1", true));
        save(new SubjectSection("SO-1A", "SO", true));
        save(new SubjectSection("LENG2-1A", "LENG2", true));
        save(new SubjectSection("POO-1A", "POO", true));
        save(new SubjectSection("ANSI-1A", "ANSI", true));
    }

    @Override
    public SubjectSection findByCode(String code) {
        String key = normalize(code);
        if (key == null) {
            return null;
        }
        return sections.get(key);
    }

    @Override
    public List<SubjectSection> findAll() {
        List<SubjectSection> result = new ArrayList<SubjectSection>(sections.values());
        result.sort((a, b) -> {
            String ca = a.getCode() == null ? "" : a.getCode().trim().toLowerCase();
            String cb = b.getCode() == null ? "" : b.getCode().trim().toLowerCase();
            return ca.compareTo(cb);
        });
        return result;
    }

    @Override
    public List<SubjectSection> findBySubjectCode(String subjectCode) {
        String subjectKey = normalize(subjectCode);
        List<SubjectSection> result = new ArrayList<SubjectSection>();
        if (subjectKey == null) {
            return result;
        }
        for (SubjectSection section : findAll()) {
            if (subjectKey.equals(normalize(section.getSubjectCode()))) {
                result.add(section);
            }
        }
        return result;
    }

    private void save(SubjectSection section) {
        if (section == null || normalize(section.getCode()) == null) {
            return;
        }
        sections.put(normalize(section.getCode()), section);
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return null;
        }
        return normalized;
    }
}
