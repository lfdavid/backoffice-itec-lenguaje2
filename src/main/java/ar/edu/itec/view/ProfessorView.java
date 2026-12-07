package ar.edu.itec.view;

import java.util.List;

import ar.edu.itec.controller.ProfessorController;
import ar.edu.itec.model.entity.Professor;

public class ProfessorView {

    private final ProfessorController controller;

    public ProfessorView(ProfessorController controller) {
        this.controller = controller;
    }

    public void showMenu() {
        String option;
        do {
            ConsoleInput.clearScreen();
            System.out.println("==========================================");
            System.out.println("|         BACKOFFICE ITEC N°1            |");
            System.out.println("|       GESTIÓN DE PROFESORES            |");
            System.out.println("==========================================");
            System.out.println("  1. Crear profesor");
            System.out.println("  2. Consultar profesor por DNI");
            System.out.println("  3. Modificar profesor");
            System.out.println("  4. Baja lógica de profesor");
            System.out.println("  5. Reactivar profesor");
            System.out.println("  6. Asignar profesor a materia");
            System.out.println("  7. Ver ficha de materia");
            System.out.println("------------------------------------------");
            System.out.println("  0. Volver");
            System.out.println("==========================================");
            option = ConsoleInput.readLine("  Seleccione una opción: ").trim();

            switch (option) {
                case "1":
                    createProfessor();
                    break;
                case "2":
                    searchProfessorByDni();
                    break;
                case "3":
                    updateProfessor();
                    break;
                case "4":
                    deactivateProfessor();
                    break;
                case "5":
                    activateProfessor();
                    break;
                case "6":
                    assignProfessorToSubject();
                    break;
                case "7":
                    showSubjectSheet();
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

    private void createProfessor() {
        ConsoleInput.clearScreen();
        printCreateHeader();

        String name = askName();
        if (name == null) {
            return;
        }
        String surname = askSurname();
        if (surname == null) {
            return;
        }
        String dni = askDniForCreate();
        if (dni == null) {
            return;
        }
        String email = askEmail();
        if (email == null) {
            return;
        }
        String phone = askPhone();
        if (phone == null) {
            return;
        }

        List<String> errors = controller.createProfessor(name, surname, dni, email, phone);
        System.out.println();
        if (errors.isEmpty()) {
            System.out.println("  Profesor creado correctamente.");
            System.out.println("  Estado: ACTIVO");
        } else {
            System.out.println("  No se pudo crear el profesor:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private void searchProfessorByDni() {
        ConsoleInput.clearScreen();
        printSearchHeader();

        while (true) {
            String dni = ConsoleInput.readLine("  DNI: ").trim();
            if (isCancel(dni)) {
                showCancelMessage();
                return;
            }

            String validationError = controller.validateDniForSearch(dni);
            if (validationError != null) {
                showInputError(validationError);
                continue;
            }

            Professor professor = controller.findByDni(dni);
            List<String> errors = controller.getLastSearchErrors();

            System.out.println();
            if (professor == null) {
                printErrorsOrNotFound(errors);
                ConsoleInput.pause();
                return;
            }

            printProfessorData(professor);
            ConsoleInput.pause();
            return;
        }
    }

    private void updateProfessor() {
        ConsoleInput.clearScreen();
        printUpdateHeader();

        Professor professor = askExistingProfessorByDni();
        if (professor == null) {
            return;
        }

        System.out.println();
        System.out.println("  Datos actuales del profesor");
        System.out.println("  ----------------------------------------");
        printProfessorDataLines(professor);

        System.out.println();
        System.out.println("  Ingrese los nuevos datos (DNI no editable)");
        String name = askName();
        if (name == null) {
            return;
        }
        String surname = askSurname();
        if (surname == null) {
            return;
        }
        String email = askEmail();
        if (email == null) {
            return;
        }
        String phone = askPhone();
        if (phone == null) {
            return;
        }

        String confirmation = ConsoleInput.readLine("  ¿Guardar cambios? (S/N): ").trim();
        if (!isConfirmed(confirmation)) {
            showCancelMessage();
            return;
        }

        List<String> errors = controller.updateProfessor(professor.getDni(), name, surname, email, phone);
        System.out.println();
        if (errors.isEmpty()) {
            Professor updated = controller.findByDni(professor.getDni());
            System.out.println("  Profesor modificado correctamente.");
            if (updated != null) {
                printProfessorDataLines(updated);
            }
        } else {
            System.out.println("  No se pudo modificar el profesor:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private void deactivateProfessor() {
        ConsoleInput.clearScreen();
        printDeactivateHeader();

        Professor professor = askExistingProfessorByDni();
        if (professor == null) {
            return;
        }

        System.out.println();
        System.out.println("  Datos del profesor");
        System.out.println("  ----------------------------------------");
        printProfessorDataLines(professor);

        if (!professor.isActive()) {
            System.out.println();
            System.out.println("  [ERROR] El profesor ya se encuentra inactivo.");
            ConsoleInput.pause();
            return;
        }

        String confirmation = ConsoleInput.readLine("  ¿Confirma la baja lógica? (S/N): ").trim();
        if (!isConfirmed(confirmation)) {
            showCancelMessage();
            return;
        }

        List<String> errors = controller.deactivateProfessor(professor.getDni());
        System.out.println();
        if (errors.isEmpty()) {
            System.out.println("  Profesor dado de baja correctamente.");
            System.out.println("  Estado: INACTIVO");
            System.out.println("  El profesor no podrá ser asignado a nuevas materias.");
        } else {
            System.out.println("  No se pudo dar de baja al profesor:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private void activateProfessor() {
        ConsoleInput.clearScreen();
        printActivateHeader();

        Professor professor = askExistingProfessorByDni();
        if (professor == null) {
            return;
        }

        System.out.println();
        System.out.println("  Datos del profesor");
        System.out.println("  ----------------------------------------");
        printProfessorDataLines(professor);

        if (professor.isActive()) {
            System.out.println();
            System.out.println("  [ERROR] El profesor ya se encuentra activo.");
            ConsoleInput.pause();
            return;
        }

        String confirmation = ConsoleInput.readLine("  ¿Confirma la reactivación? (S/N): ").trim();
        if (!isConfirmed(confirmation)) {
            showCancelMessage();
            return;
        }

        List<String> errors = controller.activateProfessor(professor.getDni());
        System.out.println();
        if (errors.isEmpty()) {
            System.out.println("  Profesor reactivado correctamente.");
            System.out.println("  Estado: ACTIVO");
            System.out.println("  El profesor ya puede ser asignado a materias.");
        } else {
            System.out.println("  No se pudo reactivar al profesor:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private void assignProfessorToSubject() {
        ConsoleInput.clearScreen();
        printAssignHeader();

        while (true) {
            String dni = ConsoleInput.readLine("  DNI del profesor: ").trim();
            if (isCancel(dni)) {
                showCancelMessage();
                return;
            }
            String dniError = controller.validateDniForSearch(dni);
            if (dniError != null) {
                showInputError(dniError);
                continue;
            }

            Professor professor = controller.findByDni(dni);
            List<String> searchErrors = controller.getLastSearchErrors();
            if (professor == null) {
                System.out.println();
                printErrorsOrNotFound(searchErrors);
                ConsoleInput.pause();
                return;
            }
            if (!professor.isActive()) {
                System.out.println();
                System.out.println("  [ERROR] No se puede asignar un profesor INACTIVO.");
                ConsoleInput.pause();
                return;
            }

            System.out.println("  Profesor: " + professor.getName() + " " + professor.getSurname() + " (ACTIVO)");
            String subjectName = askSubjectName();
            if (subjectName == null) {
                return;
            }

            List<String> errors = controller.assignProfessorToSubject(dni, subjectName);
            System.out.println();
            if (errors.isEmpty()) {
                System.out.println("  Asignación registrada correctamente.");
                System.out.println();
                printSubjectSheetLines(subjectName);
            } else {
                System.out.println("  No se pudo asignar el profesor:");
                for (String error : errors) {
                    System.out.println("  - " + error);
                }
            }
            ConsoleInput.pause();
            return;
        }
    }

    private void showSubjectSheet() {
        ConsoleInput.clearScreen();
        printSubjectSheetHeader();
        String subjectName = askSubjectName();
        if (subjectName == null) {
            return;
        }
        System.out.println();
        printSubjectSheetLines(subjectName);
        ConsoleInput.pause();
    }

    private void printSubjectSheetLines(String subjectName) {
        List<String> lines = controller.getSubjectSheet(subjectName);
        for (String line : lines) {
            System.out.println("  " + line);
        }
    }

    private String askSubjectName() {
        while (true) {
            String subject = ConsoleInput.readLine("  Materia: ").trim();
            if (isCancel(subject)) {
                showCancelMessage();
                return null;
            }
            if (subject.isEmpty()) {
                showInputError("Materia es obligatoria.");
                continue;
            }
            return subject;
        }
    }

    private Professor askExistingProfessorByDni() {
        while (true) {
            String dni = ConsoleInput.readLine("  DNI: ").trim();
            if (isCancel(dni)) {
                showCancelMessage();
                return null;
            }

            String validationError = controller.validateDniForSearch(dni);
            if (validationError != null) {
                showInputError(validationError);
                continue;
            }

            Professor professor = controller.findByDni(dni);
            List<String> errors = controller.getLastSearchErrors();
            if (professor == null) {
                System.out.println();
                printErrorsOrNotFound(errors);
                ConsoleInput.pause();
                return null;
            }
            return professor;
        }
    }

    private void printProfessorData(Professor professor) {
        System.out.println("  Datos del profesor");
        System.out.println("  ----------------------------------------");
        printProfessorDataLines(professor);
    }

    private void printProfessorDataLines(Professor professor) {
        System.out.println("  Nombre: " + professor.getName());
        System.out.println("  Apellido: " + professor.getSurname());
        System.out.println("  DNI: " + professor.getDni());
        System.out.println("  Email: " + professor.getEmail());
        System.out.println("  Teléfono: " + professor.getPhoneNumber());
        System.out.println("  Estado: " + (professor.isActive() ? "ACTIVO" : "INACTIVO"));
    }

    private void printErrorsOrNotFound(List<String> errors) {
        if (errors.isEmpty()) {
            System.out.println("  Profesor no encontrado");
        } else {
            for (String error : errors) {
                if ("Profesor no encontrado".equals(error)) {
                    System.out.println("  " + error);
                } else {
                    System.out.println("  [ERROR] " + error);
                }
            }
        }
    }

    private String askName() {
        while (true) {
            String name = ConsoleInput.readLine("  Nombre: ").trim();
            if (isCancel(name)) {
                showCancelMessage();
                return null;
            }
            String error = controller.validateName(name);
            if (error == null) {
                return name;
            }
            showInputError(error);
        }
    }

    private String askSurname() {
        while (true) {
            String surname = ConsoleInput.readLine("  Apellido: ").trim();
            if (isCancel(surname)) {
                showCancelMessage();
                return null;
            }
            String error = controller.validateSurname(surname);
            if (error == null) {
                return surname;
            }
            showInputError(error);
        }
    }

    private String askDniForCreate() {
        while (true) {
            String dni = ConsoleInput.readLine("  DNI: ").trim();
            if (isCancel(dni)) {
                showCancelMessage();
                return null;
            }
            String error = controller.validateDni(dni);
            if (error != null) {
                showInputError(error);
                continue;
            }
            if (controller.existsByDni(dni)) {
                showInputError("DNI ya registrado");
                continue;
            }
            return dni;
        }
    }

    private String askEmail() {
        while (true) {
            String email = ConsoleInput.readLine("  Email: ").trim();
            if (isCancel(email)) {
                showCancelMessage();
                return null;
            }
            String error = controller.validateEmail(email);
            if (error == null) {
                return email;
            }
            showInputError(error);
        }
    }

    private String askPhone() {
        while (true) {
            String phone = ConsoleInput.readLine("  Teléfono: ").trim();
            if (isCancel(phone)) {
                showCancelMessage();
                return null;
            }
            String error = controller.validatePhoneNumber(phone);
            if (error == null) {
                return phone;
            }
            showInputError(error);
        }
    }

    private void printCreateHeader() {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|           CREAR PROFESOR               |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");
    }

    private void printSearchHeader() {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|     CONSULTAR PROFESOR POR DNI         |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");
    }

    private void printUpdateHeader() {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|         MODIFICAR PROFESOR             |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");
    }

    private void printDeactivateHeader() {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|      BAJA LÓGICA DE PROFESOR          |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");
    }

    private void printActivateHeader() {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|         REACTIVAR PROFESOR             |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");
    }

    private void printAssignHeader() {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|     ASIGNAR PROFESOR A MATERIA         |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");
        System.out.println("  Materias precargadas: Programación I, Base de Datos I, Matemática I, Sistemas Operativos (INACTIVA)");
    }

    private void printSubjectSheetHeader() {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|          FICHA DE MATERIA              |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");
    }

    private boolean isCancel(String value) {
        return "0".equals(value == null ? "" : value.trim());
    }

    private boolean isConfirmed(String value) {
        return "S".equalsIgnoreCase(value == null ? "" : value.trim());
    }

    private void showInputError(String message) {
        System.out.println("  [ERROR] " + message);
        ConsoleInput.pause();
    }

    private void showCancelMessage() {
        System.out.println();
        System.out.println("  Operación cancelada.");
        ConsoleInput.pause();
    }
}
