package com.example.delivery;

import java.util.List;

public final class DeliveryDemo {
    public static void main(String[] args) throws Exception {
        String to = System.getenv("REPORT_TO");
        if (to == null || to.isBlank()) throw new IllegalStateException("REPORT_TO is required");
        int sent = new ReportDeliveryService(new InfraiEmailClient()).deliver(
                "creator-demo", "Weekly creator report", List.of(
                        new Subscriber("subscriber-demo", to, Subscriber.Status.ACTIVE)));
        System.out.println("sent reports: " + sent);
    }
}
