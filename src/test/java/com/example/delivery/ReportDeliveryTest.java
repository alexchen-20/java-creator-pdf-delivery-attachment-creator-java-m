package com.example.delivery;

import java.net.http.HttpClient;
import java.util.ArrayList;
import java.util.List;

public final class ReportDeliveryTest {
    public static void main(String[] args) throws Exception {
        List<String> recipients = new ArrayList<>();
        InfraiEmailClient client = new InfraiEmailClient(HttpClient.newHttpClient(), "test-key") {
            @Override public String send(String to, String subject, String html, String key) {
                recipients.add(to);
                if (!html.contains("data:application/pdf;base64,")) throw new AssertionError("PDF missing");
                return "msg-test";
            }
        };
        int sent = new ReportDeliveryService(client).deliver("creator-17", "Monthly report", List.of(
                new Subscriber("a", "active@example.com", Subscriber.Status.ACTIVE),
                new Subscriber("p", "paused@example.com", Subscriber.Status.PAUSED)));
        if (sent != 1 || !recipients.equals(List.of("active@example.com")))
            throw new AssertionError("subscriber decision was incorrect: " + recipients);
        System.out.println("ReportDeliveryTest passed");
    }
}
