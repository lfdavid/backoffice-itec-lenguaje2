package ar.edu.itec.view;

import ar.edu.itec.controller.AuthController;
import ar.edu.itec.model.entity.User;
import ar.edu.itec.model.enums.Role;

public class MainMenuView {

    private final AuthController authController;
    private final StudentView studentView;
    private final ProfessorView professorView;
    private final SubjectView subjectView;
    private final EnrollmentView enrollmentView;
    private final AttendanceView attendanceView;
    private final GradeView gradeView;

    public MainMenuView(AuthController authController, StudentView studentView, ProfessorView professorView,
            SubjectView subjectView, EnrollmentView enrollmentView, AttendanceView attendanceView, GradeView gradeView) {
        this.authController = authController;
        this.studentView = studentView;
        this.professorView = professorView;
        this.subjectView = subjectView;
        this.enrollmentView = enrollmentView;
        this.attendanceView = attendanceView;
        this.gradeView = gradeView;
    }

    public void show(User user) {
        if (user == null || user.getRole() == null) {
            return;
        }

        switch (user.getRole()) {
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
                showNoAccessMessage();
        }
    }

    private void showAdminMenu(User user) {
        String option;
        do {
            ConsoleInput.clearScreen();
            printMenuHeader("MENÚ ADMINISTRATIVO");
            printUserLine(user);
            System.out.println("------------------------------------------");
            System.out.println("  1. Gestión de Alumnos");
            System.out.println("  2. Gestión de Profesores");
            System.out.println("  3. Gestión de Materias");
            System.out.println("  4. Gestión de Carreras");
            System.out.println("  5. Gestión de Inscripciones");
            System.out.println("  6. Gestión de Comisiones");
            System.out.println("------------------------------------------");
            System.out.println("  0. Cerrar sesión");
            System.out.println("==========================================");
            option = ConsoleInput.readLine("  Seleccione una opción: ").trim();

            switch (option) {
                case "1":
                    studentView.showMenu();
                    break;
                case "2":
                    professorView.showMenu();
                    break;
                case "3":
                    subjectView.showMenu();
                    break;
                case "4":
                case "6":
                    showComingSoon();
                    break;
                case "5":
                    enrollmentView.showMenu();
                    break;
                case "0":
                    confirmLogout();
                    break;
                default:
                    showInvalidOption();
            }
        } while (!"0".equals(option));
    }

    private void showProfessorMenu(User user) {
        String option;
        do {
            ConsoleInput.clearScreen();
            printMenuHeader("MENÚ DOCENTE");
            printUserLine(user);
            System.out.println("------------------------------------------");
            System.out.println("  1. Registrar asistencia");
            System.out.println("  2. Registrar calificación");
            System.out.println("------------------------------------------");
            System.out.println("  0. Cerrar sesión");
            System.out.println("==========================================");
            option = ConsoleInput.readLine("  Seleccione una opción: ").trim();

            switch (option) {
                case "1":
                    attendanceView.showRegisterAttendance(user);
                    break;
                case "2":
                    gradeView.showRegisterGrade(user);
                    break;
                case "0":
                    confirmLogout();
                    break;
                default:
                    showInvalidOption();
            }
        } while (!"0".equals(option));
    }

    private void showStudentMenu(User user) {
        String option;
        do {
            ConsoleInput.clearScreen();
            printMenuHeader("MENÚ ALUMNO");
            printUserLine(user);
            System.out.println("------------------------------------------");
            System.out.println("  1. Ver mis inscripciones");
            System.out.println("  2. Inscribirme a materia");
            System.out.println("------------------------------------------");
            System.out.println("  0. Cerrar sesión");
            System.out.println("==========================================");
            option = ConsoleInput.readLine("  Seleccione una opción: ").trim();

            switch (option) {
                case "1":
                case "2":
                    showComingSoon();
                    break;
                case "0":
                    confirmLogout();
                    break;
                default:
                    showInvalidOption();
            }
        } while (!"0".equals(option));
    }

    private void printMenuHeader(String title) {
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|" + center(title, 40) + "|");
        System.out.println("==========================================");
    }

    private void printUserLine(User user) {
        String fullName = safe(user.getPerson() != null ? user.getPerson().getName() : "") + " "
                + safe(user.getPerson() != null ? user.getPerson().getSurname() : "");
        System.out.println("  Usuario : " + fullName.trim());
        System.out.println("  Rol     : " + roleLabel(user.getRole()));
    }

    private String roleLabel(Role role) {
        if (role == null) {
            return "";
        }
        switch (role) {
            case ADMIN:
                return "Administrativo";
            case PROFESSOR:
                return "Docente";
            case STUDENT:
                return "Alumno";
            default:
                return role.name();
        }
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private String center(String text, int width) {
        String safeText = text == null ? "" : text;
        if (safeText.length() >= width) {
            return safeText.substring(0, width);
        }
        int totalPadding = width - safeText.length();
        int left = totalPadding / 2;
        int right = totalPadding - left;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < left; i++) {
            sb.append(' ');
        }
        sb.append(safeText);
        for (int i = 0; i < right; i++) {
            sb.append(' ');
        }
        return sb.toString();
    }

    private void showComingSoon() {
        System.out.println();
        System.out.println("  [INFO] Esta opción estará disponible próximamente.");
        ConsoleInput.pause();
    }

    private void showInvalidOption() {
        System.out.println();
        System.out.println("  [ERROR] Opción inválida. Intente nuevamente.");
        ConsoleInput.pause();
    }

    private void showNoAccessMessage() {
        System.out.println();
        System.out.println("  [ERROR] No tiene permisos para acceder a este menú.");
        ConsoleInput.pause();
    }

    private void confirmLogout() {
        authController.logout();
        System.out.println();
        System.out.println("  Sesión cerrada. Hasta luego.");
        ConsoleInput.pause();
    }
}
