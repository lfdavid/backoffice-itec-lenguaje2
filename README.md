# Backoffice ITEC N°1

Sistema de **gestión académica por consola** desarrollado en Java puro para el ITEC N°1. Permite administrar alumnos, docentes, materias, inscripciones, asistencias y calificaciones con control de acceso por roles y persistencia en memoria.

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Wrapper-C71A36?logo=apachemaven&logoColor=white)
![Interfaz](https://img.shields.io/badge/Interfaz-Consola-2E7D32)
![Persistencia](https://img.shields.io/badge/Persistencia-En%20memoria-546E7A)

## Funcionalidades por rol

* **Administrador (`ADMIN`):**
  * **Alumnos y Docentes:** alta, consulta, modificación, baja/reactivación lógica (DNI único) y asignación docente-materia.
  * **Materias:** ABM completo y configuración de correlativas.
  * **Inscripciones:** inscripción por comisión (valida estado activo, duplicados y correlativas aprobadas) y cambio de condición (`REGULAR` / `NON_REGULAR`).
* **Docente (`PROFESSOR`):**
  * **Asistencia:** registro por fecha y comisión (restringido a materias asignadas al docente).
  * **Calificaciones:** carga de parciales (`MIDTERM`) y finales (`FINAL`) en escala `1–10`. Exige condición `REGULAR` y correlativas aprobadas para rendir final (aprueba con `>= 6`).
* **Alumno (`STUDENT`):** acceso al menú con vistas de consulta proyectadas para próximas iteraciones.

> **Nota:** Algunas opciones del menú (*Gestión de Carreras*, *Gestión de Comisiones* y acciones de *Alumno*) figuran como *próximamente*.

## Stack y arquitectura

| Componente | Detalle |
| :--- | :--- |
| **Lenguaje y Build** | Java 17 + Maven Wrapper (`./mvnw` / `mvnw.cmd`) |
| **Testing** | JUnit Jupiter 5.11.0 |
| **Arquitectura** | Capas (`View` → `Controller` → `Service` → `Repository`) con inyección manual |
| **Persistencia** | En memoria con datos precargados (*seeds*); se reinicia al cerrar la ejecución |

<details>
<summary><strong>Ver estructura del proyecto y diagrama de clases</strong></summary>

```text
├── Diagrama de Clases-Backoffice-ITEC.drawio.png
└── src/
    ├── main/java/ar/edu/itec/
    │   ├── Main.java            # Punto de entrada e inyección de dependencias
    │   ├── controller/          # Orquestación entre vistas y servicios
    │   ├── model/               # Entidades y enums (Role, CourseStatus, etc.)
    │   ├── repository/          # Contratos e implementaciones en memoria + seeds
    │   ├── service/             # Contratos e implementación de reglas de negocio
    │   └── view/                # Interfaz y menús por consola
    └── test/java/ar/edu/itec/
        └── AppTest.java
```

![Diagrama de Clases](Diagrama%20de%20Clases-Backoffice-ITEC.drawio.png)

</details>

## Instalación y ejecución

Requiere **JDK 17** instalado. En Windows reemplazá `./mvnw` por `mvnw.cmd`.

```bash
# 1. Clonar el repositorio
git clone https://github.com/d4vid26/backoffice-itec-lenguaje2.git
cd backoffice-itec-lenguaje2

# 2. Ejecutar directamente en consola
./mvnw -q exec:java
```

**Otros comandos útiles:**

```bash
./mvnw test                                              # Correr suite de tests
./mvnw clean package && java -jar target/backoffice.jar  # Empaquetar y ejecutar JAR
```

## Usuarios de prueba

El sistema inicia con datos cargados en memoria siguiendo el patrón `contraseña = usuario + 123`:

| Rol | Usuario | Contraseña | Acceso |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `adriana` | `adriana123` | Gestión completa del sistema |
| **PROFESSOR** | `damian` | `damian123` | Carga de asistencia y notas en sus materias |
| **STUDENT** | `david` | `david123` | Menú de alumno (en desarrollo) |

> Existen además otros docentes, alumnos y un usuario `inactivo` precargados para pruebas de validación.