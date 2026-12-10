package ar.edu.itec.repository;

import java.time.LocalDate;
import java.util.List;

import ar.edu.itec.model.entity.Attendance;

public interface AttendanceRepository {
    void save(Attendance attendance);

    List<Attendance> findBySectionAndDate(String subjectSectionCode, LocalDate date);

    boolean existsBySectionDateAndStudent(String subjectSectionCode, LocalDate date, String studentDni);
}
