package com.example.delivery;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class InfraiEmailClient {
    // Canonical request: POST https://api.infrai.cc/v1/email/send
    private static final URI SEND = URI.create("https://api.infrai.cc/v1/email/send");
    private final HttpClient http;
    private final String key;

    public InfraiEmailClient() { this(HttpClient.newHttpClient(), System.getenv("INFRAI_API_KEY")); }

    public InfraiEmailClient(HttpClient http, String key) {
        this.http = http;
        this.key = key;
    }

    public String send(String to, String subject, String html, String deliveryKey)
            throws IOException, InterruptedException {
        if (key == null || key.isBlank()) throw new IllegalStateException("INFRAI_API_KEY is required");
        String json = "{\"to\":\"" + quote(to) + "\",\"subject\":\"" + quote(subject)
                + "\",\"html\":\"" + quote(html) + "\"}";
        long delay = 250;
        for (int attempt = 0; attempt < 3; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(SEND)
                    .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json").header("Idempotency-Key", deliveryKey)
                    .method("POST", HttpRequest.BodyPublishers.ofString(json)).build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            boolean ok = envelope.contains("\"ok\":true");
            if (response.statusCode() == 429) {
                Thread.sleep(retryDelay(response, delay));
                delay *= 2;
                continue;
            }
            if (!ok)
                throw new IllegalStateException("Infrai email rejected: " + error(envelope));
            return value(envelope, "message_id");
        }
        throw new IOException("email send retry limit reached");
    }

    private static long retryDelay(HttpResponse<?> response, long fallback) {
        try { return Long.parseLong(response.headers().firstValue("Retry-After").orElse("")) * 1000; }
        catch (NumberFormatException e) { return fallback; }
    }

    private static String value(String json, String name) {
        Matcher m = Pattern.compile("\\\"" + name + "\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"").matcher(json);
        return m.find() ? m.group(1) : "";
    }

    private static String error(String json) { return value(json, "code"); }
    private static String quote(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n"); }
}
