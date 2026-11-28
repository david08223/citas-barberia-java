package com.proyecto.barberia.main;

import com.proyecto.barberia.dao.CitaDAO;
import com.proyecto.barberia.model.Cita;
import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        CitaDAO citaDAO = new CitaDAO();
        Scanner scanner = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("\n=== GESTION DE CITAS - BARBERIA ===");
            System.out.println("1. Listar citas");
            System.out.println("2. Buscar cita por ID");
            System.out.println("3. Agendar cita");
            System.out.println("4. Actualizar cita");
            System.out.println("5. Eliminar cita");
            System.out.println("0. Salir");
            System.out.print("Elige una opcion: ");

            while (!scanner.hasNextInt()) {
                System.out.print("Ingresa un numero valido: ");
                scanner.next();
            }
            opcion = scanner.nextInt();
            scanner.nextLine();

            switch (opcion) {
                case 1 -> listarCitas(citaDAO);
                case 2 -> buscarCita(citaDAO, scanner);
                case 3 -> agendarCita(citaDAO, scanner);
                case 4 -> actualizarCita(citaDAO, scanner);
                case 5 -> eliminarCita(citaDAO, scanner);
                case 0 -> System.out.println("Saliendo del sistema...");
                default -> System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);

        scanner.close();
    }

    private static void listarCitas(CitaDAO dao) {
        List<Cita> citas = dao.listarCitas();
        System.out.println("\n--- Lista de citas ---");
        if (citas.isEmpty()) {
            System.out.println("No hay citas registradas.");
        } else {
            for (Cita c : citas) {
                System.out.println(c);
            }
        }
    }

    private static void buscarCita(CitaDAO dao, Scanner scanner) {
        System.out.print("ID de la cita a buscar: ");
        int id = leerEntero(scanner);
        Cita cita = dao.buscarPorId(id);
        if (cita != null) {
            System.out.println("Encontrada: " + cita);
        } else {
            System.out.println("No se encontro una cita con ese ID.");
        }
    }

    private static void agendarCita(CitaDAO dao, Scanner scanner) {
        System.out.print("ID del cliente: ");
        int idCliente = leerEntero(scanner);

        System.out.print("ID del barbero: ");
        int idBarbero = leerEntero(scanner);

        System.out.print("ID del servicio: ");
        int idServicio = leerEntero(scanner);

        System.out.print("Fecha (YYYY-MM-DD): ");
        Date fecha = Date.valueOf(scanner.nextLine().trim());

        System.out.print("Hora (HH:MM:SS, ej. 14:30:00): ");
        Time hora = Time.valueOf(scanner.nextLine().trim());

        System.out.print("Estado (Programada / Confirmada / Cancelada): ");
        String estado = scanner.nextLine().trim();

        Cita nueva = new Cita(0, idCliente, idBarbero, idServicio, fecha, hora, estado);
        if (dao.agendarCita(nueva)) {
            System.out.println("Cita agendada correctamente.");
        } else {
            System.out.println("No se pudo agendar la cita.");
        }
    }

    private static void actualizarCita(CitaDAO dao, Scanner scanner) {
        System.out.print("ID de la cita a actualizar: ");
        int id = leerEntero(scanner);

        Cita actual = dao.buscarPorId(id);
        if (actual == null) {
            System.out.println("No existe una cita con ese ID.");
            return;
        }

        System.out.println("Datos actuales: " + actual);
        System.out.print("Nueva fecha (YYYY-MM-DD): ");
        Date fecha = Date.valueOf(scanner.nextLine().trim());

        System.out.print("Nueva hora (HH:MM:SS): ");
        Time hora = Time.valueOf(scanner.nextLine().trim());

        System.out.print("Nuevo estado (Programada / Confirmada / Cancelada): ");
        String estado = scanner.nextLine().trim();

        actual.setFechaCita(fecha);
        actual.setHoraCita(hora);
        actual.setEstadoCita(estado);

        if (dao.actualizarCita(actual)) {
            System.out.println("Cita actualizada correctamente.");
        } else {
            System.out.println("No se pudo actualizar la cita.");
        }
    }

    private static void eliminarCita(CitaDAO dao, Scanner scanner) {
        System.out.print("ID de la cita a eliminar: ");
        int id = leerEntero(scanner);
        if (dao.eliminarCita(id)) {
            System.out.println("Cita eliminada correctamente.");
        } else {
            System.out.println("No se pudo eliminar la cita.");
        }
    }

    private static int leerEntero(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.print("Ingresa un numero entero valido: ");
            scanner.next();
        }
        int valor = scanner.nextInt();
        scanner.nextLine();
        return valor;
    }
}