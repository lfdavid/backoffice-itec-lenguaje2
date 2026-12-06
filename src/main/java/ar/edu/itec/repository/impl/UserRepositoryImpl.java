package ar.edu.itec.repository.impl;

import java.util.HashMap;
import java.util.Map;

import ar.edu.itec.model.entity.Person;
import ar.edu.itec.model.entity.User;
import ar.edu.itec.model.enums.Role;
import ar.edu.itec.repository.UserRepository;

public class UserRepositoryImpl implements UserRepository { //Implementación de Repositorio de Usuario

    private final Map<String, User> users = new HashMap<>();

    public UserRepositoryImpl() {
        seedUsers();
    }

    @Override
    public void save(User user) {
        users.put(user.getUsername().trim().toLowerCase(), user);
    }

    @Override
    public User findByUsername(String username) {
        if (username == null) {
            return null;
        }
        return users.get(username.trim().toLowerCase());
    }

    /**
     * Carga usuarios de prueba en memoria (idempotente).
     * Contraseñas almacenadas como SHA-256 + salt por usuario (formato salt$hash).
     * Convención de prueba: username = nombre en minúsculas, contraseña = nombre + "123".
     */
    private void seedUsers() {
        if (!users.isEmpty()) {
            return;
        }

        // Estudiantes (ALU / STUDENT)
        save(new User("david",
                "c6d8c38cbb27d7a9f6ed3bb7f65f9c17$c9d118454a160f507365fd2b2a19b51023919f57822a2e85d0b715b0cce08073",
                Role.STUDENT, true,
                new Person("David", "Lopez", "40000001", "david.lopez@itec.edu.ar", "555-1001", true)));

        save(new User("agustin",
                "395a6d5258c48c216790daed106fb31b$2dc030d7b67838181b423142b0694e960a45e488c569a0b61b426d6065b2740b",
                Role.STUDENT, true,
                new Person("Agustin", "Galeano", "40000002", "agustin.galeano@itec.edu.ar", "555-1002", true)));

        save(new User("lucas",
                "6f8e876a7bfcba5335a30862a2e3ab15$084442985bcc905aecd64d1b538815734bf71f649f520a6caec14b3c33962d3d",
                Role.STUDENT, true,
                new Person("Lucas", "Prado", "40000003", "lucas.prado@itec.edu.ar", "555-1003", true)));

        save(new User("ezequiel",
                "a198606b4a32d2658763843f9bd1ecd3$82aeb62d78145cd9fc955abdac450d68065506339015459938961d13517dbcf6",
                Role.STUDENT, true,
                new Person("Ezequiel", "Fontana", "40000004", "ezequiel.fontana@itec.edu.ar", "555-1004", true)));

        // Profesores (DOC / PROFESSOR)
        save(new User("damian",
                "563ef8c22de43f476175feb55e1c3604$7c957033b10b825968efc161818bc55c8baf8ed429073e2a54ad714235aee3de",
                Role.PROFESSOR, true,
                new Person("Damian", "Betancur", "20000001", "damian.betancur@itec.edu.ar", "555-2001", true)));

        save(new User("ricardo",
                "bfc5214aa018572031e2701782ba3287$35a74f7f335ce22daa704803194046bf2ad395894f7b343102f7c9d2da742d8c",
                Role.PROFESSOR, true,
                new Person("Ricardo", "Piriz", "20000002", "ricardo.piriz@itec.edu.ar", "555-2002", true)));

        save(new User("jose",
                "6e67ea60fab015150d05444a3d53064c$e6de13885ca567487d571c40ec929a83be49e0c683c5fb43f8a94e6cf38e1c81",
                Role.PROFESSOR, true,
                new Person("Jose", "Benitez", "20000003", "jose.benitez@itec.edu.ar", "555-2003", true)));

        // Administrador (ADM / ADMIN)
        save(new User("adriana",
                "504e68867c725475b9bed465d3f26c46$5d130d9c902263958bafc7dde40d6c72f30e6e723dc12242fe89e7b34029d5ad",
                Role.ADMIN, true,
                new Person("Adriana", "Pintos", "10000001", "adriana.pintos@itec.edu.ar", "555-0001", true)));

        // Usuario inactivo para validar el escenario 3 de US-AUTH-01.
        save(new User("inactivo",
                "a189216872fa288ef4b4a1c0939e6d5c$acacf88f1413f9247bbd7bf47b9d3e9644b12405f840655dab689d5fe70f6d36",
                Role.STUDENT, false,
                new Person("Usuario", "Inactivo", "40000999", "inactivo@itec.edu.ar", "555-9999", false)));
    }
}
