package ar.edu.itec.model.entity;

import ar.edu.itec.model.enums.TeachingRole;

public class SubjectAssignment {
    private final String subjectName;
    private final String professorDni;
    private final TeachingRole role;

    public SubjectAssignment(String subjectName, String professorDni, TeachingRole role) {
        this.subjectName = subjectName;
        this.professorDni = professorDni;
        this.role = role;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public String getProfessorDni() {
        return professorDni;
    }

    public TeachingRole getRole() {
        return role;
    }
}
