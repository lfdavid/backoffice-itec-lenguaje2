package ar.edu.itec.service;

public class AttendanceMark {
    private final String studentDni;
    private final boolean present;

    public AttendanceMark(String studentDni, boolean present) {
        this.studentDni = studentDni;
        this.present = present;
    }

    public String getStudentDni() {
        return studentDni;
    }

    public boolean isPresent() {
        return present;
    }
}
