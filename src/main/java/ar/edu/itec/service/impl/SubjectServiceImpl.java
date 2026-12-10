package ar.edu.itec.service.impl;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import ar.edu.itec.model.entity.Subject;
import ar.edu.itec.repository.SubjectRepository;
import ar.edu.itec.service.SubjectService;

public class SubjectServiceImpl implements SubjectService {

    private final SubjectRepository subjectRepository;
    private List<String> lastSearchErrors = new ArrayList<String>();

    public SubjectServiceImpl(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    @Override
    public List<String> createSubject(String code, String name) {
        String normalizedCode = normalize(code);
        String normalizedName = normalize(name);

        List<String> errors = new ArrayList<String>();

        String codeError = validateCode(normalizedCode);
        if (codeError != null) {
            errors.add(codeError);
        } else if (subjectRepository.existsByCode(normalizedCode)) {
            errors.add("Código ya registrado");
        }

        String nameError = validateName(normalizedName);
        if (nameError != null) {
            errors.add(nameError);
        }

        if (!errors.isEmpty()) {
            return errors;
        }

        subjectRepository.save(new Subject(normalizedCode, normalizedName, true));
        return errors;
    }

    @Override
    public Subject findByCode(String code) {
        lastSearchErrors = new ArrayList<String>();
        String normalizedCode = normalize(code);

        String codeError = validateCodeForSearch(normalizedCode);
        if (codeError != null) {
            lastSearchErrors.add(codeError);
            return null;
        }

        Subject subject = subjectRepository.findByCode(normalizedCode);
        if (subject == null) {
            lastSearchErrors.add("Materia no encontrada");
            return null;
        }
        return subject;
    }

    @Override
    public List<String> getLastSearchErrors() {
        return lastSearchErrors;
    }

    @Override
    public List<Subject> findAll() {
        return subjectRepository.findAll();
    }

    @Override
    public List<String> updateSubject(String currentCode, String code, String name) {
        List<String> errors = new ArrayList<String>();
        String normalizedCurrentCode = normalize(currentCode);

        String currentCodeError = validateCodeForSearch(normalizedCurrentCode);
        if (currentCodeError != null) {
            errors.add(currentCodeError);
            return errors;
        }

        Subject subject = subjectRepository.findByCode(normalizedCurrentCode);
        if (subject == null) {
            errors.add("Materia no encontrada");
            return errors;
        }

        String normalizedCode = normalize(code);
        String normalizedName = normalize(name);

        String codeError = validateCode(normalizedCode);
        if (codeError != null) {
            errors.add(codeError);
        } else {
            Subject existing = subjectRepository.findByCode(normalizedCode);
            if (existing != null && existing != subject) {
                errors.add("Código ya registrado");
            }
        }

        String nameError = validateName(normalizedName);
        if (nameError != null) {
            errors.add(nameError);
        }

        if (!errors.isEmpty()) {
            return errors;
        }

        subject.setCode(normalizedCode);
        subject.setName(normalizedName);
        subjectRepository.update(normalizedCurrentCode, subject);
        return errors;
    }

    @Override
    public List<String> deactivateSubject(String code) {
        List<String> errors = new ArrayList<String>();
        String normalizedCode = normalize(code);

        String codeError = validateCodeForSearch(normalizedCode);
        if (codeError != null) {
            errors.add(codeError);
            return errors;
        }

        Subject subject = subjectRepository.findByCode(normalizedCode);
        if (subject == null) {
            errors.add("Materia no encontrada");
            return errors;
        }
        if (!subject.isActive()) {
            errors.add("La materia ya se encuentra inactiva.");
            return errors;
        }

        subject.setActive(false);
        subjectRepository.update(subject.getCode(), subject);
        return errors;
    }

    @Override
    public List<String> activateSubject(String code) {
        List<String> errors = new ArrayList<String>();
        String normalizedCode = normalize(code);

        String codeError = validateCodeForSearch(normalizedCode);
        if (codeError != null) {
            errors.add(codeError);
            return errors;
        }

        Subject subject = subjectRepository.findByCode(normalizedCode);
        if (subject == null) {
            errors.add("Materia no encontrada");
            return errors;
        }
        if (subject.isActive()) {
            errors.add("La materia ya se encuentra activa.");
            return errors;
        }

        subject.setActive(true);
        subjectRepository.update(subject.getCode(), subject);
        return errors;
    }

    @Override
    public List<String> addPrerequisite(String subjectCode, String prerequisiteCode) {
        List<String> errors = new ArrayList<String>();
        String normalizedSubjectCode = normalize(subjectCode);
        String normalizedPrerequisiteCode = normalize(prerequisiteCode);

        if (normalizedSubjectCode == null) {
            errors.add("Código de materia es obligatorio.");
        }
        if (normalizedPrerequisiteCode == null) {
            errors.add("Código de correlativa es obligatorio.");
        }
        if (!errors.isEmpty()) {
            return errors;
        }

        Subject subject = subjectRepository.findByCode(normalizedSubjectCode);
        if (subject == null) {
            errors.add("Materia no encontrada");
        }

        Subject prerequisite = subjectRepository.findByCode(normalizedPrerequisiteCode);
        if (prerequisite == null) {
            errors.add("Materia correlativa no encontrada");
        }

        if (!errors.isEmpty()) {
            return errors;
        }

        String subjectKey = normalize(subject.getCode());
        String prerequisiteKey = normalize(prerequisite.getCode());

        if (subjectKey.equals(prerequisiteKey)) {
            errors.add("Una materia no puede ser correlativa de sí misma.");
            return errors;
        }

        if (!subject.isActive()) {
            errors.add("No se puede definir correlativas para una materia INACTIVA.");
            return errors;
        }
        if (!prerequisite.isActive()) {
            errors.add("No se puede usar una materia INACTIVA como correlativa.");
            return errors;
        }

        if (subjectRepository.existsPrerequisite(subjectKey, prerequisiteKey)) {
            errors.add("La correlativa ya se encuentra registrada para la materia.");
            return errors;
        }

        if (createsCycle(subjectKey, prerequisiteKey)) {
            errors.add("La operación genera un ciclo de correlatividades.");
            return errors;
        }

        subjectRepository.addPrerequisite(subjectKey, prerequisiteKey);
        return errors;
    }

    private boolean createsCycle(String subjectCode, String prerequisiteCode) {
        // Adding edge subject -> prerequisite creates a cycle if prerequisite can reach subject.
        Set<String> visited = new HashSet<String>();
        Deque<String> queue = new ArrayDeque<String>();
        queue.add(normalize(prerequisiteCode));

        while (!queue.isEmpty()) {
            String current = normalize(queue.poll());
            if (current == null || !visited.add(current)) {
                continue;
            }
            if (current.equals(normalize(subjectCode))) {
                return true;
            }
            List<String> prerequisites = subjectRepository.getPrerequisiteCodes(current);
            for (String next : prerequisites) {
                String normalizedNext = normalize(next);
                if (normalizedNext != null && !visited.contains(normalizedNext)) {
                    queue.add(normalizedNext);
                }
            }
        }
        return false;
    }

    @Override
    public String validateCode(String code) {
        String normalized = normalize(code);
        if (normalized == null) {
            return "Código es obligatorio.";
        }
        return null;
    }

    @Override
    public String validateName(String name) {
        String normalized = normalize(name);
        if (normalized == null) {
            return "Nombre es obligatorio.";
        }
        return null;
    }

    @Override
    public String validateCodeForSearch(String code) {
        return validateCode(code);
    }

    @Override
    public boolean existsByCode(String code) {
        String normalized = normalize(code);
        return normalized != null && subjectRepository.existsByCode(normalized);
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed;
    }
}
