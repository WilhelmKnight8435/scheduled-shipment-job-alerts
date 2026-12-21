package logistics;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class InfraiErrorsClient implements ErrorReporter {
    // The errors.capture capability is the only remote boundary in this example.
    private final HttpClient http;
    private final String apiKey;

    public InfraiErrorsClient(String apiKey) {
        this.http = HttpClient.newHttpClient();
        this.apiKey = apiKey;
    }

    public void capture(String title, String message, String fingerprint, String exception)
            throws IOException, InterruptedException {
        String payload = "{\"title\":\"" + json(title) + "\",\"message\":\"" + json(message)
                + "\",\"level\":\"error\",\"fingerprint\":[\"" + json(fingerprint)
                + "\"],\"exception\":\"" + json(exception) + "\"}";
        for (int attempt = 0; attempt < 3; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.infrai.cc/v1/errors/capture"))
                    .timeout(Duration.ofSeconds(20))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .header("Idempotency-Key", fingerprint)
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (!envelope.contains("\"ok\":true")) {
                throw new IOException("Infrai rejected capture: " + envelope);
            }
            if (response.statusCode() < 400) return;
            if (response.statusCode() != 429) throw new IOException("Capture HTTP status " + response.statusCode());
            Thread.sleep((long) Math.pow(2, attempt) * 250L);
        }
        throw new IOException("Capture retry budget exhausted");
    }

    private static String json(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
