package petclinic.extensions;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;

import java.time.Instant;
import java.util.Properties;
import java.util.concurrent.Future;

public final class KafkaEventPublisher {
    private static volatile KafkaProducer<String, String> producer;

    private KafkaEventPublisher() {
    }

    private static KafkaProducer<String, String> getOrCreateProducer() {
        if (producer == null) {
            synchronized (KafkaEventPublisher.class) {
                if (producer == null) {
                    Properties props = new Properties();
                    props.put("bootstrap.servers", ExtensionConfig.KAFKA_BOOTSTRAP);
                    props.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
                    props.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");
                    props.put("acks", "1");
                    props.put("linger.ms", "5");
                    producer = new KafkaProducer<>(props);
                }
            }
        }
        return producer;
    }

    public static void publish(String eventType, String payload) {
        if (!ExtensionConfig.KAFKA_ENABLED) {
            return;
        }
        try {
            String key = eventType + "-" + Instant.now().toEpochMilli();
            ProducerRecord<String, String> record = new ProducerRecord<>(ExtensionConfig.KAFKA_TOPIC, key, payload);
            Future<RecordMetadata> future = getOrCreateProducer().send(record);
            future.get();
        } catch (Exception ignored) {
            // Keep load generation resilient even when broker is unavailable.
        }
    }

    public static String buildJsonEvent(String eventType, String scenario, String detail) {
        return "{"
            + "\"eventType\":\"" + escapeJson(eventType) + "\","
            + "\"scenario\":\"" + escapeJson(scenario) + "\","
            + "\"detail\":\"" + escapeJson(detail) + "\","
            + "\"ts\":\"" + Instant.now().toString() + "\""
            + "}";
    }

    private static String escapeJson(String value) {
        return value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }
}
