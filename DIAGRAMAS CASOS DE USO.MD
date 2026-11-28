```mermaid
flowchart LR
    Actor([Administrador / Recepcionista])

    subgraph Sistema_Barberia [Sistema de Gestión de Citas - Barbería]
        CU1((Registrar cita / agendarCita))
        CU2((Listar citas / listarCitas))
        CU3((Buscar cita por ID / buscarCita - buscarPorId))
        CU4((Actualizar cita / actualizarCita))
        CU5((Eliminar cita / eliminarCita))
        CU6((Validar cruce de horario por barbero / existeCruceBarbero))
    end

    Actor --- CU1
    Actor --- CU2
    Actor --- CU3
    Actor --- CU4
    Actor --- CU5

    CU1 -.->|include| CU6
    CU4 -.->|include| CU6
```