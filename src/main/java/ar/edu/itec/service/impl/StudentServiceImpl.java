package ar.edu.itec.service.impl;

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

        if (normalizedName == null) {
            errors.add("Nombre es obligatorio.");
        }
        if (normalizedSurname == null) {
            errors.add("Apellido es obligatorio.");
        }

        if (normalizedDni == null) {
            errors.add("DNI es obligatorio.");
        } else if (!DNI_PATTERN.matcher(normalizedDni).matches()) {
            errors.add("DNI inválido (debe contener solo dígitos, entre 7 y 8 caracteres).");
        }

        if (normalizedEmail == null) {
            errors.add("Email es obligatorio.");
        } else if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            errors.add("Email con formato inválido.");
        }

        if (normalizedPhone == null) {
            errors.add("Teléfono es obligatorio.");
        } else if (!PHONE_PATTERN.matcher(normalizedPhone).matches()) {
            errors.add("Teléfono inválido (debe contener solo dígitos, entre 7 y 15 caracteres).");
        }

        if (normalizedDni != null && DNI_PATTERN.matcher(normalizedDni).matches()
                && studentRepository.existsByDni(normalizedDni)) {
            errors.add("DNI ya registrado");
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

        if (normalizedDni == null) {
            lastSearchErrors.add("DNI es obligatorio.");
            return null;
        }
        if (!DNI_PATTERN.matcher(normalizedDni).matches()) {
            lastSearchErrors.add("DNI inválido (debe contener solo dígitos, entre 7 y 8 caracteres).");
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
