package ar.edu.itec.model.entity;

import java.time.LocalDate;

import ar.edu.itec.model.enums.EvaluationType;

public class Exam { //Parcial
    private EvaluationType evaluationType;
    private LocalDate date;
    private String subjectSectionCode;

    public Exam(EvaluationType evaluationType, LocalDate date, String subjectSectionCode) {
        this.evaluationType = evaluationType;
        this.date = date;
        this.subjectSectionCode = subjectSectionCode;
    }

    public EvaluationType getEvaluationType() {
        return evaluationType;
    }

    public void setEvaluationType(EvaluationType evaluationType) {
        this.evaluationType = evaluationType;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getSubjectSectionCode() {
        return subjectSectionCode;
    }

    public void setSubjectSectionCode(String subjectSectionCode) {
        this.subjectSectionCode = subjectSectionCode;
    }
}
