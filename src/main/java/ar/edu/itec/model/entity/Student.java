package ar.edu.itec.model.entity;

public class Student extends Person { //Estudiante EXTIENDE de Persona (Estudiante hereda de Persona)

    public Student(String name, String surname, String dni, String email, String phoneNumber, boolean active) {
        super(name, surname, dni, email, phoneNumber, active);
    }
    
}
