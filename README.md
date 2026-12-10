# Backoffice ITEC N°1

Sistema de **backoffice académico por consola** para ITEC N°1. Permite gestionar usuarios, alumnos, profesores, materias, inscripciones, asistencias y calificaciones en un flujo de escritorio simple.

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Wrapper-C71A36?logo=apachemaven&logoColor=white)
![Interfaz](https://img.shields.io/badge/Interfaz-Consola-2E7D32)
![Persistencia](https://img.shields.io/badge/Persistencia-En%20memoria-546E7A)

## Características principales

- **Autenticación por rol:** inicio de sesión con usuario y contraseña; menú según rol (`ADMIN`, `PROFESSOR`, `STUDENT`).
- **Gestión de alumnos (ADMIN):** alta, consulta, modificación y baja lógica (DNI único).
- **Gestión de profesores (ADMIN):** alta, consulta, modificación, baja/reactivación lógica y asignación de profesor a materia.
- **Gestión de materias (ADMIN):** alta, consulta, listado, modificación, baja lógica y definición de correlativas.
- **Gestión de inscripciones (ADMIN):** inscripción por comisión, listado de comisiones, listado de inscripciones y actualización manual de condición (`REGULAR` / `NON_REGULAR`).
- **Registro de asistencia (DOCENTE):** carga de asistencia por comisión/clase definida y fecha para alumnos inscriptos (con validación de asignación docente-materia).
- **Registro de calificaciones (DOCENTE):** carga de notas parciales (`MIDTERM`) y finales (`FINAL`) con validación de reglas de negocio.
- **Opciones en evolución:** “Gestión de Carreras”, “Gestión de Comisiones” y acciones del menú Alumno se muestran como *próximamente*.

## Stack y requisitos

| Componente | Detalle |
|---|---|
| **Lenguaje** | Java 17 (`maven.compiler.release=17`) |
| **Build** | Maven (incluye Maven Wrapper: `mvnw` / `mvnw.cmd`) |
| **Dependencias** | JUnit Jupiter 5.11.0 (scope test) |
| **Persistencia** | En memoria (sin base de datos; los datos se reinician al cerrar la app) |
| **Interfaz** | Consola (CLI) |

**Requisito previo:** tener instalado un **JDK 17** y acceso a terminal.

## Estructura del proyecto

```text
.
├── pom.xml
├── mvnw / mvnw.cmd
├── README.md
├── LICENSE
├── Diagrama de Clases-Backoffice-ITEC.drawio.png
└── src/
    ├── main/java/ar/edu/itec/
    │   ├── Main.java                  # Punto de entrada y cableado manual
    │   ├── controller/                # Controladores (orquestación)
    │   ├── model/
    │   │   ├── entity/                # Entidades del dominio
    │   │   └── enums/                 # Enums (Role, CourseStatus, etc.)
    │   ├── repository/
    │   │   ├── *Repository.java       # Contratos de repositorio
    │   │   └── impl/                  # Implementaciones en memoria + seeds
    │   ├── service/
    │   │   ├── *Service.java          # Contratos de servicio
    │   │   └── impl/                  # Reglas de negocio
    │   └── view/                      # Vistas de consola (menús/flujos)
    └── test/java/ar/edu/itec/
        └── AppTest.java
```

## Instalación y ejecución

1. **Clonar el repositorio**
   ```bash
   git clone <url-del-repositorio>
   cd backoffice-itec-lenguaje2
   ```

2. **Compilar**
   ```bash
   ./mvnw -q -DskipTests clean compile
   ```

3. **Ejecutar en consola**
   ```bash
   ./mvnw -q exec:java
   ```

### Comandos útiles

```bash
# Ejecutar tests
./mvnw test

# Generar JAR ejecutable
./mvnw clean package

# Ejecutar el JAR generado
java -jar target/backoffice.jar
```

> En Windows, usar `mvnw.cmd` en lugar de `./mvnw`.

## Uso / Ejemplos

Al iniciar la app se muestra el menú de login (`Iniciar sesion` / `Salir del sistema`). La contraseña se ingresa en consola.

### Usuarios de prueba (seed en memoria)

La convención de prueba es: **usuario** = nombre en minúsculas, **contraseña** = `nombre + 123`.

| Rol | Usuario | Contraseña | Nombre |
|---|---|---|---|
| **ADMIN** | `adriana` | `adriana123` | Adriana Pintos |
| **PROFESSOR** | `damian` | `damian123` | Damian Betancur |
| **PROFESSOR** | `ricardo` | `ricardo123` | Ricardo Piriz |
| **PROFESSOR** | `jose` | `jose123` | Jose Benitez |
| **STUDENT** | `david` | `david123` | David Lopez |
| **STUDENT** | `agustin` | `agustin123` | Agustin Galeano |
| **STUDENT** | `lucas` | `lucas123` | Lucas Prado |
| **STUDENT** | `ezequiel` | `ezequiel123` | Ezequiel Fontana |

> También existe un usuario `inactivo` (sin acceso) para validar el caso de usuario inactivo.

### Flujos principales

- **ADMIN:** gestionar alumnos/profesores/materias, inscribir alumnos en comisiones, listar comisiones/inscripciones y actualizar condición de cursada.
- **DOCENTE:** registrar asistencia por comisión/fecha y registrar calificaciones (parcial o final).
- **STUDENT:** menú disponible con opciones marcadas como próximas.

### Reglas de negocio destacadas

- **Inscripción:** valida alumno/comisión/materia activos, duplicados y correlativas aprobadas.
- **Asistencia:** el docente solo puede registrar asistencia en materias/comisiones asignadas.
- **Calificaciones:** nota entera de `1` a `10`; la nota final solo se registra si el alumno está `REGULAR` y cumple correlativas (si aplica); nota final `>= 6` aprueba.

## Estado / Próximos pasos

- **Estado:** proyecto académico/funcional en evolución (consola, Java puro, sin BD).
- **Pendientes visibles en el menú:** gestión de carreras, gestión de comisiones y funcionalidades del perfil alumno.
- **Nota:** al usar persistencia en memoria, los datos precargados y los cambios se pierden al finalizar la ejecución.
