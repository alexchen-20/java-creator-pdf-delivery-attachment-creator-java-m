package com.example.delivery;

import java.io.IOException;
import java.util.List;

public final class ReportDeliveryService {
    private final InfraiEmailClient emailClient;

    public ReportDeliveryService(InfraiEmailClient emailClient) { this.emailClient = emailClient; }

    public int deliver(String creatorId, String title, List<Subscriber> subscribers)
            throws IOException, InterruptedException {
        long active = subscribers.stream().filter(s -> s.status() == Subscriber.Status.ACTIVE).count();
        PdfReport report = PdfReport.create(creatorId, title, (int) active);
        int sent = 0;
        for (Subscriber subscriber : subscribers) {
            if (subscriber.status() != Subscriber.Status.ACTIVE) continue;
            String html = "<p>Your creator report is attached.</p><a href=\"" + report.dataUrl() + "\">PDF report</a>";
            emailClient.send(subscriber.email(), title, html, creatorId + ":" + subscriber.id() + ":" + title);
            sent++;
        }
        return sent;
    }
}
