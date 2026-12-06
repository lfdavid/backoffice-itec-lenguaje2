package ar.edu.itec.view;

import java.util.List;

import ar.edu.itec.controller.StudentController;
import ar.edu.itec.model.entity.Student;

public class StudentView {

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
                ConsoleInput.pause();
                return;
            }

            System.out.println("  Datos del alumno");
            System.out.println("  ----------------------------------------");
            System.out.println("  Nombre: " + student.getName());
            System.out.println("  Apellido: " + student.getSurname());
            System.out.println("  DNI: " + student.getDni());
            System.out.println("  Email: " + student.getEmail());
            System.out.println("  Teléfono: " + student.getPhoneNumber());
            System.out.println("  Estado: " + (student.isActive() ? "ACTIVO" : "INACTIVO"));
            ConsoleInput.pause();
            return;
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
        System.out.println("  (Ingrese 0 para cancelar)");
    }

    private boolean isCancel(String value) {
        return "0".equals(value == null ? "" : value.trim());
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
