package ar.edu.itec.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import ar.edu.itec.model.entity.Professor;
import ar.edu.itec.model.entity.Subject;
import ar.edu.itec.repository.ProfessorRepository;
import ar.edu.itec.repository.SubjectRepository;
import ar.edu.itec.service.ProfessorService;

public class ProfessorServiceImpl implements ProfessorService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern DNI_PATTERN = Pattern.compile("^\\d{7,8}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{7,15}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ ]+$");

    private final ProfessorRepository professorRepository;
    private final SubjectRepository subjectRepository;
    private List<String> lastSearchErrors = new ArrayList<String>();

    public ProfessorServiceImpl(ProfessorRepository professorRepository, SubjectRepository subjectRepository) {
        this.professorRepository = professorRepository;
        this.subjectRepository = subjectRepository;
    }

    @Override
    public List<String> createProfessor(String name, String surname, String dni, String email, String phoneNumber) {
        String normalizedName = normalize(name);
        String normalizedSurname = normalize(surname);
        String normalizedDni = normalize(dni);
        String normalizedEmail = normalize(email);
        String normalizedPhone = normalize(phoneNumber);

        List<String> errors = new ArrayList<String>();

        String nameError = validateName(normalizedName);
        if (nameError != null) {
            errors.add(nameError);
        }
        String surnameError = validateSurname(normalizedSurname);
        if (surnameError != null) {
            errors.add(surnameError);
        }
        String dniError = validateDni(normalizedDni);
        if (dniError != null) {
            errors.add(dniError);
        } else if (professorRepository.existsByDni(normalizedDni)) {
            errors.add("DNI ya registrado");
        }
        String emailError = validateEmail(normalizedEmail);
        if (emailError != null) {
            errors.add(emailError);
        }
        String phoneError = validatePhoneNumber(normalizedPhone);
        if (phoneError != null) {
            errors.add(phoneError);
        }

        if (!errors.isEmpty()) {
            return errors;
        }

        Professor professor = new Professor(normalizedName, normalizedSurname, normalizedDni,
                normalizedEmail, normalizedPhone, true);
        professorRepository.save(professor);
        return errors;
    }

    @Override
    public Professor findByDni(String dni) {
        lastSearchErrors = new ArrayList<String>();
        String normalizedDni = normalize(dni);

        String dniError = validateDniForSearch(normalizedDni);
        if (dniError != null) {
            lastSearchErrors.add(dniError);
            return null;
        }

        Professor professor = professorRepository.findByDni(normalizedDni);
        if (professor == null) {
            lastSearchErrors.add("Profesor no encontrado");
            return null;
        }
        return professor;
    }

    @Override
    public List<String> getLastSearchErrors() {
        return lastSearchErrors;
    }

    @Override
    public List<String> updateProfessor(String dni, String name, String surname, String email, String phoneNumber) {
        List<String> errors = new ArrayList<String>();
        String normalizedDni = normalize(dni);

        String dniError = validateDniForSearch(normalizedDni);
        if (dniError != null) {
            errors.add(dniError);
            return errors;
        }

        Professor professor = professorRepository.findByDni(normalizedDni);
        if (professor == null) {
            errors.add("Profesor no encontrado");
            return errors;
        }

        String normalizedName = normalize(name);
        String normalizedSurname = normalize(surname);
        String normalizedEmail = normalize(email);
        String normalizedPhone = normalize(phoneNumber);

        String nameError = validateName(normalizedName);
        if (nameError != null) {
            errors.add(nameError);
        }
        String surnameError = validateSurname(normalizedSurname);
        if (surnameError != null) {
            errors.add(surnameError);
        }
        String emailError = validateEmail(normalizedEmail);
        if (emailError != null) {
            errors.add(emailError);
        }
        String phoneError = validatePhoneNumber(normalizedPhone);
        if (phoneError != null) {
            errors.add(phoneError);
        }

        if (!errors.isEmpty()) {
            return errors;
        }

        professor.setName(normalizedName);
        professor.setSurname(normalizedSurname);
        professor.setEmail(normalizedEmail);
        professor.setPhoneNumber(normalizedPhone);
        // DNI no editable (identificador).
        professorRepository.update(professor);
        return errors;
    }

    @Override
    public List<String> deactivateProfessor(String dni) {
        List<String> errors = new ArrayList<String>();
        String normalizedDni = normalize(dni);

        String dniError = validateDniForSearch(normalizedDni);
        if (dniError != null) {
            errors.add(dniError);
            return errors;
        }

        Professor professor = professorRepository.findByDni(normalizedDni);
        if (professor == null) {
            errors.add("Profesor no encontrado");
            return errors;
        }
        if (!professor.isActive()) {
            errors.add("El profesor ya se encuentra inactivo.");
            return errors;
        }

        professor.setActive(false);
        professorRepository.update(professor);
        return errors;
    }

    @Override
    public List<String> activateProfessor(String dni) {
        List<String> errors = new ArrayList<String>();
        String normalizedDni = normalize(dni);

        String dniError = validateDniForSearch(normalizedDni);
        if (dniError != null) {
            errors.add(dniError);
            return errors;
        }

        Professor professor = professorRepository.findByDni(normalizedDni);
        if (professor == null) {
            errors.add("Profesor no encontrado");
            return errors;
        }
        if (professor.isActive()) {
            errors.add("El profesor ya se encuentra activo.");
            return errors;
        }

        professor.setActive(true);
        professorRepository.update(professor);
        return errors;
    }

    @Override
    public List<String> assignProfessorToSubject(String professorDni, String subjectCode) {
        List<String> errors = new ArrayList<String>();
        String normalizedDni = normalize(professorDni);
        String normalizedCode = normalize(subjectCode);

        String dniError = validateDniForSearch(normalizedDni);
        if (dniError != null) {
            errors.add(dniError);
        }
        if (normalizedCode == null) {
            errors.add("Código de materia es obligatorio.");
        }
        if (!errors.isEmpty()) {
            return errors;
        }

        Professor professor = professorRepository.findByDni(normalizedDni);
        if (professor == null) {
            errors.add("Profesor no encontrado");
            return errors;
        }
        if (!professor.isActive()) {
            errors.add("No se puede asignar un profesor INACTIVO.");
            return errors;
        }

        Subject subject = subjectRepository.findByCode(normalizedCode);
        if (subject == null) {
            errors.add("Materia no encontrada");
            return errors;
        }
        if (!subject.isActive()) {
            errors.add("No se puede asignar a una materia INACTIVA.");
            return errors;
        }

        if (subjectRepository.existsAssignment(subject.getCode(), professor.getDni())) {
            errors.add("El profesor ya se encuentra asignado a la materia.");
            return errors;
        }

        subjectRepository.assignProfessor(subject.getCode(), professor.getDni());
        return errors;
    }

    @Override
    public List<String> getSubjectSheet(String subjectCode) {
        List<String> lines = new ArrayList<String>();
        String normalizedCode = normalize(subjectCode);
        if (normalizedCode == null) {
            lines.add("[ERROR] Código de materia es obligatorio.");
            return lines;
        }
        Subject subject = subjectRepository.findByCode(normalizedCode);
        if (subject == null) {
            lines.add("[ERROR] Materia no encontrada");
            return lines;
        }

        lines.add("Código: " + subject.getCode());
        lines.add("Materia: " + subject.getName());
        lines.add("Estado: " + (subject.isActive() ? "ACTIVA" : "INACTIVA"));
        lines.add("Profesores asignados:");

        if (subject.getProfessorDnis().isEmpty()) {
            lines.add("- Sin profesores asignados.");
            return lines;
        }

        for (String professorDni : subject.getProfessorDnis()) {
            Professor professor = professorRepository.findByDni(professorDni);
            if (professor == null) {
                lines.add("- DNI " + professorDni + " (profesor no encontrado)");
                continue;
            }
            lines.add("- " + professor.getName() + " " + professor.getSurname()
                    + " | DNI: " + professor.getDni()
                    + " | " + (professor.isActive() ? "ACTIVO" : "INACTIVO"));
        }
        return lines;
    }

    @Override
    public String validateName(String name) {
        String normalized = normalize(name);
        if (normalized == null) {
            return "Nombre es obligatorio.";
        }
        if (!NAME_PATTERN.matcher(normalized).matches()) {
            return "Nombre inválido (solo letras y espacios).";
        }
        return null;
    }

    @Override
    public String validateSurname(String surname) {
        String normalized = normalize(surname);
        if (normalized == null) {
            return "Apellido es obligatorio.";
        }
        if (!NAME_PATTERN.matcher(normalized).matches()) {
            return "Apellido inválido (solo letras y espacios).";
        }
        return null;
    }

    @Override
    public String validateDni(String dni) {
        String normalized = normalize(dni);
        if (normalized == null) {
            return "DNI es obligatorio.";
        }
        if (!DNI_PATTERN.matcher(normalized).matches()) {
            return "DNI inválido (debe contener solo dígitos, entre 7 y 8 caracteres).";
        }
        return null;
    }

    @Override
    public String validateEmail(String email) {
        String normalized = normalize(email);
        if (normalized == null) {
            return "Email es obligatorio.";
        }
        if (!EMAIL_PATTERN.matcher(normalized).matches()) {
            return "Email con formato inválido.";
        }
        return null;
    }

    @Override
    public String validatePhoneNumber(String phoneNumber) {
        String normalized = normalize(phoneNumber);
        if (normalized == null) {
            return "Teléfono es obligatorio.";
        }
        if (!PHONE_PATTERN.matcher(normalized).matches()) {
            return "Teléfono inválido (debe contener solo dígitos, entre 7 y 15 caracteres).";
        }
        return null;
    }

    @Override
    public String validateDniForSearch(String dni) {
        return validateDni(dni);
    }

    @Override
    public boolean existsByDni(String dni) {
        String normalized = normalize(dni);
        return normalized != null && professorRepository.existsByDni(normalized);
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
