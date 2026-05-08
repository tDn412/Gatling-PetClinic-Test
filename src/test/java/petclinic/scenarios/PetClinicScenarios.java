package petclinic.scenarios;

import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.FeederBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import petclinic.extensions.ExtensionHooks;
import petclinic.extensions.InfluxMetricsWriter;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class PetClinicScenarios {
    static {
        InfluxMetricsWriter.startIfEnabled();
    }

    // Feeder tim kiem
    public static FeederBuilder<String> searchFeeder = csv("search_data.csv").random();

    // Feeder de tao chu nuoi moi voi thong tin ngau nhien
    public static Iterator<Map<String, Object>> newOwnerFeeder =
        Stream.generate((Supplier<Map<String, Object>>) () -> {
            String suffix = UUID.randomUUID().toString().substring(0, 5);
            Map<String, Object> map = new HashMap<>();
            map.put("firstName", "John" + suffix);
            map.put("lastName", "Doe" + suffix);
            map.put("address", "123 Automation St");
            map.put("city", "Load City");
            map.put("telephone", "1234567890");
            map.put("petName", "Pet" + suffix);
            map.put("petBirthDate", "2022-01-15");
            map.put("petType", "dog");
            map.put("visitDate", "2026-05-07");
            map.put("visitDescription", "Routine performance test visit " + suffix);
            return map;
        }).iterator();

    // Kich ban 1: Xem danh sach bac si (co them Assertion)
    public static ChainBuilder viewVetsChain = group("Read - View Vets").on(
        exec(session -> {
            ExtensionHooks.emitBoth("Read - View Vets", "flow_start", "start view vets flow");
            return session;
        })
        .exec(
            http("Vao trang chu")
                .get("/")
                .check(status().is(200))
                .check(substring("Welcome"))
        )
        .pause(2, 5)
        .exec(
            http("Xem danh sach bac si")
                .get("/vets.html")
                .check(status().is(200))
                .check(substring("Veterinarians"))
        )
        .pause(1, 3)
        .exec(session -> {
            ExtensionHooks.emitBoth("Read - View Vets", "flow_end", "end view vets flow");
            return session;
        })
    );

    // Kich ban 2: Tim kiem chu nuoi
    public static ChainBuilder searchOwnerChain = group("Read - Search Owner").on(
        exec(session -> {
            ExtensionHooks.emitBoth("Read - Search Owner", "flow_start", "start search owner flow");
            return session;
        })
        .exec(
            http("Vao trang chu").get("/").check(status().is(200))
        )
        .pause(1, 3)
        .exec(
            http("Mo trang tim kiem")
                .get("/owners/find")
                .check(status().is(200))
                .check(substring("Find Owners"))
        )
        .pause(1, 2)
        .feed(searchFeeder)
        .exec(
            http("Tim kiem chu nuoi")
                .get("/owners?lastName=#{lastName}")
                .check(status().is(200))
                // Co the ve trang list hoac trang detail tuy vao lastName co trung hay khong
                .check(regex("Owners|Owner Information"))
        )
        .exec(session -> {
            ExtensionHooks.emitBoth("Read - Search Owner", "flow_end", "end search owner flow");
            return session;
        })
    );

    // Kich ban 3: Them owner, them pet, them visit va dung correlation de truyen id giua cac buoc
    public static ChainBuilder addOwnerPetVisitChain = group("Write - Add Owner Pet Visit").on(
        exec(session -> {
            ExtensionHooks.emitBoth("Write - Add Owner Pet Visit", "flow_start", "start write flow");
            return session;
        })
        .exec(
            http("Mo form them chu nuoi")
                .get("/owners/new")
                .check(status().is(200))
                .check(substring("Owner"))
        )
        .pause(2, 5)
        .feed(newOwnerFeeder)
        .exec(session -> {
            String payload = "owner:" + session.getString("firstName") + "|" + session.getString("lastName");
            String signature = ExtensionHooks.createSignature(payload);
            ExtensionHooks.emitBoth("Write - Add Owner Pet Visit", "hmac_generated", "owner form signature created");
            return session.set("hmacPayload", payload).set("hmacSignature", signature);
        })
        .exec(
            http("Submit form them chu nuoi")
                .post("/owners/new")
                .header("X-Signature", "#{hmacSignature}")
                .header("X-Signature-Payload", "#{hmacPayload}")
                .formParam("firstName", "#{firstName}")
                .formParam("lastName", "#{lastName}")
                .formParam("address", "#{address}")
                .formParam("city", "#{city}")
                .formParam("telephone", "#{telephone}")
                // Sau redirect, lay ownerId tu link edit tren trang chi tiet owner.
                .check(status().is(200))
                .check(substring("Owner Information"))
                .check(regex("href=\"(\\d+)/edit\"").saveAs("ownerId"))
        )
        .pause(1, 3)
        .exec(
            http("Mo form them thu cung")
                .get("/owners/#{ownerId}/pets/new")
                .check(status().is(200))
                .check(substring("New"))
                .check(substring("Pet"))
        )
        .pause(1, 2)
        .exec(session -> {
            String payload = "pet:" + session.getString("ownerId") + "|" + session.getString("petName");
            String signature = ExtensionHooks.createSignature(payload);
            return session.set("hmacPayload", payload).set("hmacSignature", signature);
        })
        .exec(
            http("Submit form them thu cung")
                .post("/owners/#{ownerId}/pets/new")
                .header("X-Signature", "#{hmacSignature}")
                .header("X-Signature-Payload", "#{hmacPayload}")
                .formParam("name", "#{petName}")
                .formParam("birthDate", "#{petBirthDate}")
                .formParam("type", "#{petType}")
                .check(status().is(200))
                .check(substring("#{petName}"))
                .check(regex("href=\"\\d+/pets/(\\d+)/visits/new\"").saveAs("petId"))
        )
        .pause(1, 3)
        .exec(
            http("Mo form them lan kham")
                .get("/owners/#{ownerId}/pets/#{petId}/visits/new")
                .check(status().is(200))
                .check(substring("New"))
                .check(substring("Visit"))
        )
        .pause(1, 2)
        .exec(session -> {
            String payload = "visit:" + session.getString("ownerId") + "|" + session.getString("petId") + "|" + session.getString("visitDate");
            String signature = ExtensionHooks.createSignature(payload);
            return session.set("hmacPayload", payload).set("hmacSignature", signature);
        })
        .exec(
            http("Submit form them lan kham")
                .post("/owners/#{ownerId}/pets/#{petId}/visits/new")
                .header("X-Signature", "#{hmacSignature}")
                .header("X-Signature-Payload", "#{hmacPayload}")
                .formParam("date", "#{visitDate}")
                .formParam("description", "#{visitDescription}")
                .formParam("petId", "#{petId}")
                .check(status().is(200))
                .check(substring("Owner Information"))
                .check(substring("#{visitDescription}"))
        )
        .exec(session -> {
            ExtensionHooks.emitBoth("Write - Add Owner Pet Visit", "flow_end", "end write flow");
            return session;
        })
    );

    // Kich ban 4: Case am de chung minh form validation van hoat dong duoi tai
    public static ChainBuilder invalidOwnerChain = group("Negative - Invalid Owner Form").on(
        exec(session -> {
            ExtensionHooks.emitBoth("Negative - Invalid Owner Form", "flow_start", "start negative flow");
            return session;
        })
        .exec(
            http("Mo form them chu nuoi de nhap loi")
                .get("/owners/new")
                .check(status().is(200))
                .check(substring("Owner"))
        )
        .pause(1, 2)
        .exec(session -> {
            String payload = "invalid-owner-form";
            String signature = ExtensionHooks.createSignature(payload);
            return session.set("hmacPayload", payload).set("hmacSignature", signature);
        })
        .exec(
            http("Submit form chu nuoi thieu du lieu")
                .post("/owners/new")
                .header("X-Signature", "#{hmacSignature}")
                .header("X-Signature-Payload", "#{hmacPayload}")
                .formParam("firstName", "")
                .formParam("lastName", "")
                .formParam("address", "")
                .formParam("city", "")
                .formParam("telephone", "abc")
                .check(status().is(200))
                .check(substring("has-error"))
        )
        .exec(session -> {
            ExtensionHooks.emitBoth("Negative - Invalid Owner Form", "flow_end", "end negative flow");
            return session;
        })
    );

    // Gop cac kich ban voi ty le thuc te (read-heavy nhung co write flow sau hon va case loi)
    public static ScenarioBuilder mainScn = scenario("PetClinic Test Scenario")
        .randomSwitch().on(
            percent(50.0).then(exec(viewVetsChain)),
            percent(25.0).then(exec(searchOwnerChain)),
            percent(20.0).then(exec(addOwnerPetVisitChain)),
            percent(5.0).then(exec(invalidOwnerChain))
        );
}
