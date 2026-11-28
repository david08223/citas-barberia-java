# Sistema de Gestión de Citas para Barbería (Java + JDBC + MySQL)

Aplicación en Java estructurada por capas bajo el patrón **DAO (Data Access Object)** para gestionar las citas de una barbería y prevenir conflictos de horario por barbero.

## Arquitectura del proyecto

- `src/com/proyecto/barberia/model/Cita.java`: Entidad que representa una cita (cliente, barbero, servicio, fecha, hora y estado).
- `src/com/proyecto/barberia/dao/ConexionBD.java`: Gestiona la conexión JDBC hacia MySQL.
- `src/com/proyecto/barberia/dao/CitaDAO.java`: Implementa las operaciones CRUD y la validación de cruce de horarios para citas activas (no canceladas) de un mismo barbero.
- `src/com/proyecto/barberia/main/Main.java`: Punto de entrada y flujo interactivo de la aplicación.
- `lib/mysql-connector-j-26.10.0.jar`: Driver JDBC de MySQL.

## Regla principal de negocio

Antes de agendar o actualizar una cita, `CitaDAO` verifica que el barbero seleccionado no tenga otra cita activa (en estado distinto a cancelada) que se cruce en el mismo rango de fecha y hora.

## Base de datos (MySQL / XAMPP)

Asegúrate de tener MySQL activo en XAMPP y crear la base de datos `barberia_citas` junto con la tabla `citas` antes de ejecutar el programa.

## Ejecución en local

1. Clona o abre el repositorio en VS Code.
2. Verifica que `mysql-connector-j-26.10.0.jar` esté en `lib/` y referenciado en el classpath de Java.
3. Confirma las credenciales de conexión en `ConexionBD.java`.
4. Ejecuta `Main.java`.