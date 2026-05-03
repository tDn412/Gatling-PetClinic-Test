package petclinic.scenarios;

import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.FeederBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class PetClinicScenarios {

    // Doc data search tu file csv. Dung random de no lay ngau nhien cho giong that nhat
    public static FeederBuilder<String> searchFeeder = csv("search_data.csv").random();

    // Kich ban 1: User chi vao xem danh sach bac si
    public static ChainBuilder viewVetsChain = exec(
        http("Vao trang chu").get("/")
    )
    .pause(2, 5) // Dung lai doc trang khoang 2 den 5 giay
    .exec(
        http("Xem danh sach bac si").get("/vets.html")
    )
    .pause(1, 3);

    // Kich ban 2: User vao tim kiem thong tin chu nuoi
    public static ChainBuilder searchOwnerChain = exec(
        http("Vao trang chu").get("/")
    )
    .pause(1, 3)
    .exec(
        http("Mo trang tim kiem").get("/owners/find")
    )
    .pause(1, 2)
    .feed(searchFeeder) // Nap cai lastName tu file csv vao
    .exec(
        // Truyen bien lastName vao URL 
        http("Tim kiem chu nuoi").get("/owners?lastName=#{lastName}")
    );

    // Gop 2 kich ban lai thanh 1 de chay chung cho tien. 
    // Cho 70% luot test vao xem bac si, 30% vao search cho no giong thuc te
    public static ScenarioBuilder mainScn = scenario("PetClinic Test Scenario")
        .randomSwitch().on(
            percent(70.0).then(exec(viewVetsChain)),
            percent(30.0).then(exec(searchOwnerChain))
        );
}
