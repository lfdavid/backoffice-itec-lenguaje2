package ar.edu.itec.model.entity;

public class Grade { //Nota
    private String studentDni;
    private int value;
    private Exam exam;

    public Grade(String studentDni, int value, Exam exam) {
        this.studentDni = studentDni;
        this.value = value;
        this.exam = exam;
    }

    public String getStudentDni() {
        return studentDni;
    }

    public void setStudentDni(String studentDni) {
        this.studentDni = studentDni;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public Exam getExam() {
        return exam;
    }

    public void setExam(Exam exam) {
        this.exam = exam;
    }
}
