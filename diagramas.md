# Diagramas del Sistema - Gestión de Citas Barbería

## 1. Diagrama de Clases

```mermaid
classDiagram
    class Cita {
        -int idCita
        -int idCliente
        -int idBarbero
        -int idServicio
        -Date fechaCita
        -Time horaCita
        -String estadoCita
        +Cita()
        +Cita(int, int, int, int, Date, Time, String)
        +getIdCita() int
        +setIdCita(int) void
        +getIdCliente() int
        +setIdCliente(int) void
        +getIdBarbero() int
        +setIdBarbero(int) void
        +getIdServicio() int
        +setIdServicio(int) void
        +getFechaCita() Date
        +setFechaCita(Date) void
        +getHoraCita() Time
        +setHoraCita(Time) void
        +getEstadoCita() String
        +setEstadoCita(String) void
        +toString() String
    }

    class ConexionBD {
        -String URL
        -String USUARIO
        -String CONTRASENA
        +obtenerConexion() Connection
    }

    class CitaDAO {
        +existeCruceBarbero(int, Date, Time) boolean
        +agendarCita(Cita) boolean
        +listarCitas() List~Cita~
        +buscarPorId(int) Cita
        +actualizarCita(Cita) boolean
        +eliminarCita(int) boolean
    }

    class Main {
        +main(String[]) void
        -listarCitas(CitaDAO) void
        -buscarCita(CitaDAO, Scanner) void
        -agendarCita(CitaDAO, Scanner) void
        -actualizarCita(CitaDAO, Scanner) void
        -eliminarCita(CitaDAO, Scanner) void
        -leerEntero(Scanner) int
    }

    Main --> CitaDAO
    Main --> Cita
    CitaDAO --> ConexionBD
    CitaDAO --> Cita
