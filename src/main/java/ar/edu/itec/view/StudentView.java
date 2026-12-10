package ar.edu.itec.view;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import ar.edu.itec.controller.StudentController;
import ar.edu.itec.model.entity.Student;

public class StudentView {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final StudentController controller;

    public StudentView(StudentController controller) {
        this.controller = controller;
    }

    public void showMenu() {
        String option;
        do {
            ConsoleInput.clearScreen();
            System.out.println("==========================================");
            System.out.println("|         BACKOFFICE ITEC N°1            |");
            System.out.println("|        GESTIÓN DE ALUMNOS              |");
            System.out.println("==========================================");
            System.out.println("  1. Crear alumno");
            System.out.println("  2. Consultar alumno por DNI");
            System.out.println("  3. Modificar alumno");
            System.out.println("  4. Baja lógica de alumno");
            System.out.println("------------------------------------------");
            System.out.println("  0. Volver");
            System.out.println("==========================================");
            option = ConsoleInput.readLine("  Seleccione una opción: ").trim();

            switch (option) {
                case "1":
                    createStudent();
                    break;
                case "2":
                    searchStudentByDni();
                    break;
                case "3":
                    updateStudent();
                    break;
                case "4":
                    deactivateStudent();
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

    private void createStudent() {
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

        List<String> errors = controller.createStudent(name, surname, dni, email, phone);
        System.out.println();
        if (errors.isEmpty()) {
            System.out.println("  Alumno creado correctamente.");
            System.out.println("  Estado: ACTIVO");
        } else {
            System.out.println("  No se pudo crear el alumno:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private void searchStudentByDni() {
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

            Student student = controller.findByDni(dni);
            List<String> errors = controller.getLastSearchErrors();

            System.out.println();
            if (student == null) {
                printErrorsOrNotFound(errors);
                ConsoleInput.pause();
                return;
            }

            printStudentData(student);
            ConsoleInput.pause();
            return;
        }
    }

    private void updateStudent() {
        ConsoleInput.clearScreen();
        printUpdateHeader();

        Student student = askExistingStudentByDni();
        if (student == null) {
            return;
        }

        System.out.println();
        System.out.println("  Datos actuales del alumno");
        System.out.println("  ----------------------------------------");
        printStudentDataLines(student);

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

        List<String> errors = controller.updateStudent(student.getDni(), name, surname, email, phone);
        System.out.println();
        if (errors.isEmpty()) {
            Student updated = controller.findByDni(student.getDni());
            LocalDateTime updatedAt = controller.getLastUpdatedAt(student.getDni());
            System.out.println("  Alumno modificado correctamente.");
            if (updated != null) {
                printStudentDataLines(updated);
            }
            if (updatedAt != null) {
                System.out.println("  Última modificación: " + updatedAt.format(DATE_TIME_FORMATTER));
            }
        } else {
            System.out.println("  No se pudo modificar el alumno:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private void deactivateStudent() {
        ConsoleInput.clearScreen();
        printDeactivateHeader();

        Student student = askExistingStudentByDni();
        if (student == null) {
            return;
        }

        System.out.println();
        System.out.println("  Datos del alumno");
        System.out.println("  ----------------------------------------");
        printStudentDataLines(student);

        if (!student.isActive()) {
            System.out.println();
            System.out.println("  [ERROR] El alumno ya se encuentra inactivo.");
            ConsoleInput.pause();
            return;
        }

        String confirmation = ConsoleInput.readLine("  ¿Confirma la baja lógica? (S/N): ").trim();
        if (!isConfirmed(confirmation)) {
            showCancelMessage();
            return;
        }

        List<String> errors = controller.deactivateStudent(student.getDni());
        System.out.println();
        if (errors.isEmpty()) {
            System.out.println("  Alumno dado de baja correctamente.");
            System.out.println("  Estado: INACTIVO");
            System.out.println("  El alumno no podrá realizar nuevas inscripciones.");
        } else {
            System.out.println("  No se pudo dar de baja al alumno:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private Student askExistingStudentByDni() {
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

            Student student = controller.findByDni(dni);
            List<String> errors = controller.getLastSearchErrors();
            if (student == null) {
                System.out.println();
                printErrorsOrNotFound(errors);
                ConsoleInput.pause();
                return null;
            }
            return student;
        }
    }

    private void printStudentData(Student student) {
        System.out.println("  Datos del alumno");
        System.out.println("  ----------------------------------------");
        printStudentDataLines(student);
    }

    private void printStudentDataLines(Student student) {
        System.out.println("  Nombre: " + student.getName());
        System.out.println("  Apellido: " + student.getSurname());
        System.out.println("  DNI: " + student.getDni());
        System.out.println("  Email: " + student.getEmail());
        System.out.println("  Teléfono: " + student.getPhoneNumber());
        System.out.println("  Estado: " + (student.isActive() ? "ACTIVO" : "INACTIVO"));
    }

    private void printErrorsOrNotFound(List<String> errors) {
        if (errors.isEmpty()) {
            System.out.println("  Alumno no encontrado");
        } else {
            for (String error : errors) {
                if ("Alumno no encontrado".equals(error)) {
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
        System.out.println("|            CREAR ALUMNO                |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");
    }

    private void printSearchHeader() {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|       CONSULTAR ALUMNO POR DNI         |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");
    }

    private void printUpdateHeader() {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|          MODIFICAR ALUMNO              |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");
    }

    private void printDeactivateHeader() {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|        BAJA LÓGICA DE ALUMNO           |");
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
