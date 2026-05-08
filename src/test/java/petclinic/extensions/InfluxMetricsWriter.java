package petclinic.extensions;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class InfluxMetricsWriter {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final ScheduledExecutorService FLUSHER = Executors.newSingleThreadScheduledExecutor();
    private static final StringBuilder BUFFER = new StringBuilder();
    private static final AtomicBoolean STARTED = new AtomicBoolean(false);

    private InfluxMetricsWriter() {
    }

    public static void startIfEnabled() {
        if (!ExtensionConfig.INFLUX_ENABLED) {
            return;
        }
        if (STARTED.compareAndSet(false, true)) {
            FLUSHER.scheduleAtFixedRate(InfluxMetricsWriter::flushSafe, 1, 1, TimeUnit.SECONDS);
        }
    }

    public static void recordEvent(String scenario, String eventType, String detail) {
        if (!ExtensionConfig.INFLUX_ENABLED) {
            return;
        }
        startIfEnabled();
        long nowNanos = System.currentTimeMillis() * 1_000_000L;
        String line = "gatling_ext"
            + ",scenario=" + sanitizeTag(scenario)
            + ",eventType=" + sanitizeTag(eventType)
            + " detail=\"" + sanitizeField(detail) + "\",value=1i"
            + " " + nowNanos;
        synchronized (BUFFER) {
            BUFFER.append(line).append('\n');
        }
    }

    private static void flushSafe() {
        try {
            flush();
        } catch (Exception ignored) {
            // Never fail load test because metrics backend is unavailable.
        }
    }

    private static void flush() {
        String payload;
        synchronized (BUFFER) {
            if (BUFFER.length() == 0) {
                return;
            }
            payload = BUFFER.toString();
            BUFFER.setLength(0);
        }
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
            .uri(URI.create(ExtensionConfig.INFLUX_URL))
            .timeout(java.time.Duration.ofSeconds(2))
            .POST(HttpRequest.BodyPublishers.ofString(payload));

        if (!ExtensionConfig.INFLUX_TOKEN.isBlank()) {
            requestBuilder.header("Authorization", "Token " + ExtensionConfig.INFLUX_TOKEN);
        }
        requestBuilder.header("Content-Type", "text/plain; charset=utf-8");

        CLIENT.sendAsync(requestBuilder.build(), HttpResponse.BodyHandlers.discarding());
    }

    private static String sanitizeTag(String value) {
        return value.replace(" ", "\\ ").replace(",", "\\,").replace("=", "\\=");
    }

    private static String sanitizeField(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
