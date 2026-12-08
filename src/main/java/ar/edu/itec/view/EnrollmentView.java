package ar.edu.itec.view;

import java.util.ArrayList;
import java.util.List;

import ar.edu.itec.controller.EnrollmentController;
import ar.edu.itec.controller.SubjectController;
import ar.edu.itec.model.entity.Student;
import ar.edu.itec.model.entity.Subject;
import ar.edu.itec.model.entity.SubjectSection;

public class EnrollmentView {

    private final EnrollmentController enrollmentController;
    private final SubjectController subjectController;

    public EnrollmentView(EnrollmentController enrollmentController, SubjectController subjectController) {
        this.enrollmentController = enrollmentController;
        this.subjectController = subjectController;
    }

    public void showMenu() {
        String option;
        do {
            ConsoleInput.clearScreen();
            System.out.println("==========================================");
            System.out.println("|         BACKOFFICE ITEC N°1            |");
            System.out.println("|       GESTIÓN DE INSCRIPCIONES         |");
            System.out.println("==========================================");
            System.out.println("  1. Inscribir alumno a comisión");
            System.out.println("------------------------------------------");
            System.out.println("  0. Volver");
            System.out.println("==========================================");
            option = ConsoleInput.readLine("  Seleccione una opción: ").trim();

            switch (option) {
                case "1":
                    enrollStudent();
                    break;
                case "0":
                    break;
                default:
                    System.out.println();
                    System.out.println("  [ERROR] Opción inválida.");
                    ConsoleInput.pause();
            }
        } while (!"0".equals(option));
    }

    private void enrollStudent() {
        ConsoleInput.clearScreen();
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|      INSCRIBIR ALUMNO A COMISIÓN       |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");

        Student student = askStudentByDni();
        if (student == null) {
            return;
        }

        System.out.println();
        System.out.println("  Alumno seleccionado");
        System.out.println("  ----------------------------------------");
        System.out.println("  DNI: " + student.getDni());
        System.out.println("  Nombre: " + student.getName() + " " + student.getSurname());
        System.out.println("  Estado: " + (student.isActive() ? "ACTIVO" : "INACTIVO"));

        SubjectSection section = selectSectionFromList();
        if (section == null) {
            return;
        }

        Subject subject = subjectController.findByCode(section.getSubjectCode());
        String subjectLabel = subject == null
                ? section.getSubjectCode()
                : subject.getCode() + " - " + subject.getName();

        System.out.println();
        System.out.println("  Se registrará inscripción:");
        System.out.println("  Alumno: " + student.getDni() + " - " + student.getName() + " " + student.getSurname());
        System.out.println("  Comisión: " + section.getCode() + " (" + subjectLabel + ")");
        String confirmation = ConsoleInput.readLine("  ¿Confirmar inscripción? (S/N): ").trim();
        if (!isConfirmed(confirmation)) {
            showCancelMessage();
            return;
        }

        List<String> errors = enrollmentController.enrollStudentInSection(student.getDni(), section.getCode());
        System.out.println();
        if (errors.isEmpty()) {
            System.out.println("  Inscripción registrada correctamente.");
            System.out.println("  Estado de cursada: IN_PROGRESS (Cursando)");
        } else {
            System.out.println("  No se pudo registrar la inscripción:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private Student askStudentByDni() {
        while (true) {
            String dni = ConsoleInput.readLine("  DNI del alumno: ").trim();
            if (isCancel(dni)) {
                showCancelMessage();
                return null;
            }
            if (dni.isEmpty()) {
                showInputError("DNI es obligatorio.");
                continue;
            }

            Student student = enrollmentController.findStudentByDni(dni);
            List<String> errors = enrollmentController.getLastStudentSearchErrors();
            if (student == null) {
                System.out.println();
                if (errors == null || errors.isEmpty()) {
                    System.out.println("  [ERROR] Alumno no encontrado");
                } else {
                    for (String error : errors) {
                        System.out.println("  [ERROR] " + error);
                    }
                }
                ConsoleInput.pause();
                return null;
            }
            return student;
        }
    }

    private SubjectSection selectSectionFromList() {
        List<SubjectSection> sections = enrollmentController.findAllSections();
        List<SubjectSection> available = new ArrayList<SubjectSection>();
        for (SubjectSection section : sections) {
            if (!section.isActive()) {
                continue;
            }
            Subject subject = subjectController.findByCode(section.getSubjectCode());
            if (subject == null || !subject.isActive()) {
                continue;
            }
            available.add(section);
        }

        if (available.isEmpty()) {
            System.out.println();
            System.out.println("  No hay comisiones ACTIVAS disponibles para inscribir.");
            ConsoleInput.pause();
            return null;
        }

        System.out.println();
        System.out.println("  Seleccione la COMISIÓN (materia a cursar):");
        System.out.println("  ----------------------------------------");
        for (int i = 0; i < available.size(); i++) {
            SubjectSection section = available.get(i);
            Subject subject = subjectController.findByCode(section.getSubjectCode());
            String subjectLabel = subject == null
                    ? section.getSubjectCode()
                    : subject.getCode() + " - " + subject.getName();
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
            int index;
            try {
                index = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                showInputError("Opción inválida. Ingrese un número de la lista.");
                continue;
            }
            if (index < 1 || index > available.size()) {
                showInputError("Opción inválida. Ingrese un número de la lista.");
                continue;
            }
            return available.get(index - 1);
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
