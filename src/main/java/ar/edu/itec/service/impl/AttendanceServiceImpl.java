package ar.edu.itec.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ar.edu.itec.model.entity.Attendance;
import ar.edu.itec.model.entity.ClassSchedule;
import ar.edu.itec.model.entity.Professor;
import ar.edu.itec.model.entity.StudentEnrollment;
import ar.edu.itec.model.entity.Subject;
import ar.edu.itec.model.entity.SubjectSection;
import ar.edu.itec.repository.AttendanceRepository;
import ar.edu.itec.repository.ClassScheduleRepository;
import ar.edu.itec.repository.ProfessorRepository;
import ar.edu.itec.repository.StudentEnrollmentRepository;
import ar.edu.itec.repository.SubjectRepository;
import ar.edu.itec.repository.SubjectSectionRepository;
import ar.edu.itec.service.AttendanceMark;
import ar.edu.itec.service.AttendanceService;

public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentEnrollmentRepository enrollmentRepository;
    private final SubjectSectionRepository sectionRepository;
    private final ClassScheduleRepository classScheduleRepository;
    private final SubjectRepository subjectRepository;
    private final ProfessorRepository professorRepository;

    public AttendanceServiceImpl(AttendanceRepository attendanceRepository,
            StudentEnrollmentRepository enrollmentRepository,
            SubjectSectionRepository sectionRepository,
            ClassScheduleRepository classScheduleRepository,
            SubjectRepository subjectRepository,
            ProfessorRepository professorRepository) {
        this.attendanceRepository = attendanceRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.sectionRepository = sectionRepository;
        this.classScheduleRepository = classScheduleRepository;
        this.subjectRepository = subjectRepository;
        this.professorRepository = professorRepository;
    }

    @Override
    public List<SubjectSection> findSectionsAssignedToProfessor(String professorDni) {
        List<SubjectSection> result = new ArrayList<SubjectSection>();
        String dniKey = normalize(professorDni);
        if (dniKey == null) {
            return result;
        }
        for (SubjectSection section : sectionRepository.findAll()) {
            Subject subject = subjectRepository.findByCode(section.getSubjectCode());
            if (subject != null && subjectRepository.existsAssignment(subject.getCode(), dniKey)) {
                result.add(section);
            }
        }
        return result;
    }

    @Override
    public List<ClassSchedule> findSchedulesBySection(String subjectSectionCode) {
        return classScheduleRepository.findBySubjectSectionCode(subjectSectionCode);
    }

    @Override
    public List<StudentEnrollment> findEnrollmentsBySection(String subjectSectionCode) {
        return enrollmentRepository.findBySubjectSectionCode(subjectSectionCode);
    }

    @Override
    public List<String> registerAttendance(String professorDni, String subjectSectionCode, String classScheduleCode,
            LocalDate date, List<AttendanceMark> marks) {
        List<String> errors = new ArrayList<String>();
        String dniKey = normalize(professorDni);
        String sectionKey = normalize(subjectSectionCode);
        String scheduleKey = normalize(classScheduleCode);

        if (dniKey == null) {
            errors.add("Docente no autenticado.");
            return errors;
        }
        Professor professor = professorRepository.findByDni(dniKey);
        if (professor == null || !professor.isActive()) {
            errors.add("Docente no encontrado o inactivo.");
            return errors;
        }
        if (sectionKey == null) {
            errors.add("La comisión es obligatoria.");
            return errors;
        }
        SubjectSection section = sectionRepository.findByCode(sectionKey);
        if (section == null) {
            errors.add("Comisión no encontrada");
            return errors;
        }
        Subject subject = subjectRepository.findByCode(section.getSubjectCode());
        if (subject == null) {
            errors.add("Materia no encontrada");
            return errors;
        }
        if (!subjectRepository.existsAssignment(subject.getCode(), dniKey)) {
            errors.add("El docente no está asignado a la materia.");
            return errors;
        }
        if (scheduleKey == null) {
            errors.add("La clase es obligatoria.");
            return errors;
        }
        ClassSchedule schedule = classScheduleRepository.findByCode(scheduleKey);
        if (schedule == null) {
            errors.add("Clase no encontrada");
            return errors;
        }
        if (!normalize(section.getCode()).equals(normalize(schedule.getSubjectSectionCode()))) {
            errors.add("La clase no pertenece a la comisión seleccionada.");
            return errors;
        }
        if (date == null) {
            errors.add("La fecha es obligatoria.");
            return errors;
        }

        List<StudentEnrollment> enrollments = enrollmentRepository.findBySubjectSectionCode(section.getCode());
        if (enrollments == null || enrollments.isEmpty()) {
            errors.add("No hay alumnos inscriptos en la comisión.");
            return errors;
        }
        if (marks == null || marks.isEmpty()) {
            errors.add("Debe registrar la asistencia de al menos un alumno.");
            return errors;
        }

        for (StudentEnrollment enrollment : enrollments) {
            AttendanceMark mark = findMarkForStudent(marks, enrollment.getStudentDni());
            if (mark == null) {
                errors.add("Falta registrar asistencia para el alumno DNI " + enrollment.getStudentDni() + ".");
                continue;
            }
            if (attendanceRepository.existsBySectionDateAndStudent(section.getCode(), date, enrollment.getStudentDni())) {
                errors.add("Ya existe asistencia registrada para el alumno DNI " + enrollment.getStudentDni()
                        + " en la fecha indicada.");
            }
        }
        if (!errors.isEmpty()) {
            return errors;
        }

        for (StudentEnrollment enrollment : enrollments) {
            AttendanceMark mark = findMarkForStudent(marks, enrollment.getStudentDni());
            attendanceRepository.save(new Attendance(date, mark.isPresent(), enrollment.getStudentDni(),
                    section.getCode(), schedule.getCode()));
        }
        return errors;
    }

    private AttendanceMark findMarkForStudent(List<AttendanceMark> marks, String studentDni) {
        String dniKey = normalize(studentDni);
        if (dniKey == null) {
            return null;
        }
        for (AttendanceMark mark : marks) {
            if (mark != null && dniKey.equals(normalize(mark.getStudentDni()))) {
                return mark;
            }
        }
        return null;
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed;
    }
}
