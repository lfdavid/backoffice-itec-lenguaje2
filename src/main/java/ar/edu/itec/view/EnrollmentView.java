package ar.edu.itec.view;

import java.util.ArrayList;
import java.util.List;

import ar.edu.itec.controller.EnrollmentController;
import ar.edu.itec.controller.SubjectController;
import ar.edu.itec.model.entity.Student;
import ar.edu.itec.model.entity.StudentEnrollment;
import ar.edu.itec.model.entity.Subject;
import ar.edu.itec.model.entity.SubjectSection;
import ar.edu.itec.model.enums.CourseStatus;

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
            System.out.println("  2. Listar comisiones");
            System.out.println("  3. Listar inscripciones");
            System.out.println("  4. Actualizar condición de cursada");
            System.out.println("------------------------------------------");
            System.out.println("  0. Volver");
            System.out.println("==========================================");
            option = ConsoleInput.readLine("  Seleccione una opción: ").trim();

            switch (option) {
                case "1":
                    enrollStudent();
                    break;
                case "2":
                    showListSections();
                    break;
                case "3":
                    showListEnrollments();
                    break;
                case "4":
                    showUpdateCourseStatus();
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

    private void showListSections() {
        ConsoleInput.clearScreen();
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|           LISTADO DE COMISIONES        |");
        System.out.println("==========================================");

        List<SubjectSection> sections = enrollmentController.findAllSections();
        if (sections == null || sections.isEmpty()) {
            System.out.println("  (no hay comisiones registradas)");
            ConsoleInput.pause();
            return;
        }

        for (SubjectSection section : sections) {
            Subject subject = subjectController.findByCode(section.getSubjectCode());
            String subjectLabel = subject == null
                    ? section.getSubjectCode()
                    : subject.getCode() + " - " + subject.getName();
            System.out.println("  - Comisión: " + section.getCode());
            System.out.println("    Materia: " + subjectLabel);
            System.out.println("    Estado: " + (section.isActive() ? "ACTIVA" : "INACTIVA"));
            System.out.println();
        }
        ConsoleInput.pause();
    }

    private void showListEnrollments() {
        ConsoleInput.clearScreen();
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|          LISTADO DE INSCRIPCIONES      |");
        System.out.println("==========================================");

        List<StudentEnrollment> enrollments = enrollmentController.listEnrollments();
        if (enrollments == null || enrollments.isEmpty()) {
            System.out.println("  (no hay inscripciones registradas)");
            ConsoleInput.pause();
            return;
        }

        for (StudentEnrollment enrollment : enrollments) {
            Student student = enrollmentController.findStudentByDni(enrollment.getStudentDni());
            SubjectSection section = findSectionByCode(enrollment.getSubjectSectionCode());
            Subject subject = section == null ? null : subjectController.findByCode(section.getSubjectCode());
            String studentLabel = enrollment.getStudentDni();
            if (student != null) {
                studentLabel = student.getDni() + " - " + student.getName() + " " + student.getSurname();
            }
            String sectionLabel = section == null ? enrollment.getSubjectSectionCode() : section.getCode();
            String subjectLabel = subject == null ? "" : " | Materia: " + subject.getCode() + " - " + subject.getName();
            System.out.println("  - Alumno: " + studentLabel);
            System.out.println("    Comisión: " + sectionLabel + subjectLabel);
            System.out.println("    Estado: " + formatStatus(enrollment.getCourseStatus()));
            System.out.println("    Nota final: " + (enrollment.getFinalGrade() == null || enrollment.getFinalGrade().trim().isEmpty() ? "-" : enrollment.getFinalGrade()));
            System.out.println();
        }
        ConsoleInput.pause();
    }

    private void showUpdateCourseStatus() {
        ConsoleInput.clearScreen();
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|    ACTUALIZAR CONDICIÓN DE CURSADA     |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");

        List<StudentEnrollment> allEnrollments = enrollmentController.listEnrollments();
        List<StudentEnrollment> enrollments = new ArrayList<StudentEnrollment>();
        if (allEnrollments != null) {
            for (StudentEnrollment enrollment : allEnrollments) {
                if (enrollment != null && enrollment.getCourseStatus() != CourseStatus.APPROVED) {
                    enrollments.add(enrollment);
                }
            }
        }
        if (enrollments.isEmpty()) {
            System.out.println();
            System.out.println("  [ERROR] No hay inscripciones disponibles para actualizar.");
            ConsoleInput.pause();
            return;
        }

        System.out.println();
        System.out.println("  Seleccione la inscripción:");
        System.out.println("  ----------------------------------------");
        for (int i = 0; i < enrollments.size(); i++) {
            StudentEnrollment enrollment = enrollments.get(i);
            Student student = enrollmentController.findStudentByDni(enrollment.getStudentDni());
            SubjectSection section = findSectionByCode(enrollment.getSubjectSectionCode());
            Subject subject = section == null ? null : subjectController.findByCode(section.getSubjectCode());
            String studentLabel = enrollment.getStudentDni();
            if (student != null) {
                studentLabel = student.getDni() + " - " + student.getName() + " " + student.getSurname();
            }
            String subjectLabel = section == null ? enrollment.getSubjectSectionCode() : section.getCode();
            if (subject != null) {
                subjectLabel = section.getCode() + " (" + subject.getCode() + " - " + subject.getName() + ")";
            }
            System.out.println("  " + (i + 1) + ". " + studentLabel);
            System.out.println("     Comisión: " + subjectLabel + " | Estado: " + formatStatus(enrollment.getCourseStatus()));
            System.out.println();
        }
        System.out.println("  0. Cancelar");

        StudentEnrollment selected;
        while (true) {
            String input = ConsoleInput.readLine("  Seleccione una opción: ").trim();
            if (isCancel(input)) {
                showCancelMessage();
                return;
            }
            int index = parseIndex(input, enrollments.size());
            if (index == -1) {
                showInputError("Opción inválida. Ingrese un número de la lista.");
                continue;
            }
            selected = enrollments.get(index);
            break;
        }

        CourseStatus newStatus = selectCourseStatus();
        if (newStatus == null) {
            return;
        }

        String confirmation = ConsoleInput.readLine("  ¿Confirmar cambio de condición a " + formatStatus(newStatus) + "? (S/N): ").trim();
        if (!isConfirmed(confirmation)) {
            showCancelMessage();
            return;
        }

        List<String> errors = enrollmentController.updateCourseStatus(selected.getStudentDni(), selected.getSubjectSectionCode(), newStatus);
        System.out.println();
        if (errors.isEmpty()) {
            System.out.println("  Condición de cursada actualizada correctamente.");
        } else {
            System.out.println("  No se pudo actualizar la condición de cursada:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private CourseStatus selectCourseStatus() {
        System.out.println();
        System.out.println("  Seleccione la nueva condición:");
        System.out.println("  1. REGULAR");
        System.out.println("  2. NON_REGULAR (Libre)");
        System.out.println("  0. Cancelar");
        while (true) {
            String input = ConsoleInput.readLine("  Seleccione una opción: ").trim();
            if (isCancel(input)) {
                showCancelMessage();
                return null;
            }
            if ("1".equals(input)) {
                return CourseStatus.REGULAR;
            }
            if ("2".equals(input)) {
                return CourseStatus.NON_REGULAR;
            }
            showInputError("Opción inválida. Seleccione 1 (REGULAR) o 2 (NON_REGULAR).");
        }
    }

    private SubjectSection findSectionByCode(String sectionCode) {
        List<SubjectSection> sections = enrollmentController.findAllSections();
        if (sections == null || sectionCode == null) {
            return null;
        }
        String wanted = sectionCode.trim();
        for (SubjectSection section : sections) {
            if (section.getCode() != null && section.getCode().equalsIgnoreCase(wanted)) {
                return section;
            }
        }
        return null;
    }

    private String formatStatus(CourseStatus status) {
        if (status == null) {
            return "";
        }
        return status.name();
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

    private void showCancelMessage() {
        System.out.println();
        System.out.println("  Operación cancelada.");
        ConsoleInput.pause();
    }
}
