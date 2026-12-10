package ar.edu.itec.controller;

import java.time.LocalDate;
import java.util.List;

import ar.edu.itec.model.entity.ClassSchedule;
import ar.edu.itec.model.entity.StudentEnrollment;
import ar.edu.itec.model.entity.SubjectSection;
import ar.edu.itec.service.AttendanceMark;
import ar.edu.itec.service.AttendanceService;

public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    public List<String> registerAttendance(String professorDni, String subjectSectionCode, String classScheduleCode,
            LocalDate date, List<AttendanceMark> marks) {
        return attendanceService.registerAttendance(professorDni, subjectSectionCode, classScheduleCode, date, marks);
    }

    public List<SubjectSection> findSectionsAssignedToProfessor(String professorDni) {
        return attendanceService.findSectionsAssignedToProfessor(professorDni);
    }

    public List<ClassSchedule> findSchedulesBySection(String subjectSectionCode) {
        return attendanceService.findSchedulesBySection(subjectSectionCode);
    }

    public List<StudentEnrollment> findEnrollmentsBySection(String subjectSectionCode) {
        return attendanceService.findEnrollmentsBySection(subjectSectionCode);
    }
}
