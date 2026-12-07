package ar.edu.itec.model.entity;

import java.util.ArrayList;
import java.util.List;

public class Subject {
    private String name;
    private boolean active;
    private final List<String> professorDnis;

    public Subject(String name, boolean active) {
        this.name = name;
        this.active = active;
        this.professorDnis = new ArrayList<String>();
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
}
