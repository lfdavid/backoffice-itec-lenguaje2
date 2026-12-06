package ar.edu.itec.model.entity;

public class Person { //Persona
    private String name;
    private String surname;
    private String dni;
    private String email;
    private String phoneNumber;
    private boolean active;

    //constructors
    public Person(String name, String surname, String dni, String email, String phoneNumber, boolean active) {
        this.name = name;
        this.surname = surname;
        this.dni = dni;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.active = active;
    }
    
    //getters and setters
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }
    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getDni() {
        return dni;
    }
    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public boolean isActive() {
        return active;
    }
    public void setActive(boolean active) {
        this.active = active;
    }
}
