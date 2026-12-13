package com.appteste.server;

import com.appteste.model.User;
import com.appteste.service.UserService;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.util.*;
import java.util.stream.Collectors;

public class HttpServerApp {
    private static UserService service = new UserService();

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/users", new UsersHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("Servidor rodando em http://localhost:8080");
        System.out.println("GET    /users         - listar todos");
        System.out.println("GET    /users/{id}    - buscar por id");
        System.out.println("POST   /users         - criar usuario");
        System.out.println("PUT    /users/{id}    - atualizar usuario");
        System.out.println("DELETE /users/{id}    - deletar usuario");
    }

    static class UsersHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String[] parts = path.split("/");
            for (var entry : exchange.getRequestHeaders().entrySet()) {
                exchange.getResponseHeaders().add(entry.getKey(), String.join(",", entry.getValue()));
            }

            try {
                if (method.equals("GET") && parts.length == 2) {
                    handleGetAll(exchange);
                } else if (method.equals("GET") && parts.length == 3) {
                    handleGetById(exchange, Integer.parseInt(parts[2]));
                } else if (method.equals("POST") && parts.length == 2) {
                    handlePost(exchange);
                } else if (method.equals("PUT") && parts.length == 3) {
                    handlePut(exchange, Integer.parseInt(parts[2]));
                } else if (method.equals("DELETE") && parts.length == 3) {
                    handleDelete(exchange, Integer.parseInt(parts[2]));
                } else {
                    sendJson(exchange, 404, "{\"erro\":\"Rota nao encontrada\"}");
                }
            } catch (Exception e) {
                sendJson(exchange, 500, "{\"erro\":\"" + e.getMessage() + "\"}");
            }
        }

        private void handleGetAll(HttpExchange exchange) throws IOException {
            List<User> usuarios = service.listarTodos();
            String json = toJson(usuarios);
            sendJson(exchange, 200, json);
        }

        private void handleGetById(HttpExchange exchange, int id) throws IOException {
            User user = service.buscarPorId(id);
            if (user == null) {
                sendJson(exchange, 404, "{\"erro\":\"Usuario nao encontrado\"}");
                return;
            }
            sendJson(exchange, 200, toJson(List.of(user)));
        }

        private void handlePost(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            Map<String, String> obj = fromJson(body);
            User user = new User();
            user.setNome(obj.getOrDefault("nome", ""));
            user.setEmail(obj.getOrDefault("email", ""));
            User criado = service.criar(user);
            sendJson(exchange, 201, toJson(List.of(criado)));
        }

        private void handlePut(HttpExchange exchange, int id) throws IOException {
            User user = service.buscarPorId(id);
            if (user == null) {
                sendJson(exchange, 404, "{\"erro\":\"Usuario nao encontrado\"}");
                return;
            }
            String body = readBody(exchange);
            Map<String, String> obj = fromJson(body);
            user.setNome(obj.getOrDefault("nome", user.getNome()));
            user.setEmail(obj.getOrDefault("email", user.getEmail()));
            service.atualizar(id, user);
            sendJson(exchange, 200, toJson(List.of(user)));
        }

        private void handleDelete(HttpExchange exchange, int id) throws IOException {
            boolean ok = service.deletar(id);
            if (!ok) {
                sendJson(exchange, 404, "{\"erro\":\"Usuario nao encontrado\"}");
                return;
            }
            sendJson(exchange, 200, "{\"mensagem\":\"Usuario deletado com sucesso\"}");
        }

        private String readBody(HttpExchange exchange) throws IOException {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(exchange.getRequestBody()))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }

        private void sendJson(HttpExchange exchange, int code, String json) throws IOException {
            byte[] bytes = json.getBytes();
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(code, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }

        private String toJson(List<User> usuarios) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < usuarios.size(); i++) {
                User u = usuarios.get(i);
                sb.append(String.format(
                    "{\"id\":%d,\"nome\":\"%s\",\"email\":\"%s\"}",
                    u.getId(), escape(u.getNome()), escape(u.getEmail())
                ));
                if (i < usuarios.size() - 1) sb.append(",");
            }
            sb.append("]");
            return sb.toString();
        }

        private Map<String, String> fromJson(String json) {
            Map<String, String> map = new HashMap<>();
            json = json.replaceAll("[{}\"]", "").trim();
            for (String part : json.split(",")) {
                String[] kv = part.split(":", 2);
                if (kv.length == 2) map.put(kv[0].trim(), kv[1].trim());
            }
            return map;
        }

        private String escape(String s) {
            return s == null ? "" : s.replace("\"", "\\\"");
        }
    }
}