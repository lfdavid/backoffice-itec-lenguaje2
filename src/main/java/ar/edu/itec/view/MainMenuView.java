package ar.edu.itec.view;

import ar.edu.itec.model.entity.User;
import ar.edu.itec.model.enums.Role;

public class MainMenuView {

    private final StudentView studentView;

    public MainMenuView(StudentView studentView) {
        this.studentView = studentView;
    }

    /** Muestra el menú filtrado por rol (RBAC). */
    public void show(User user) {
        Role role = user.getRole();
        switch (role) {
            case ADMIN:
                showAdminMenu(user);
                break;
            case PROFESSOR:
                showProfessorMenu(user);
                break;
            case STUDENT:
                showStudentMenu(user);
                break;
            default:
                System.out.println();
                System.out.println("  [ERROR] Rol sin menú asociado.");
                ConsoleInput.pause();
        }
    }

    private void showAdminMenu(User user) {
        int option;
        do {
            ConsoleInput.clearScreen();
            printHeader("MENU ADMINISTRADOR", user);
            System.out.println("  1. Gestión de Alumnos");
            System.out.println("  2. Gestión de Profesores");
            System.out.println("  3. Gestión de Materias");
            System.out.println("  4. Comisiones e Inscripciones");
            System.out.println("  5. Notas");
            System.out.println("  6. Asistencias");
            System.out.println("  7. Gestión de Carreras");
            System.out.println("------------------------------------------");
            System.out.println("  0. Cerrar sesión");
            System.out.println("==========================================");
            option = readOption("  Seleccione una opción: ");
            if (option == 1) {
                studentView.showMenu();
            } else {
                handlePlaceholderOption(option, 7);
            }
        } while (option != 0);
        showSessionClosed();
    }

    private void showProfessorMenu(User user) {
        int option;
        do {
            ConsoleInput.clearScreen();
            printHeader("MENU DOCENTE", user);
            System.out.println("  1. Notas");
            System.out.println("  2. Asistencias");
            System.out.println("------------------------------------------");
            System.out.println("  0. Cerrar sesión");
            System.out.println("==========================================");
            option = readOption("  Seleccione una opción: ");
            handlePlaceholderOption(option, 2);
        } while (option != 0);
        showSessionClosed();
    }

    private void showStudentMenu(User user) {
        int option;
        do {
            ConsoleInput.clearScreen();
            printHeader("MENU ALUMNO", user);
            System.out.println("  1. Consultar mis datos");
            System.out.println("------------------------------------------");
            System.out.println("  0. Cerrar sesión");
            System.out.println("==========================================");
            option = readOption("  Seleccione una opción: ");
            handlePlaceholderOption(option, 1);
        } while (option != 0);
        showSessionClosed();
    }

    private void printHeader(String title, User user) {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|        " + centerTitle(title, 30) +     "|");
        System.out.println("==========================================");
        System.out.println("  Usuario: " + formatName(user));
        System.out.println("  Rol: " + formatRole(user.getRole()));
        System.out.println("------------------------------------------");
    }

    private String centerTitle(String title, int width) {
        if (title == null) {
            title = "";
        }
        if (title.length() >= width) {
            return title.substring(0, width);
        }
        int totalPadding = width - title.length();
        int leftPadding = totalPadding / 2;
        int rightPadding = totalPadding - leftPadding;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < leftPadding; i++) {
            sb.append(' ');
        }
        sb.append(title);
        for (int i = 0; i < rightPadding; i++) {
            sb.append(' ');
        }
        return sb.toString();
    }

    private String formatName(User user) {
        if (user.getPerson() != null) {
            return user.getPerson().getName() + " " + user.getPerson().getSurname();
        }
        return user.getUsername();
    }

    private String formatRole(Role role) {
        if (role == null) {
            return "Sin rol";
        }
        switch (role) {
            case ADMIN:
                return "Administrador";
            case PROFESSOR:
                return "Docente";
            case STUDENT:
                return "Alumno";
            default:
                return "Sin rol";
        }
    }

    private void handlePlaceholderOption(int option, int maxOption) {
        if (option == 0) {
            return;
        }
        if (option >= 1 && option <= maxOption) {
            System.out.println();
            System.out.println("  Funcionalidad en desarrollo.");
        } else {
            System.out.println();
            System.out.println("  [ERROR] Opción inválida.");
        }
        ConsoleInput.pause();
    }

    private void showSessionClosed() {
        System.out.println();
        System.out.println("  Sesión cerrada.");
        ConsoleInput.pause();
    }

    /** Lee un numero de opcion; si no es numerico devuelve -1. */
    private int readOption(String message) {
        try {
            return Integer.parseInt(ConsoleInput.readLine(message).trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
