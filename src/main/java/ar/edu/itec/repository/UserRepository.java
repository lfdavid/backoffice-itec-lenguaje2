package ar.edu.itec.repository;

import ar.edu.itec.model.entity.User;

public interface UserRepository { //Interfaz de Repositorio de Usuario
    void save(User user);
    
    User findByUsername(String username);
}
