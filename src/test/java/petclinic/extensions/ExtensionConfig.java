package petclinic.extensions;

public final class ExtensionConfig {
    public static final boolean KAFKA_ENABLED = Boolean.parseBoolean(System.getProperty("ext.kafka.enabled", "false"));
    public static final String KAFKA_BOOTSTRAP = System.getProperty("ext.kafka.bootstrap", "localhost:9092");
    public static final String KAFKA_TOPIC = System.getProperty("ext.kafka.topic", "petclinic-load-events");

    public static final boolean INFLUX_ENABLED = Boolean.parseBoolean(System.getProperty("ext.influx.enabled", "false"));
    public static final String INFLUX_URL = System.getProperty("ext.influx.url", "http://localhost:8086/api/v2/write?org=demo&bucket=gatling&precision=ns");
    public static final String INFLUX_TOKEN = System.getProperty("ext.influx.token", "");

    public static final boolean HMAC_ENABLED = Boolean.parseBoolean(System.getProperty("ext.hmac.enabled", "true"));
    public static final String HMAC_SECRET = System.getProperty("ext.hmac.secret", "demo-secret-key");

    private ExtensionConfig() {
    }
}
