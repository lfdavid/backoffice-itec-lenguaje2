package ar.edu.itec.controller;

import ar.edu.itec.model.entity.User;
import ar.edu.itec.service.AuthService;

/**
 * Controlador delgado de autenticación (US-AUTH-01).
 * Orquesta la vista y delega la lógica de negocio al servicio.
 */
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public User login(String username, String password) {
        return authService.auth(username, password);
    }

    public String getLastError() {
        return authService.getLastError();
    }

    public void logout() {
        authService.closeSession();
    }
}