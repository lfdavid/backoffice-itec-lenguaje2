package ar.edu.itec.view;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import ar.edu.itec.controller.AttendanceController;
import ar.edu.itec.controller.StudentController;
import ar.edu.itec.controller.SubjectController;
import ar.edu.itec.model.entity.ClassSchedule;
import ar.edu.itec.model.entity.Student;
import ar.edu.itec.model.entity.StudentEnrollment;
import ar.edu.itec.model.entity.Subject;
import ar.edu.itec.model.entity.SubjectSection;
import ar.edu.itec.model.entity.User;
import ar.edu.itec.service.AttendanceMark;

public class AttendanceView {

    private final AttendanceController attendanceController;
    private final SubjectController subjectController;
    private final StudentController studentController;

    public AttendanceView(AttendanceController attendanceController, SubjectController subjectController,
            StudentController studentController) {
        this.attendanceController = attendanceController;
        this.subjectController = subjectController;
        this.studentController = studentController;
    }

    public void showRegisterAttendance(User teacherUser) {
        ConsoleInput.clearScreen();
        System.out.println("==========================================");
        System.out.println("|         BACKOFFICE ITEC N°1            |");
        System.out.println("|         REGISTRAR ASISTENCIA           |");
        System.out.println("==========================================");
        System.out.println("  (Ingrese 0 en cualquier campo para cancelar)");

        String teacherDni = teacherUser != null && teacherUser.getPerson() != null ? teacherUser.getPerson().getDni() : null;
        if (teacherDni == null || teacherDni.trim().isEmpty()) {
            System.out.println();
            System.out.println("  [ERROR] No se pudo identificar al docente autenticado.");
            ConsoleInput.pause();
            return;
        }

        SubjectSection section = selectSection(teacherDni);
        if (section == null) {
            return;
        }

        ClassSchedule schedule = selectSchedule(section);
        if (schedule == null) {
            return;
        }

        LocalDate date = askDate();
        if (date == null) {
            return;
        }

        List<StudentEnrollment> enrollments = attendanceController.findEnrollmentsBySection(section.getCode());
        if (enrollments == null || enrollments.isEmpty()) {
            System.out.println();
            System.out.println("  [ERROR] No hay alumnos inscriptos en la comisión.");
            ConsoleInput.pause();
            return;
        }

        System.out.println();
        System.out.println("  Marque asistencia por alumno (P=Presente / A=Ausente)");
        System.out.println("  ----------------------------------------");
        List<AttendanceMark> marks = new ArrayList<AttendanceMark>();
        for (StudentEnrollment enrollment : enrollments) {
            Student student = studentController.findByDni(enrollment.getStudentDni());
            String label = enrollment.getStudentDni();
            if (student != null) {
                label = student.getDni() + " - " + student.getName() + " " + student.getSurname();
            }
            Boolean present = askPresent(label);
            if (present == null) {
                return;
            }
            marks.add(new AttendanceMark(enrollment.getStudentDni(), present.booleanValue()));
        }

        String confirmation = ConsoleInput.readLine("  ¿Confirmar registro de asistencia? (S/N): ").trim();
        if (!isConfirmed(confirmation)) {
            showCancelMessage();
            return;
        }

        List<String> errors = attendanceController.registerAttendance(teacherDni, section.getCode(), schedule.getCode(), date, marks);
        System.out.println();
        if (errors.isEmpty()) {
            System.out.println("  Asistencia registrada correctamente.");
        } else {
            System.out.println("  No se pudo registrar la asistencia:");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
        ConsoleInput.pause();
    }

    private SubjectSection selectSection(String teacherDni) {
        List<SubjectSection> sections = attendanceController.findSectionsAssignedToProfessor(teacherDni);
        if (sections == null || sections.isEmpty()) {
            System.out.println();
            System.out.println("  [ERROR] No tiene comisiones/materias asignadas para registrar asistencia.");
            ConsoleInput.pause();
            return null;
        }

        System.out.println();
        System.out.println("  Seleccione la comisión:");
        System.out.println("  ----------------------------------------");
        for (int i = 0; i < sections.size(); i++) {
            SubjectSection section = sections.get(i);
            Subject subject = subjectController.findByCode(section.getSubjectCode());
            String subjectLabel = subject == null ? section.getSubjectCode() : subject.getCode() + " - " + subject.getName();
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
            int index = parseIndex(input, sections.size());
            if (index == -1) {
                showInputError("Opción inválida. Ingrese un número de la lista.");
                continue;
            }
            return sections.get(index);
        }
    }

    private ClassSchedule selectSchedule(SubjectSection section) {
        List<ClassSchedule> schedules = attendanceController.findSchedulesBySection(section.getCode());
        if (schedules == null || schedules.isEmpty()) {
            System.out.println();
            System.out.println("  [ERROR] La comisión no tiene clases definidas.");
            ConsoleInput.pause();
            return null;
        }
        if (schedules.size() == 1) {
            return schedules.get(0);
        }

        System.out.println();
        System.out.println("  Seleccione la clase:");
        System.out.println("  ----------------------------------------");
        for (int i = 0; i < schedules.size(); i++) {
            ClassSchedule schedule = schedules.get(i);
            String slot = schedule.getTimeSlot() == null ? "" : " (" + schedule.getTimeSlot().getInitHour() + "-" + schedule.getTimeSlot().getEndHour() + ")";
            System.out.println("  " + (i + 1) + ". " + schedule.getCode() + " | " + schedule.getDayOfWeek() + slot);
            System.out.println();
        }
        System.out.println("  0. Cancelar");
        while (true) {
            String input = ConsoleInput.readLine("  Seleccione una opción: ").trim();
            if (isCancel(input)) {
                showCancelMessage();
                return null;
            }
            int index = parseIndex(input, schedules.size());
            if (index == -1) {
                showInputError("Opción inválida. Ingrese un número de la lista.");
                continue;
            }
            return schedules.get(index);
        }
    }

    private LocalDate askDate() {
        while (true) {
            String value = ConsoleInput.readLine("  Fecha de la clase (YYYY-MM-DD): ").trim();
            if (isCancel(value)) {
                showCancelMessage();
                return null;
            }
            if (value.isEmpty()) {
                showInputError("La fecha es obligatoria.");
                continue;
            }
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException e) {
                showInputError("Fecha inválida. Use formato YYYY-MM-DD.");
            }
        }
    }

    private Boolean askPresent(String studentLabel) {
        while (true) {
            String value = ConsoleInput.readLine("  " + studentLabel + " [P/A]: ").trim();
            if (isCancel(value)) {
                showCancelMessage();
                return null;
            }
            if ("P".equalsIgnoreCase(value)) {
                return Boolean.TRUE;
            }
            if ("A".equalsIgnoreCase(value)) {
                return Boolean.FALSE;
            }
            showInputError("Valor inválido. Ingrese P (presente) o A (ausente).");
        }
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

    private void showCancelMessage() {
        System.out.println();
        System.out.println("  Operación cancelada.");
        ConsoleInput.pause();
    }
}
