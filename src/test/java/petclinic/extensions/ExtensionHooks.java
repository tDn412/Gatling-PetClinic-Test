package petclinic.extensions;

public final class ExtensionHooks {
    private ExtensionHooks() {
    }

    public static String createSignature(String payload) {
        if (!ExtensionConfig.HMAC_ENABLED) {
            return "";
        }
        return HmacSigner.signSha256Base64(payload, ExtensionConfig.HMAC_SECRET);
    }

    public static void emitKafkaEvent(String scenario, String eventType, String detail) {
        String payload = KafkaEventPublisher.buildJsonEvent(eventType, scenario, detail);
        KafkaEventPublisher.publish(eventType, payload);
    }

    public static void emitInfluxEvent(String scenario, String eventType, String detail) {
        InfluxMetricsWriter.recordEvent(scenario, eventType, detail);
    }

    public static void emitBoth(String scenario, String eventType, String detail) {
        emitKafkaEvent(scenario, eventType, detail);
        emitInfluxEvent(scenario, eventType, detail);
    }
}
