package ar.edu.itec.model.entity;

public class Professor extends Person { //Profesor EXTIENDE de Persona (Profesor hereda de Persona) 

    public Professor(String name, String surname, String dni, String email, String phoneNumber, boolean active) {
        super(name, surname, dni, email, phoneNumber, active);
    } 
    
}
