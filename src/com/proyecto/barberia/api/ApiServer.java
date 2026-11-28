package com.proyecto.barberia.api;

import com.proyecto.barberia.dao.CitaDAO;
import com.proyecto.barberia.model.Cita;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ApiServer {

    private static final int PUERTO = 7070;
    private static final CitaDAO citaDAO = new CitaDAO();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PUERTO), 0);
        server.createContext("/api/citas", ApiServer::manejarCitas);
        server.setExecutor(null);
        server.start();
        System.out.println("Servidor BarberStyle activo en http://localhost:" + PUERTO + "/api/citas");
    }

    private static void manejarCitas(HttpExchange exchange) throws IOException {
        configurarCors(exchange.getResponseHeaders());
        String metodo = exchange.getRequestMethod().toUpperCase();

        if ("OPTIONS".equals(metodo)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String subRuta = path.replaceFirst("^/api/citas/?", "");

        try {
            if (subRuta.isEmpty()) {
                if ("GET".equals(metodo)) {
                    listar(exchange);
                } else if ("POST".equals(metodo)) {
                    crear(exchange);
                } else {
                    enviarJson(exchange, 405, "{\"mensaje\":\"Metodo no permitido\"}");
                }
            } else {
                int id = Integer.parseInt(subRuta);
                if ("GET".equals(metodo)) {
                    buscarPorId(exchange, id);
                } else if ("PUT".equals(metodo)) {
                    actualizar(exchange, id);
                } else if ("DELETE".equals(metodo)) {
                    eliminar(exchange, id);
                } else {
                    enviarJson(exchange, 405, "{\"mensaje\":\"Metodo no permitido\"}");
                }
            }
        } catch (NumberFormatException e) {
            enviarJson(exchange, 400, "{\"mensaje\":\"El ID debe ser un numero entero valido\"}");
        } catch (IllegalArgumentException e) {
            enviarJson(exchange, 400, "{\"mensaje\":\"Formato de fecha (YYYY-MM-DD) o hora (HH:MM:SS) invalido\"}");
        } catch (Exception e) {
            e.printStackTrace();
            enviarJson(exchange, 500, "{\"mensaje\":\"Error interno en el servidor Java\"}");
        }
    }

    private static void listar(HttpExchange exchange) throws IOException {
        List<Cita> citas = citaDAO.listarCitas();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < citas.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(citaToJson(citas.get(i)));
        }
        sb.append("]");
        enviarJson(exchange, 200, sb.toString());
    }

    private static void buscarPorId(HttpExchange exchange, int id) throws IOException {
        Cita cita = citaDAO.buscarPorId(id);
        if (cita == null) {
            enviarJson(exchange, 404, "{\"mensaje\":\"Cita no encontrada\"}");
            return;
        }
        enviarJson(exchange, 200, citaToJson(cita));
    }

    private static void crear(HttpExchange exchange) throws IOException {
        String body = leerCuerpo(exchange.getRequestBody());
        Cita nueva = jsonToCita(body, 0);

        if (citaDAO.existeCruceBarbero(nueva.getIdBarbero(), nueva.getFechaCita(), nueva.getHoraCita())) {
            enviarJson(exchange, 409, "{\"mensaje\":\"El barbero ya tiene una cita activa en esa fecha y hora\"}");
            return;
        }

        boolean ok = citaDAO.agendarCita(nueva);
        if (ok) {
            enviarJson(exchange, 201, "{\"mensaje\":\"Cita agendada correctamente.\"}");
        } else {
            enviarJson(exchange, 400, "{\"mensaje\":\"No se pudo agendar la cita\"}");
        }
    }

    private static void actualizar(HttpExchange exchange, int id) throws IOException {
        Cita existente = citaDAO.buscarPorId(id);
        if (existente == null) {
            enviarJson(exchange, 404, "{\"mensaje\":\"La cita a actualizar no existe\"}");
            return;
        }

        String body = leerCuerpo(exchange.getRequestBody());
        Cita actualizada = jsonToCita(body, id);

        boolean cambioHorarioOBarbero =
                actualizada.getIdBarbero() != existente.getIdBarbero()
                || !actualizada.getFechaCita().equals(existente.getFechaCita())
                || !actualizada.getHoraCita().equals(existente.getHoraCita());

        if (cambioHorarioOBarbero
                && citaDAO.existeCruceBarbero(actualizada.getIdBarbero(), actualizada.getFechaCita(), actualizada.getHoraCita())) {
            enviarJson(exchange, 409, "{\"mensaje\":\"Cruce de horario detectado para el barbero en la nueva fecha/hora\"}");
            return;
        }

        boolean ok = citaDAO.actualizarCita(actualizada);
        if (ok) {
            enviarJson(exchange, 200, "{\"mensaje\":\"Cita actualizada correctamente.\"}");
        } else {
            enviarJson(exchange, 400, "{\"mensaje\":\"No se pudo actualizar la cita\"}");
        }
    }

    private static void eliminar(HttpExchange exchange, int id) throws IOException {
        boolean ok = citaDAO.eliminarCita(id);
        if (ok) {
            enviarJson(exchange, 200, "{\"mensaje\":\"Cita eliminada correctamente.\"}");
        } else {
            enviarJson(exchange, 404, "{\"mensaje\":\"No se encontro o no se pudo eliminar la cita\"}");
        }
    }

    private static Cita jsonToCita(String json, int idForzado) {
        int idCita = idForzado > 0 ? idForzado : extraerInt(json, "idCita", 0);
        int idCliente = extraerIntObligatorio(json, "idCliente");
        int idBarbero = extraerIntObligatorio(json, "idBarbero");
        int idServicio = extraerIntObligatorio(json, "idServicio");
        String fechaStr = extraerStringObligatorio(json, "fechaCita");
        String horaStr = extraerStringObligatorio(json, "horaCita");
        if (horaStr.length() == 5) {
            horaStr = horaStr + ":00";
        }
        String estadoCita = extraerStringObligatorio(json, "estadoCita");

        Cita cita = new Cita();
        cita.setIdCita(idCita);
        cita.setIdCliente(idCliente);
        cita.setIdBarbero(idBarbero);
        cita.setIdServicio(idServicio);
        cita.setFechaCita(Date.valueOf(fechaStr));
        cita.setHoraCita(Time.valueOf(horaStr));
        cita.setEstadoCita(estadoCita);
        return cita;
    }

    private static String citaToJson(Cita c) {
        return String.format(
                "{\"idCita\":%d,\"idCliente\":%d,\"idBarbero\":%d,\"idServicio\":%d,\"fechaCita\":\"%s\",\"horaCita\":\"%s\",\"estadoCita\":\"%s\"}",
                c.getIdCita(),
                c.getIdCliente(),
                c.getIdBarbero(),
                c.getIdServicio(),
                c.getFechaCita(),
                c.getHoraCita(),
                escaparJson(c.getEstadoCita())
        );
    }

    private static int extraerInt(String json, String campo, int porDefecto) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*(\\d+)").matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : porDefecto;
    }

    private static int extraerIntObligatorio(String json, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*(\\d+)").matcher(json);
        if (!m.find()) {
            throw new IllegalArgumentException("Falta el campo entero: " + campo);
        }
        return Integer.parseInt(m.group(1));
    }

    private static String extraerStringObligatorio(String json, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        if (!m.find()) {
            throw new IllegalArgumentException("Falta el campo texto: " + campo);
        }
        return m.group(1).trim();
    }

    private static String escaparJson(String texto) {
        if (texto == null) return "";
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String leerCuerpo(InputStream is) throws IOException {
        return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    }

    private static void configurarCors(Headers headers) {
        headers.add("Access-Control-Allow-Origin", "*");
        headers.add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        headers.add("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void enviarJson(HttpExchange exchange, int codigo, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(codigo, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}