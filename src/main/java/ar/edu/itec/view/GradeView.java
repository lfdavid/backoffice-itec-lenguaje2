package ar.edu.itec.view;

import java.util.List;

import ar.edu.itec.controller.GradeController;
import ar.edu.itec.controller.StudentController;
import ar.edu.itec.controller.SubjectController;
import ar.edu.itec.model.entity.Student;
import ar.edu.itec.model.entity.StudentEnrollment;
import ar.edu.itec.model.entity.Subject;
import ar.edu.itec.model.entity.SubjectSection;
import ar.edu.itec.model.entity.User;
import ar.edu.itec.model.enums.EvaluationType;

public class GradeView {

    private final GradeController gradeController;
    private final SubjectController subjectController;
    private final StudentController studentController;

    public GradeView(GradeController gradeController, SubjectController subjectController,
            StudentController studentController) {
        this.gradeController = gradeController;
        this.subjectController = subjectController;
        this.studentController = studentController;
    }

    public void showRegisterGrade(User teacherUser) {
        ConsoleInput.clearScreen();
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|         REGISTRAR CALIFICACIÓN         |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");

        String teacherDni = teacherUser != null && teacherUser.getPerson() != null ? teacherUser.getPerson().getDni() : null;
        if (teacherDni == null || teacherDni.trim().isEmpty()) {
            System.out.println();
            System.out.println("  [ERROR] No se pudo identificar al docente autenticado.");
            ConsoleInput.pause();
            return;
        }

        SubjectSection section = selectSection(teacherDni);
        if (section == null) {
            return;
        }
        StudentEnrollment enrollment = selectEnrollment(section);
        if (enrollment == null) {
            return;
        }
        EvaluationType type = selectEvaluationType();
        if (type == null) {
            return;
        }
        Integer value = askGradeValue();
        if (value == null) {
            return;
        }

        String confirmation = ConsoleInput.readLine("  ¿Confirmar registro de nota? (S/N): ").trim();
        if (!isConfirmed(confirmation)) {
            showCancelMessage();
            return;
        }

        List<String> errors = gradeController.registerGrade(teacherDni, section.getCode(), enrollment.getStudentDni(), type, value);
        System.out.println();
        if (errors.isEmpty()) {
            System.out.println("  Calificación registrada correctamente.");
            if (type == EvaluationType.FINAL) {
                if (value != null && value.intValue() >= 6) {
                    System.out.println("  Resultado final: APROBADO (la inscripción pasa a estado APPROVED).");
                } else {
                    System.out.println("  Resultado final: NO APROBADO (la inscripción mantiene su condición actual).");
                }
            }
        } else {
            System.out.println("  No se pudo registrar la calificación:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private SubjectSection selectSection(String teacherDni) {
        List<SubjectSection> sections = gradeController.findSectionsAssignedToProfessor(teacherDni);
        if (sections == null || sections.isEmpty()) {
            System.out.println();
            System.out.println("  [ERROR] No tiene comisiones/materias asignadas para registrar calificaciones.");
            ConsoleInput.pause();
            return null;
        }
        System.out.println();
        System.out.println("  Seleccione la comisión:");
        System.out.println("  ----------------------------------------");
        for (int i = 0; i < sections.size(); i++) {
            SubjectSection section = sections.get(i);
            Subject subject = subjectController.findByCode(section.getSubjectCode());
            String subjectLabel = subject == null ? section.getSubjectCode() : subject.getCode() + " - " + subject.getName();
            System.out.println("  " + (i + 1) + ". " + section.getCode() + " | " + subjectLabel);
            System.out.println();
        }
        System.out.println("  0. Cancelar");
        while (true) {
            String input = ConsoleInput.readLine("  Seleccione una opción: ").trim();
            if (isCancel(input)) {
                showCancelMessage();
                return null;
            }
            int index = parseIndex(input, sections.size());
            if (index == -1) {
                showInputError("Opción inválida. Ingrese un número de la lista.");
                continue;
            }
            return sections.get(index);
        }
    }

    private StudentEnrollment selectEnrollment(SubjectSection section) {
        List<StudentEnrollment> enrollments = gradeController.findEnrollmentsBySection(section.getCode());
        if (enrollments == null || enrollments.isEmpty()) {
            System.out.println();
            System.out.println("  [ERROR] No hay alumnos inscriptos en la comisión.");
            ConsoleInput.pause();
            return null;
        }
        System.out.println();
        System.out.println("  Seleccione el alumno:");
        System.out.println("  ----------------------------------------");
        for (int i = 0; i < enrollments.size(); i++) {
            StudentEnrollment enrollment = enrollments.get(i);
            Student student = studentController.findByDni(enrollment.getStudentDni());
            String label = enrollment.getStudentDni();
            if (student != null) {
                label = student.getDni() + " - " + student.getName() + " " + student.getSurname();
            }
            System.out.println("  " + (i + 1) + ". " + label + " | Estado: " + enrollment.getCourseStatus());
            System.out.println();
        }
        System.out.println("  0. Cancelar");
        while (true) {
            String input = ConsoleInput.readLine("  Seleccione una opción: ").trim();
            if (isCancel(input)) {
                showCancelMessage();
                return null;
            }
            int index = parseIndex(input, enrollments.size());
            if (index == -1) {
                showInputError("Opción inválida. Ingrese un número de la lista.");
                continue;
            }
            return enrollments.get(index);
        }
    }

    private EvaluationType selectEvaluationType() {
        System.out.println();
        System.out.println("  Seleccione el tipo de nota:");
        System.out.println("  1. Parcial (MIDTERM)");
        System.out.println("  2. Final (FINAL)");
        System.out.println("  0. Cancelar");
        while (true) {
            String input = ConsoleInput.readLine("  Seleccione una opción: ").trim();
            if (isCancel(input)) {
                showCancelMessage();
                return null;
            }
            if ("1".equals(input)) {
                return EvaluationType.MIDTERM;
            }
            if ("2".equals(input)) {
                return EvaluationType.FINAL;
            }
            showInputError("Opción inválida. Seleccione 1 (Parcial) o 2 (Final).");
        }
    }

    private Integer askGradeValue() {
        while (true) {
            String input = ConsoleInput.readLine("  Nota (1 a 10, entero): ").trim();
            if (isCancel(input)) {
                showCancelMessage();
                return null;
            }
            try {
                int value = Integer.parseInt(input);
                if (value < 1 || value > 10) {
                    showInputError("La nota debe ser un número entero entre 1 y 10.");
                    continue;
                }
                return Integer.valueOf(value);
            } catch (NumberFormatException e) {
                showInputError("La nota debe ser un número entero entre 1 y 10.");
            }
        }
    }

    private int parseIndex(String input, int size) {
        try {
            int value = Integer.parseInt(input);
            if (value < 1 || value > size) {
                return -1;
            }
            return value - 1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private boolean isConfirmed(String value) {
        if (value == null) {
            return false;
        }
        String normalized = value.trim();
        return "S".equalsIgnoreCase(normalized) || "SI".equalsIgnoreCase(normalized);
    }

    private boolean isCancel(String value) {
        return value != null && "0".equals(value.trim());
    }

    private void showInputError(String message) {
        System.out.println();
        System.out.println("  [ERROR] " + message);
        ConsoleInput.readLine("  Presione Enter para reintentar...");
        System.out.println();
    }

    private void showCancelMessage() {
        System.out.println();
        System.out.println("  Operación cancelada.");
        ConsoleInput.pause();
    }
}
