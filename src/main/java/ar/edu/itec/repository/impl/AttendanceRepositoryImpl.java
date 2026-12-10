package ar.edu.itec.repository.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ar.edu.itec.model.entity.Attendance;
import ar.edu.itec.repository.AttendanceRepository;

public class AttendanceRepositoryImpl implements AttendanceRepository {

    private final List<Attendance> attendances = new ArrayList<Attendance>();

    @Override
    public void save(Attendance attendance) {
        if (attendance == null) {
            return;
        }
        attendances.add(attendance);
    }

    @Override
    public List<Attendance> findBySectionAndDate(String subjectSectionCode, LocalDate date) {
        List<Attendance> result = new ArrayList<Attendance>();
        String sectionKey = normalize(subjectSectionCode);
        if (sectionKey == null || date == null) {
            return result;
        }
        for (Attendance attendance : attendances) {
            if (sectionKey.equals(normalize(attendance.getSubjectSectionCode())) && date.equals(attendance.getDate())) {
                result.add(attendance);
            }
        }
        return result;
    }

    @Override
    public boolean existsBySectionDateAndStudent(String subjectSectionCode, LocalDate date, String studentDni) {
        String sectionKey = normalize(subjectSectionCode);
        String dniKey = normalize(studentDni);
        if (sectionKey == null || date == null || dniKey == null) {
            return false;
        }
        for (Attendance attendance : attendances) {
            if (sectionKey.equals(normalize(attendance.getSubjectSectionCode()))
                    && date.equals(attendance.getDate())
                    && dniKey.equals(normalize(attendance.getStudentDni()))) {
                return true;
            }
        }
        return false;
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return null;
        }
        return normalized;
    }
}
