package ar.edu.itec.service;

import java.time.LocalDate;
import java.util.List;

import ar.edu.itec.model.entity.ClassSchedule;
import ar.edu.itec.model.entity.StudentEnrollment;
import ar.edu.itec.model.entity.SubjectSection;

public interface AttendanceService {
    List<String> registerAttendance(String professorDni, String subjectSectionCode, String classScheduleCode,
            LocalDate date, List<AttendanceMark> marks);

    List<SubjectSection> findSectionsAssignedToProfessor(String professorDni);

    List<ClassSchedule> findSchedulesBySection(String subjectSectionCode);

    List<StudentEnrollment> findEnrollmentsBySection(String subjectSectionCode);
}
