package ar.edu.itec.service;

import ar.edu.itec.model.entity.User;

public interface AuthService { //Interfaz de Servicio de Autenticación
    User auth(String username, String password);

    String getLastError();

    void closeSession();
}
