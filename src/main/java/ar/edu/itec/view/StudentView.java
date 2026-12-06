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
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|            CREAR ALUMNO                |");
        System.out.println("==========================================");

        String name = ConsoleInput.readLine("  Nombre: ");
        String surname = ConsoleInput.readLine("  Apellido: ");
        String dni = ConsoleInput.readLine("  DNI: ");
        String email = ConsoleInput.readLine("  Email: ");
        String phone = ConsoleInput.readLine("  Teléfono: ");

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
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|       CONSULTAR ALUMNO POR DNI         |");
        System.out.println("==========================================");

        String dni = ConsoleInput.readLine("  DNI: ");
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
    }
}
