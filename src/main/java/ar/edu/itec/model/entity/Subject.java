package ar.edu.itec.model.entity;

import java.util.ArrayList;
import java.util.List;

public class Subject {
    private String code;
    private String name;
    private boolean active;
    private final List<String> professorDnis;
    private final List<String> prerequisiteCodes;

    public Subject(String code, String name, boolean active) {
        this.code = code;
        this.name = name;
        this.active = active;
        this.professorDnis = new ArrayList<String>();
        this.prerequisiteCodes = new ArrayList<String>();
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<String> getProfessorDnis() {
        return professorDnis;
    }

    public List<String> getPrerequisiteCodes() {
        return prerequisiteCodes;
    }
}
