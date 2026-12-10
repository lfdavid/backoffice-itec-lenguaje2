package ar.edu.itec;

import ar.edu.itec.controller.AuthController;
import ar.edu.itec.controller.ProfessorController;
import ar.edu.itec.controller.StudentController;
import ar.edu.itec.controller.SubjectController;
import ar.edu.itec.model.entity.User;
import ar.edu.itec.repository.AttendanceRepository;
import ar.edu.itec.repository.ClassScheduleRepository;
import ar.edu.itec.repository.GradeRepository;
import ar.edu.itec.repository.ProfessorRepository;
import ar.edu.itec.repository.StudentEnrollmentRepository;
import ar.edu.itec.repository.StudentRepository;
import ar.edu.itec.repository.SubjectRepository;
import ar.edu.itec.repository.SubjectSectionRepository;
import ar.edu.itec.repository.UserRepository;
import ar.edu.itec.repository.impl.AttendanceRepositoryImpl;
import ar.edu.itec.repository.impl.ClassScheduleRepositoryImpl;
import ar.edu.itec.repository.impl.GradeRepositoryImpl;
import ar.edu.itec.repository.impl.ProfessorRepositoryImpl;
import ar.edu.itec.repository.impl.StudentEnrollmentRepositoryImpl;
import ar.edu.itec.repository.impl.StudentRepositoryImpl;
import ar.edu.itec.repository.impl.SubjectRepositoryImpl;
import ar.edu.itec.repository.impl.SubjectSectionRepositoryImpl;
import ar.edu.itec.repository.impl.UserRepositoryImpl;
import ar.edu.itec.service.AttendanceService;
import ar.edu.itec.service.AuthService;
import ar.edu.itec.service.EnrollmentService;
import ar.edu.itec.service.GradeService;
import ar.edu.itec.service.ProfessorService;
import ar.edu.itec.service.StudentService;
import ar.edu.itec.service.SubjectService;
import ar.edu.itec.service.impl.AttendanceServiceImpl;
import ar.edu.itec.service.impl.AuthServiceImpl;
import ar.edu.itec.service.impl.EnrollmentServiceImpl;
import ar.edu.itec.service.impl.GradeServiceImpl;
import ar.edu.itec.service.impl.ProfessorServiceImpl;
import ar.edu.itec.service.impl.StudentServiceImpl;
import ar.edu.itec.service.impl.SubjectServiceImpl;
import ar.edu.itec.view.AttendanceView;
import ar.edu.itec.view.AuthView;
import ar.edu.itec.view.GradeView;
import ar.edu.itec.view.ConsoleInput;
import ar.edu.itec.view.EnrollmentView;
import ar.edu.itec.view.MainMenuView;
import ar.edu.itec.view.ProfessorView;
import ar.edu.itec.view.StudentView;
import ar.edu.itec.view.SubjectView;

public class Main {

    public static void main(String[] args) {
        // Limpia la pantalla visible al iniciar (oculta ruido del comando de lanzamiento).
        ConsoleInput.clearScreen();

        // Cableado manual (inyección por constructor)
        UserRepository userRepository = new UserRepositoryImpl();
        AuthService authService = new AuthServiceImpl(userRepository);
        AuthController authController = new AuthController(authService);

        StudentRepository studentRepository = new StudentRepositoryImpl();
        StudentService studentService = new StudentServiceImpl(studentRepository);
        StudentController studentController = new StudentController(studentService);
        StudentView studentView = new StudentView(studentController);

        ProfessorRepository professorRepository = new ProfessorRepositoryImpl();
        SubjectRepository subjectRepository = new SubjectRepositoryImpl();
        ProfessorService professorService = new ProfessorServiceImpl(professorRepository, subjectRepository);
        ProfessorController professorController = new ProfessorController(professorService);
        SubjectService subjectService = new SubjectServiceImpl(subjectRepository);
        SubjectController subjectController = new SubjectController(subjectService);
        ProfessorView professorView = new ProfessorView(professorController, subjectController);
        SubjectView subjectView = new SubjectView(subjectController);

        SubjectSectionRepository subjectSectionRepository = new SubjectSectionRepositoryImpl();
        StudentEnrollmentRepository studentEnrollmentRepository = new StudentEnrollmentRepositoryImpl(subjectSectionRepository);
        EnrollmentService enrollmentService = new EnrollmentServiceImpl(studentEnrollmentRepository, studentRepository, subjectSectionRepository, subjectRepository);
        ar.edu.itec.controller.EnrollmentController enrollmentController = new ar.edu.itec.controller.EnrollmentController(enrollmentService, studentService, subjectSectionRepository);
        EnrollmentView enrollmentView = new EnrollmentView(enrollmentController, subjectController);

        ClassScheduleRepository classScheduleRepository = new ClassScheduleRepositoryImpl();
        AttendanceRepository attendanceRepository = new AttendanceRepositoryImpl();
        AttendanceService attendanceService = new AttendanceServiceImpl(attendanceRepository, studentEnrollmentRepository,
                subjectSectionRepository, classScheduleRepository, subjectRepository, professorRepository);
        ar.edu.itec.controller.AttendanceController attendanceController = new ar.edu.itec.controller.AttendanceController(attendanceService);
        AttendanceView attendanceView = new AttendanceView(attendanceController, subjectController, studentController);

        GradeRepository gradeRepository = new GradeRepositoryImpl();
        GradeService gradeService = new GradeServiceImpl(gradeRepository, studentEnrollmentRepository,
                subjectSectionRepository, subjectRepository, professorRepository);
        ar.edu.itec.controller.GradeController gradeController = new ar.edu.itec.controller.GradeController(gradeService);
        GradeView gradeView = new GradeView(gradeController, subjectController, studentController);

        AuthView authView = new AuthView();
        MainMenuView mainMenuView = new MainMenuView(authController, studentView, professorView, subjectView, enrollmentView, attendanceView, gradeView);

        boolean running = true;
        while (running) {
            String option = authView.showLoginMenu();
            switch (option.trim()) {
                case "1":
                    handleLogin(authController, authView, mainMenuView);
                    break;
                case "0":
                    authView.showGoodbye();
                    running = false;
                    break;
                default:
                    authView.showError("Opción inválida.");
                    ConsoleInput.pause();
            }
        }
    }

    private static void handleLogin(AuthController authController, AuthView authView, MainMenuView mainMenuView) {
        String username = authView.askUsername();
        String password = authView.askPassword();

        // Validación de campos obligatorios antes de procesar.
        if (isBlank(username) || isBlank(password)) {
            authView.showError("Usuario y contraseña son obligatorios.");
            ConsoleInput.pause();
            return;
        }

        User user = authController.login(username, password);
        if (user == null) {
            String error = authController.getLastError();
            if (AuthServiceImpl.ERROR_INACTIVE_USER.equals(error)) {
                authView.showError("Usuario inactivo o sin permisos");
            } else {
                // Mensaje genérico: no revela si falló usuario o contraseña.
                authView.showError("Credenciales inválidas. Verifique los datos ingresados.");
            }
            ConsoleInput.pause();
            return;
        }

        authView.showWelcome(user);
        ConsoleInput.pause();
        mainMenuView.show(user); // RBAC: menú según rol (determinado por el usuario autenticado)
        authController.logout();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
