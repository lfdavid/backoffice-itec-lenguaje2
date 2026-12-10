package ar.edu.itec.model.entity;

import java.time.LocalDate;

public class Attendance {
    private LocalDate date;
    private boolean present;
    private String studentDni;
    private String subjectSectionCode;
    private String classScheduleCode;

    public Attendance(LocalDate date, boolean present, String studentDni, String subjectSectionCode,
            String classScheduleCode) {
        this.date = date;
        this.present = present;
        this.studentDni = studentDni;
        this.subjectSectionCode = subjectSectionCode;
        this.classScheduleCode = classScheduleCode;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public boolean isPresent() {
        return present;
    }

    public void setPresent(boolean present) {
        this.present = present;
    }

    public String getStudentDni() {
        return studentDni;
    }

    public void setStudentDni(String studentDni) {
        this.studentDni = studentDni;
    }

    public String getSubjectSectionCode() {
        return subjectSectionCode;
    }

    public void setSubjectSectionCode(String subjectSectionCode) {
        this.subjectSectionCode = subjectSectionCode;
    }

    public String getClassScheduleCode() {
        return classScheduleCode;
    }

    public void setClassScheduleCode(String classScheduleCode) {
        this.classScheduleCode = classScheduleCode;
    }
}
