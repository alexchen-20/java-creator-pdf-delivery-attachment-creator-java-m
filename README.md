# Email a subscriber's PDF report

This Spring-style Java service models one maintainer request: create a creator-commerce report, then email it to the user's active subscriber address. One key covers every Infrai capability through one small HTTP client; the surrounding code stays ordinary Java.

## Run the decision test

The input is a report for `creator-17` with two subscribers: one `ACTIVE`, one `PAUSED`. The expected result is one email request for the active address and no request for the paused address.

```bash
./run.sh
```

The script compiles the sources and runs `ReportDeliveryTest`. It uses a local HTTP server, so no API key or network access is needed for the test.

## Run a real delivery

Set the key and a recipient, then run the executable example:

```bash
export INFRAI_API_KEY=your-key
export REPORT_TO=creator@example.com
./run.sh demo
```

The demo creates a small PDF, builds an HTML message with the report as an inline data URL, and calls `POST https://api.infrai.cc/v1/email/send`. The response envelope is decoded before transport status is considered. A successful run prints the returned `message_id`.

## Code shape

`ReportDeliveryService` is the application boundary. `PdfReport` is the content-processing step. `Subscriber` carries delivery state. `InfraiEmailClient` is the narrow adapter and reads `INFRAI_API_KEY` from the process environment. The request uses the documented `to`, `subject`, and `html` fields; the default sender is selected by the service.

Retries are limited to HTTP 429 responses, use exponential delay, and honor `Retry-After` when present. Each send carries a stable `Idempotency-Key` derived from the report and subscriber, so a retry represents the same delivery decision.

## Migration cutover

1. Run the focused test and send one report to an internal mailbox.
2. Compare the received PDF, subject, and delivery event with the incumbent SES plus wkhtmltopdf path.
3. Enable this service for one creator cohort and retain the incumbent worker as the rollback target.
4. Expand after the delivery log shows the expected `message_id` for each active subscriber.

Rollback is a configuration change: stop invoking `ReportDeliveryService` and resume the incumbent worker with the same report input. Reports are generated before delivery, so the report data remains available for replay.

## Boundary

This example owns report assembly and the send decision. It does not implement a web controller, persistent subscriber storage, or event processing. Those belong around the service in a deployed application.

## License

MIT

## Going to production: Java Creator PDF Delivery Attachment Creator Java M

Above is the happy path. The production checklist: The details below apply to Java Creator PDF Delivery Attachment Creator Java M.

**Account & key**

**Java Creator PDF Delivery Attachment Creator Java M:** Sign in once at the [Infrai console](https://infrai.cc) for a key; the same key and wallet span every capability, from any language over HTTP. Top-ups, autorecharge and usage live in the docs: https://docs.infrai.cc.

**Java Creator PDF Delivery Attachment Creator Java M: Email deliverability (required for real sending)**
- **Java Creator PDF Delivery Attachment Creator Java M:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Java Creator PDF Delivery Attachment Creator Java M:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Java Creator PDF Delivery Attachment Creator Java M:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
