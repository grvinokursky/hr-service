package org.team13;

import org.team13.http.ApiServer;

public final class Main {
    private Main() {}

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(setting("APP_PORT", "8080"));
        ApiServer server = new ApiServer(port);
        server.start();
        Runtime.getRuntime().addShutdownHook(new Thread(server::close, "hiring-shutdown"));
        System.out.println("Team13 Hiring Service API: http://localhost:" + server.port());
    }

    private static String setting(String key, String fallback) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = System.getenv(key);
        }
        return value == null || value.isBlank() ? fallback : value;
    }
}
