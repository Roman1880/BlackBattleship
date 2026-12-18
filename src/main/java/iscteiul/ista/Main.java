package iscteiul.ista;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Ponto de entrada da aplicação BlackBattleship.
 *
 * <p>A aplicação expõe um servidor HTTP mínimo, sem dependências externas, com dois
 * endpoints: uma página de estado em {@code /} e um <i>liveness probe</i> em
 * {@code /health}. É este processo que corre dentro do contentor Docker descrito no
 * {@code Dockerfile} e que é publicado no Docker Hub pela pipeline de CI/CD.</p>
 *
 * <p>O porto é configurável pela variável de ambiente {@code SERVER_PORT}
 * (ou {@code PORT}, usado por plataformas como o Render/SnapDeploy); por omissão 8080.</p>
 *
 * @author grupo 122669
 * @version 1.0
 */
public class Main {

    /** Versão da aplicação, mostrada na página de estado e no endpoint {@code /health}. */
    public static final String VERSION = "1.0";

    /** Porto por omissão quando nenhuma variável de ambiente está definida. */
    private static final int DEFAULT_PORT = 8080;

    /**
     * Arranca o servidor e fica a aceitar ligações até o processo ser terminado.
     *
     * @param args argumentos de linha de comandos (não usados)
     * @throws IOException se o porto não puder ser aberto
     */
    public static void main(String[] args) throws IOException {
        int port = resolvePort();
        // try-with-resources fecha o ServerSocket e o ExecutorService no fim (Sonar java:S2095)
        try (ServerSocket serverSocket = new ServerSocket(port);
             ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            System.out.printf("BlackBattleship %s a correr em http://0.0.0.0:%d%n", VERSION, port);
            System.out.printf("  pagina de estado : http://localhost:%d/%n", port);
            System.out.printf("  liveness probe   : http://localhost:%d/health%n", port);

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("A encerrar o servidor...");
                pool.shutdown();
            }));

            // termina quando o socket do servidor for fechado (Sonar java:S2189)
            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                pool.submit(() -> handle(socket));
            }
        }
    }

    /**
     * Determina o porto a usar a partir do ambiente.
     *
     * @return o porto configurado, ou {@value #DEFAULT_PORT} se nada estiver definido
     */
    private static int resolvePort() {
        String raw = System.getenv("SERVER_PORT");
        if (raw == null || raw.isBlank()) {
            raw = System.getenv("PORT");
        }
        if (raw == null || raw.isBlank()) {
            return DEFAULT_PORT;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            System.err.printf("SERVER_PORT invalido (%s); a usar %d%n", raw, DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }

    /**
     * Trata uma ligação HTTP já aceite: lê a linha do pedido, decide a resposta e fecha o socket.
     *
     * @param socket ligação aberta com o cliente
     */
    private static void handle(Socket socket) {
        try (socket) {
            socket.setSoTimeout(5_000);
            String requestLine = readRequestLine(socket);
            if (requestLine == null) {
                return;
            }
            String path = extractPath(requestLine);
            OutputStream out = socket.getOutputStream();

            switch (path) {
                case "/health" -> write(out, 200, "application/json",
                        "{\"status\":\"UP\",\"service\":\"BlackBattleship\",\"version\":\"" + VERSION + "\"}");
                case "/", "/index.html" -> write(out, 200, "text/html; charset=utf-8", statusPage());
                default -> write(out, 404, "application/json",
                        "{\"error\":\"not found\",\"path\":\"" + path + "\"}");
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Erro a tratar o pedido: " + e.getMessage());
        }
    }

    /**
     * Lê a primeira linha do pedido HTTP.
     *
     * @param socket ligação com o cliente
     * @return a linha do pedido, ou {@code null} se a ligação estiver vazia
     */
    private static String readRequestLine(Socket socket) throws IOException {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        return reader.readLine();
    }

    /**
     * Extrai o caminho de uma linha de pedido HTTP, descartando o método e a query string.
     *
     * @param requestLine linha no formato {@code GET /caminho HTTP/1.1}
     * @return o caminho pedido, ou {@code "/"} se a linha for inválida
     */
    private static String extractPath(String requestLine) {
        String[] parts = requestLine.split(" ");
        if (parts.length < 2) {
            return "/";
        }
        String path = parts[1];
        int queryStart = path.indexOf('?');
        if (queryStart >= 0) {
            path = path.substring(0, queryStart);
        }
        return path.isEmpty() ? "/" : path;
    }

    /**
     * Escreve uma resposta HTTP completa no socket.
     *
     * @param out     stream de saída
     * @param status  código de estado HTTP
     * @param type    tipo de conteúdo
     * @param body    corpo da resposta
     */
    private static void write(OutputStream out, int status, String type, String body) throws IOException {
        byte[] payload = body.getBytes(StandardCharsets.UTF_8);
        String headers = "HTTP/1.1 " + status + " " + reason(status) + "\r\n"
                + "Content-Type: " + type + "\r\n"
                + "Content-Length: " + payload.length + "\r\n"
                + "Connection: close\r\n"
                + "\r\n";
        out.write(headers.getBytes(StandardCharsets.UTF_8));
        out.write(payload);
        out.flush();
    }

    /**
     * Devolve o texto canónico de um código de estado.
     *
     * @param status código de estado
     * @return a descrição em inglês
     */
    private static String reason(int status) {
        return switch (status) {
            case 200 -> "OK";
            case 404 -> "Not Found";
            default -> "Status";
        };
    }

    /**
     * Página HTML de estado da aplicação.
     *
     * @return o documento HTML
     */
    private static String statusPage() {
        return """
                <!DOCTYPE html>
                <html lang="pt">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>BlackBattleship %s</title>
                  <style>
                    body { font-family: system-ui, sans-serif; background:#0f172a; color:#e2e8f0;
                           margin:0; display:grid; place-items:center; min-height:100vh; }
                    main { max-width: 34rem; padding: 2rem; }
                    h1 { margin:0 0 .25rem; font-size:1.6rem; }
                    p.lead { color:#94a3b8; margin-top:0; }
                    code { background:#1e293b; padding:.15rem .4rem; border-radius:.25rem; }
                    ul { line-height:1.9; padding-left:1.1rem; }
                    a { color:#38bdf8; }
                    .badge { display:inline-block; background:#14532d; color:#86efac;
                             padding:.2rem .6rem; border-radius:999px; font-size:.8rem; }
                  </style>
                </head>
                <body>
                  <main>
                    <span class="badge">a correr</span>
                    <h1>BlackBattleship <small>v%s</small></h1>
                    <p class="lead">Contentor Docker do projeto de Engenharia de Software &mdash; ISCTE 2026/2027.</p>
                    <ul>
                      <li><code>GET /health</code> &mdash; liveness probe (usado pelo Docker e pela pipeline)</li>
                      <li><code>GET /</code> &mdash; esta página</li>
                    </ul>
                    <p>Documentação: <a href="https://Roman1880.github.io/BlackBattleship/">GitHub Pages</a>
                       &middot; <a href="https://Roman1880.github.io/BlackBattleship/apidocs/">Javadoc</a></p>
                  </main>
                </body>
                </html>
                """.formatted(VERSION, VERSION);
    }
}
