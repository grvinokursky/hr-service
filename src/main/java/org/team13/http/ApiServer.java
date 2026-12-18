package org.team13.http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class ApiServer implements AutoCloseable {
    public static final int DEFAULT_HTTP_THREADS = 8;
    public static final int DEFAULT_HTTP_QUEUE_SIZE = 64;

    private final HttpServer server;
    private final ExecutorService executor;

    public ApiServer(int port) throws IOException {
        this(port, DEFAULT_HTTP_THREADS, DEFAULT_HTTP_QUEUE_SIZE);
    }

    public ApiServer(int port, int threads, int queueSize) throws IOException {
        executor =
                new ThreadPoolExecutor(
                        threads,
                        threads,
                        0,
                        TimeUnit.MILLISECONDS,
                        new ArrayBlockingQueue<>(queueSize),
                        new ThreadPoolExecutor.CallerRunsPolicy());
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(executor);
        server.createContext("/", this::handle);
    }

    public void start() {
        server.start();
    }

    public int port() {
        return server.getAddress().getPort();
    }

    @Override
    public void close() {
        try {
            server.stop(0);
        } finally {
            executor.shutdownNow();
        }
    }

    private void handle(HttpExchange exchange) throws IOException {
        byte[] bytes =
                "{\"error\":\"NOT_FOUND\",\"message\":\"Маршрут не найден\",\"details\":[]}"
                        .getBytes(StandardCharsets.UTF_8);
        try {
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(404, bytes.length);
            exchange.getResponseBody().write(bytes);
        } finally {
            exchange.close();
        }
    }
}
