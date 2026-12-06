import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ServidorCinema {

    public static void main(String[] args) throws IOException {
        BancoCinema.inicializarBanco();

        // Garante que as sessões padrão existam no banco
        BancoCinema.buscarOuCriarSessaoId("The Batman", "19:30", "Sala 01", 32.00, 11, 11);
        BancoCinema.buscarOuCriarSessaoId("Dune 2", "21:15", "Sala 02", 28.00, 11, 11);

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Servir arquivos estáticos (index.html, style.css) da pasta do projeto ou da pasta "web"
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }

            Path arquivo = encontrarArquivo(path);
            if (arquivo != null && Files.exists(arquivo)) {
                String contentType = path.endsWith(".css") ? "text/css; charset=UTF-8" : "text/html; charset=UTF-8";
                byte[] bytes = Files.readAllBytes(arquivo);
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            } else {
                enviarJson(exchange, 404, "{\"erro\":\"Arquivo não encontrado\"}");
            }
        });

        // GET /api/sessoes -> retorna sessões e assentos ocupados do MySQL
        server.createContext("/api/sessoes", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                enviarJson(exchange, 405, "{\"erro\":\"Método não permitido\"}");
                return;
            }
            String json = montarJsonSessoes();
            enviarJson(exchange, 200, json);
        });

        // POST /api/reservas -> salva reserva no MySQL
        server.createContext("/api/reservas", exchange -> {
            String metodo = exchange.getRequestMethod();
            String corpo = lerCorpo(exchange);

            int sessaoId = extrairInt(corpo, "sessaoId");
            int linha = extrairInt(corpo, "linha");
            int coluna = extrairInt(corpo, "coluna");

            if ("POST".equalsIgnoreCase(metodo)) {
                double valorPago = extrairDouble(corpo, "valorPago");
                boolean ok = BancoCinema.salvarReserva(sessaoId, linha, coluna, valorPago);
                if (ok) {
                    enviarJson(exchange, 201, "{\"ok\":true}");
                } else {
                    enviarJson(exchange, 400, "{\"ok\":false,\"erro\":\"Assento já ocupado ou erro no banco\"}");
                }
            } else if ("DELETE".equalsIgnoreCase(metodo)) {
                boolean ok = BancoCinema.removerReserva(sessaoId, linha, coluna);
                if (ok) {
                    enviarJson(exchange, 200, "{\"ok\":true}");
                } else {
                    enviarJson(exchange, 400, "{\"ok\":false,\"erro\":\"Erro ao cancelar reserva\"}");
                }
            } else {
                enviarJson(exchange, 405, "{\"erro\":\"Método não permitido\"}");
            }
        });

        server.start();
        System.out.println("Servidor Cine One rodando em http://localhost:8080");
    }

    private static Path encontrarArquivo(String requestPath) {
        String nomeLimpo = requestPath.startsWith("/") ? requestPath.substring(1) : requestPath;
        Path[] candidatos = {
                Path.of(nomeLimpo),
                Path.of("web", nomeLimpo),
                Path.of("src", "main", "resources", "static", nomeLimpo)
        };
        for (Path p : candidatos) {
            if (Files.exists(p) && !Files.isDirectory(p)) {
                return p;
            }
        }
        return null;
    }

    private static String montarJsonSessoes() {
        StringBuilder sb = new StringBuilder("[");
        String sql = "SELECT id, filme, horario, sala, preco_ingresso, linhas, colunas FROM sessoes ORDER BY id";

        try (Connection conn = BancoCinema.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            boolean primeiro = true;
            while (rs.next()) {
                if (!primeiro) sb.append(",");
                primeiro = false;

                int id = rs.getInt("id");
                String filme = escaparJson(rs.getString("filme"));
                String horario = escaparJson(rs.getString("horario"));
                String sala = escaparJson(rs.getString("sala"));
                double preco = rs.getDouble("preco_ingresso");
                int linhas = rs.getInt("linhas");
                int colunas = rs.getInt("colunas");

                List<String[]> reservas = BancoCinema.carregarReservas(id);
                StringBuilder ocupadosJson = new StringBuilder("{");
                for (int i = 0; i < reservas.size(); i++) {
                    if (i > 0) ocupadosJson.append(",");
                    String[] r = reservas.get(i);
                    ocupadosJson.append("\"").append(r[0]).append("-").append(r[1]).append("\":").append(r[2]);
                }
                ocupadosJson.append("}");

                sb.append("{")
                        .append("\"id\":").append(id).append(",")
                        .append("\"filme\":\"").append(filme).append("\",")
                        .append("\"horario\":\"").append(horario).append("\",")
                        .append("\"sala\":\"").append(sala).append("\",")
                        .append("\"preco\":").append(preco).append(",")
                        .append("\"linhas\":").append(linhas).append(",")
                        .append("\"colunas\":").append(colunas).append(",")
                        .append("\"ocupados\":").append(ocupadosJson)
                        .append("}");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao montar JSON das sessões: " + e.getMessage());
        }

        sb.append("]");
        return sb.toString();
    }

    private static String lerCorpo(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void enviarJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String escaparJson(String texto) {
        if (texto == null) return "";
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static int extrairInt(String json, String chave) {
        Matcher m = Pattern.compile("\"" + chave + "\"\\s*:\\s*(-?\\d+)").matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : -1;
    }

    private static double extrairDouble(String json, String chave) {
        Matcher m = Pattern.compile("\"" + chave + "\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)").matcher(json);
        return m.find() ? Double.parseDouble(m.group(1)) : 0.0;
    }
}