package ar.edu.itec.view;

import java.util.List;

import ar.edu.itec.controller.SubjectController;
import ar.edu.itec.model.entity.Subject;

public class SubjectView {

    private final SubjectController controller;

    public SubjectView(SubjectController controller) {
        this.controller = controller;
    }

    public void showMenu() {
        String option;
        do {
            ConsoleInput.clearScreen();
            System.out.println("==========================================");
            System.out.println("|         BACKOFFICE ITEC N°1            |");
            System.out.println("|         GESTIÓN DE MATERIAS            |");
            System.out.println("==========================================");
            System.out.println("  1. Crear materia");
            System.out.println("  2. Listar materias");
            System.out.println("  3. Modificar materia");
            System.out.println("  4. Baja lógica de materia");
            System.out.println("  5. Alta/reactivar materia");
            System.out.println("  6. Definir correlativa");
            System.out.println("------------------------------------------");
            System.out.println("  0. Volver");
            System.out.println("==========================================");
            option = ConsoleInput.readLine("  Seleccione una opción: ").trim();

            switch (option) {
                case "1":
                    createSubject();
                    break;
                case "2":
                    listSubjects();
                    break;
                case "3":
                    updateSubject();
                    break;
                case "4":
                    deactivateSubject();
                    break;
                case "5":
                    activateSubject();
                    break;
                case "6":
                    addPrerequisite();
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

    private void createSubject() {
        ConsoleInput.clearScreen();
        printCreateHeader();

        String code = askCodeForCreate();
        if (code == null) {
            return;
        }
        String name = askName();
        if (name == null) {
            return;
        }

        List<String> errors = controller.createSubject(code, name);
        System.out.println();
        if (errors.isEmpty()) {
            System.out.println("  Materia creada correctamente.");
            System.out.println("  Estado: ACTIVA");
        } else {
            System.out.println("  No se pudo crear la materia:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private void listSubjects() {
        ConsoleInput.clearScreen();
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|           LISTADO DE MATERIAS          |");
        System.out.println("==========================================");

        List<Subject> subjects = controller.findAll();
        if (subjects.isEmpty()) {
            System.out.println("  No hay materias cargadas.");
            ConsoleInput.pause();
            return;
        }

        printSubjectList(subjects, true);
        ConsoleInput.pause();
    }

    private void updateSubject() {
        ConsoleInput.clearScreen();
        printUpdateHeader();

        Subject subject = selectSubjectFromList("Seleccione la materia a modificar:", false);
        if (subject == null) {
            return;
        }

        System.out.println();
        System.out.println("  Datos actuales de la materia");
        System.out.println("  ----------------------------------------");
        printSubjectDataLines(subject);

        System.out.println();
        System.out.println("  Ingrese los nuevos datos");
        String code = askCodeForUpdate(subject.getCode());
        if (code == null) {
            return;
        }
        String name = askName();
        if (name == null) {
            return;
        }

        String confirmation = ConsoleInput.readLine("  ¿Guardar cambios? (S/N): ").trim();
        if (!isConfirmed(confirmation)) {
            showCancelMessage();
            return;
        }

        List<String> errors = controller.updateSubject(subject.getCode(), code, name);
        System.out.println();
        if (errors.isEmpty()) {
            Subject updated = controller.findByCode(code);
            System.out.println("  Materia modificada correctamente.");
            if (updated != null) {
                printSubjectDataLines(updated);
            }
        } else {
            System.out.println("  No se pudo modificar la materia:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private void deactivateSubject() {
        ConsoleInput.clearScreen();
        printDeactivateHeader();

        Subject subject = selectSubjectFromList("Seleccione la materia a dar de baja:", true);
        if (subject == null) {
            return;
        }

        System.out.println();
        System.out.println("  Datos de la materia");
        System.out.println("  ----------------------------------------");
        printSubjectDataLines(subject);

        if (!subject.isActive()) {
            System.out.println();
            System.out.println("  [ERROR] La materia ya se encuentra inactiva.");
            ConsoleInput.pause();
            return;
        }

        String confirmation = ConsoleInput.readLine("  ¿Confirma la baja lógica? (S/N): ").trim();
        if (!isConfirmed(confirmation)) {
            showCancelMessage();
            return;
        }

        List<String> errors = controller.deactivateSubject(subject.getCode());
        System.out.println();
        if (errors.isEmpty()) {
            System.out.println("  Materia dada de baja correctamente.");
            System.out.println("  Estado: INACTIVA");
        } else {
            System.out.println("  No se pudo dar de baja la materia:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private void activateSubject() {
        ConsoleInput.clearScreen();
        printActivateHeader();

        Subject subject = selectSubjectFromList("Seleccione la materia a reactivar:", false);
        if (subject == null) {
            return;
        }

        System.out.println();
        System.out.println("  Datos de la materia");
        System.out.println("  ----------------------------------------");
        printSubjectDataLines(subject);

        if (subject.isActive()) {
            System.out.println();
            System.out.println("  [ERROR] La materia ya se encuentra activa.");
            ConsoleInput.pause();
            return;
        }

        String confirmation = ConsoleInput.readLine("  ¿Confirma la reactivación? (S/N): ").trim();
        if (!isConfirmed(confirmation)) {
            showCancelMessage();
            return;
        }

        List<String> errors = controller.activateSubject(subject.getCode());
        System.out.println();
        if (errors.isEmpty()) {
            System.out.println("  Materia reactivada correctamente.");
            System.out.println("  Estado: ACTIVA");
        } else {
            System.out.println("  No se pudo reactivar la materia:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private void addPrerequisite() {
        ConsoleInput.clearScreen();
        printPrerequisiteHeader();
        System.out.println("  La materia seleccionada en segundo lugar será");
        System.out.println("  correlativa (prerrequisito) de la primera.");
        System.out.println();

        Subject subject = selectSubjectFromList(
                "Seleccione la MATERIA (a la que le querés asignar una correlativa):", true);
        if (subject == null) {
            return;
        }

        System.out.println();
        System.out.println("  Materia seleccionada");
        System.out.println("  ----------------------------------------");
        printSubjectDataLines(subject);
        System.out.println();

        Subject prerequisite = selectSubjectFromList(
                "Seleccione la CORRELATIVA (materia que se debe tener antes):", true, subject.getCode());
        if (prerequisite == null) {
            return;
        }

        System.out.println();
        System.out.println("  Se registrará: [" + prerequisite.getCode() + " - " + prerequisite.getName()
                + "] como correlativa de [" + subject.getCode() + " - " + subject.getName() + "]");
        String confirmation = ConsoleInput.readLine("  ¿Confirmar? (S/N): ").trim();
        if (!isConfirmed(confirmation)) {
            showCancelMessage();
            return;
        }

        List<String> errors = controller.addPrerequisite(subject.getCode(), prerequisite.getCode());
        System.out.println();
        if (errors.isEmpty()) {
            System.out.println("  Correlativa registrada correctamente.");
            System.out.println("  " + prerequisite.getCode() + " es correlativa de " + subject.getCode() + ".");
        } else {
            System.out.println("  No se pudo registrar la correlativa:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private Subject askExistingSubjectByCode() {
        return askExistingSubjectByCode("  Código de materia: ");
    }

    private Subject askExistingSubjectByCode(String prompt) {
        while (true) {
            String code = ConsoleInput.readLine(prompt).trim();
            if (isCancel(code)) {
                showCancelMessage();
                return null;
            }

            String validationError = controller.validateCodeForSearch(code);
            if (validationError != null) {
                showInputError(validationError);
                continue;
            }

            Subject subject = controller.findByCode(code);
            List<String> errors = controller.getLastSearchErrors();
            if (subject == null) {
                System.out.println();
                printErrorsOrNotFound(errors);
                ConsoleInput.pause();
                return null;
            }
            return subject;
        }
    }

    private String askCodeForCreate() {
        while (true) {
            String code = ConsoleInput.readLine("  Código: ").trim();
            if (isCancel(code)) {
                showCancelMessage();
                return null;
            }
            String error = controller.validateCode(code);
            if (error != null) {
                showInputError(error);
                continue;
            }
            if (controller.existsByCode(code)) {
                showInputError("Código ya registrado");
                continue;
            }
            return code;
        }
    }

    private String askCodeForUpdate(String currentCode) {
        while (true) {
            String code = ConsoleInput.readLine("  Código: ").trim();
            if (isCancel(code)) {
                showCancelMessage();
                return null;
            }
            String error = controller.validateCode(code);
            if (error != null) {
                showInputError(error);
                continue;
            }
            if (!normalize(code).equalsIgnoreCase(normalize(currentCode)) && controller.existsByCode(code)) {
                showInputError("Código ya registrado");
                continue;
            }
            return code;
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

    private String askCode(String prompt) {
        while (true) {
            String code = ConsoleInput.readLine(prompt).trim();
            if (isCancel(code)) {
                showCancelMessage();
                return null;
            }
            String error = controller.validateCode(code);
            if (error == null) {
                return code;
            }
            showInputError(error);
        }
    }

    private void printCreateHeader() {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|            CREAR MATERIA               |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");
    }

    private void printUpdateHeader() {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|          MODIFICAR MATERIA             |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");
    }

    private void printDeactivateHeader() {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|        BAJA LÓGICA DE MATERIA          |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");
    }

    private void printActivateHeader() {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|         REACTIVAR MATERIA              |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");
    }

    private void printPrerequisiteHeader() {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|         DEFINIR CORRELATIVA            |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");
    }

    private void printSubjectDataLines(Subject subject) {
        System.out.println("  Código: " + subject.getCode());
        System.out.println("  Nombre: " + subject.getName());
        System.out.println("  Estado: " + (subject.isActive() ? "ACTIVA" : "INACTIVA"));
        List<String> prereqs = subject.getPrerequisiteCodes();
        if (prereqs == null || prereqs.isEmpty()) {
            System.out.println("  Correlativas: (sin correlativas)");
        } else {
            System.out.println("  Correlativas: " + String.join(", ", prereqs));
        }
    }

    private Subject selectSubjectFromList(String prompt, boolean onlyActive) {
        return selectSubjectFromList(prompt, onlyActive, null);
    }

    private Subject selectSubjectFromList(String prompt, boolean onlyActive, String excludeCode) {
        List<Subject> all = controller.findAll();
        List<Subject> subjects = new java.util.ArrayList<Subject>();
        for (Subject subject : all) {
            if (onlyActive && !subject.isActive()) {
                continue;
            }
            if (excludeCode != null && excludeCode.equalsIgnoreCase(subject.getCode())) {
                continue;
            }
            subjects.add(subject);
        }

        if (subjects.isEmpty()) {
            System.out.println();
            if (onlyActive) {
                System.out.println("  No hay materias ACTIVAS disponibles para seleccionar.");
            } else {
                System.out.println("  No hay materias cargadas.");
            }
            ConsoleInput.pause();
            return null;
        }

        System.out.println("  " + prompt);
        System.out.println("  ----------------------------------------");
        printSubjectList(subjects, false);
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
            if (index < 1 || index > subjects.size()) {
                showInputError("Opción inválida. Ingrese un número de la lista.");
                continue;
            }
            return subjects.get(index - 1);
        }
    }

    private void printSubjectList(List<Subject> subjects, boolean showCorrelatives) {
        for (int i = 0; i < subjects.size(); i++) {
            Subject subject = subjects.get(i);
            String line = "  " + (i + 1) + ". " + subject.getCode() + " - " + subject.getName()
                    + " [" + (subject.isActive() ? "ACTIVA" : "INACTIVA") + "]";
            System.out.println(line);
            if (showCorrelatives) {
                List<String> prereqs = subject.getPrerequisiteCodes();
                if (prereqs == null || prereqs.isEmpty()) {
                    System.out.println("     Correlativas: (sin correlativas)");
                } else {
                    System.out.println("     Correlativas: " + String.join(", ", prereqs));
                }
            }
            System.out.println();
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

    private void printErrorsOrNotFound(List<String> errors) {
        if (errors == null || errors.isEmpty()) {
            System.out.println("  [ERROR] Materia no encontrada");
            return;
        }
        for (String error : errors) {
            System.out.println("  [ERROR] " + error);
        }
    }

    private void showCancelMessage() {
        System.out.println();
        System.out.println("  Operación cancelada.");
        ConsoleInput.pause();
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }
}
