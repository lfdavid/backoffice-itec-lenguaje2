package ar.edu.itec.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import ar.edu.itec.model.entity.Student;
import ar.edu.itec.repository.StudentRepository;
import ar.edu.itec.service.StudentService;

public class StudentServiceImpl implements StudentService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern DNI_PATTERN = Pattern.compile("^\\d{7,8}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{7,15}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ ]+$");

    private final StudentRepository studentRepository;
    private List<String> lastSearchErrors = new ArrayList<String>();

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public List<String> createStudent(String name, String surname, String dni, String email, String phoneNumber) {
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
        } else if (studentRepository.existsByDni(normalizedDni)) {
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

        Student student = new Student(normalizedName, normalizedSurname, normalizedDni,
                normalizedEmail, normalizedPhone, true);
        studentRepository.save(student);
        return errors;
    }

    @Override
    public Student findByDni(String dni) {
        lastSearchErrors = new ArrayList<String>();
        String normalizedDni = normalize(dni);

        String dniError = validateDniForSearch(normalizedDni);
        if (dniError != null) {
            lastSearchErrors.add(dniError);
            return null;
        }

        Student student = studentRepository.findByDni(normalizedDni);
        if (student == null) {
            lastSearchErrors.add("Alumno no encontrado");
            return null;
        }
        return student;
    }

    @Override
    public List<String> getLastSearchErrors() {
        return lastSearchErrors;
    }

    @Override
    public List<String> updateStudent(String dni, String name, String surname, String email, String phoneNumber) {
        List<String> errors = new ArrayList<String>();
        String normalizedDni = normalize(dni);

        String dniError = validateDniForSearch(normalizedDni);
        if (dniError != null) {
            errors.add(dniError);
            return errors;
        }

        Student student = studentRepository.findByDni(normalizedDni);
        if (student == null) {
            errors.add("Alumno no encontrado");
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

        student.setName(normalizedName);
        student.setSurname(normalizedSurname);
        student.setEmail(normalizedEmail);
        student.setPhoneNumber(normalizedPhone);
        // DNI no editable (identificador).
        studentRepository.update(student);
        studentRepository.setLastUpdatedAt(normalizedDni, LocalDateTime.now());
        return errors;
    }

    @Override
    public List<String> deactivateStudent(String dni) {
        List<String> errors = new ArrayList<String>();
        String normalizedDni = normalize(dni);

        String dniError = validateDniForSearch(normalizedDni);
        if (dniError != null) {
            errors.add(dniError);
            return errors;
        }

        Student student = studentRepository.findByDni(normalizedDni);
        if (student == null) {
            errors.add("Alumno no encontrado");
            return errors;
        }
        if (!student.isActive()) {
            errors.add("El alumno ya se encuentra inactivo.");
            return errors;
        }

        student.setActive(false);
        studentRepository.update(student);
        return errors;
    }

    @Override
    public LocalDateTime getLastUpdatedAt(String dni) {
        return studentRepository.getLastUpdatedAt(normalize(dni));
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
        return normalized != null && studentRepository.existsByDni(normalized);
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
