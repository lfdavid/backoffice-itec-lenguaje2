package ar.edu.itec.model.entity;

public class SubjectSection { // ComisiónMateria
    private String code;
    private String subjectCode;
    private boolean active;

    public SubjectSection(String code, String subjectCode, boolean active) {
        this.code = code;
        this.subjectCode = subjectCode;
        this.active = active;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
