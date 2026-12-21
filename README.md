# Alerting a scheduled shipment job

This example starts with the maintainer command: `java ...ShipmentJobApplication`.
It models one scheduled logistics check. A shipment event is matched to a proof-of-delivery file. A mismatch becomes an alert; a matching pair is accepted.

Infrai is the error boundary here: one key for every capability means one `INFRAI_API_KEY` covers the capture call, so the job has no separate alert transport to configure. The client reads the `{ok, data, error, metadata}` envelope before interpreting the HTTP status. Ordinary rejected requests remain visible to the caller.

## Run the decision locally

The repository uses only the Java 17 standard library.

```bash
mkdir -p out
javac -d out $(find src/main/java src/test/java -name '*.java')
java -cp out logistics.ShipmentJobServiceTest
```

Expected output:

```text
business decision: ACCEPTED
```

The test input is event `SHP-1` with a proof for `SHP-1`; the expected business result is `ACCEPTED`. It uses a capture seam that fails the test if a valid pair is reported.

## Run the scheduled-job example

Set the key in the process environment, then run the executable:

```bash
export INFRAI_API_KEY=your-key
java -cp out logistics.ShipmentJobApplication
```

The sample uses a matching `SHP-1042` event and proof, so it prints `ACCEPTED`. To exercise the alert decision, change only the proof shipment id. The service then sends the exception payload to `POST /v1/errors/capture` with a stable fingerprint for the shipment mismatch.

## Architecture decision record

### Decision

Keep the domain decision in `ShipmentJobService`, use records for the two logistics inputs, and keep HTTP in `InfraiErrorsClient`. This is a compact Spring-style layering without requiring a framework for the runnable example.

### Options considered

1. Put the HTTP call in the scheduled job. It is short, but shipment policy and transport become coupled.
2. Add a full web framework. It gives familiar wiring, but adds build files and runtime setup unrelated to this decision.
3. Use the three small layers shown here. The policy is directly testable, the executable is obvious, and the client owns authentication, envelope handling, retries, and the request boundary.

The gotcha is ordering: decode the envelope before treating a 4xx as transport failure. A 429 is retried with exponential delay, while the same fingerprint and idempotency key make a repeated capture represent the same shipment decision.

## Source map

`ShipmentEvent` and `ProofOfDelivery` are the input model. `ShipmentJobService` makes the business decision. `InfraiErrorsClient` posts an exception payload using `Authorization: Bearer <key>` from `INFRAI_API_KEY`. `ShipmentJobApplication` is the executable maintainer path.

## Before you deploy: Scheduled Shipment Job Alerts

Above is the happy path. The production checklist: The details below apply to Scheduled Shipment Job Alerts.

**Account & key**

**Scheduled Shipment Job Alerts:** Your key comes from the [Infrai console](https://infrai.cc) (Google/GitHub); one key, one bill, no SDK to install for any of it. Full account & top-up guide: https://docs.infrai.cc.

**Scheduled Shipment Job Alerts: Observability**
- **Scheduled Shipment Job Alerts:** Capture on the server (`POST /v1/errors/capture`); scrub PII before sending. Flags (`/v1/flags`), metrics (`/v1/metrics`), and logs (`/v1/logs`) are separate modules that share the same key.
