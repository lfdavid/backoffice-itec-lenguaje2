package ar.edu.itec.model.entity;

import ar.edu.itec.model.enums.CourseStatus;

public class StudentEnrollment { // AlumnoInscripto
    private String studentDni;
    private String subjectSectionCode;
    private CourseStatus courseStatus;
    private String finalGrade;

    public StudentEnrollment(String studentDni, String subjectSectionCode, CourseStatus courseStatus) {
        this.studentDni = studentDni;
        this.subjectSectionCode = subjectSectionCode;
        this.courseStatus = courseStatus;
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

    public CourseStatus getCourseStatus() {
        return courseStatus;
    }

    public void setCourseStatus(CourseStatus courseStatus) {
        this.courseStatus = courseStatus;
    }

    public String getFinalGrade() {
        return finalGrade;
    }

    public void setFinalGrade(String finalGrade) {
        this.finalGrade = finalGrade;
    }
}
