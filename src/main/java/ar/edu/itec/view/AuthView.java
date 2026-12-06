package ar.edu.itec.view;

import ar.edu.itec.model.entity.User;
import ar.edu.itec.model.enums.Role;

public class AuthView {

    public String showLoginMenu() {
        ConsoleInput.clearScreen();
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|           INICIO DE SESION             |");
        System.out.println("==========================================");
        System.out.println("  1. Iniciar sesion");
        System.out.println("  0. Salir del sistema");
        System.out.println("------------------------------------------");
        return ConsoleInput.readLine("  Opcion: ");
    }

    public String askUsername() {
        return ConsoleInput.readLine("  Usuario: ");
    }

    public String askPassword() {
        return ConsoleInput.readLine("  Contrasena: ");
    }

    public void showError(String message) {
        System.out.println();
        System.out.println("  [ERROR] " + message);
    }

    public void showWelcome(User user) {
        String fullName = formatName(user);
        System.out.println();
        System.out.println("------------------------------------------");
        System.out.println("  Bienvenido/a al ITEC N°1");
        System.out.println("  Usuario: " + fullName);
        System.out.println("  Rol: " + formatRole(user.getRole()));
        System.out.println("------------------------------------------");
    }

    public void showGoodbye() {
        ConsoleInput.clearScreen();
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|             Hasta luego!               |");
        System.out.println("==========================================");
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
}