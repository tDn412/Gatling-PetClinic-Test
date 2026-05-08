package petclinic.simulations;

import io.gatling.javaapi.core.Simulation;
import petclinic.config.HttpConfig;
import petclinic.scenarios.PetClinicScenarios;

import static io.gatling.javaapi.core.CoreDsl.*;

public class StressSimulation extends Simulation {

    public StressSimulation() {
        // Bai test xem he thong chiu dung den dau (Stress Test)
        setUp(
            PetClinicScenarios.mainScn.injectOpen(
                // Tang toc do arrival rate theo tung bac
                // Bat dau tu 10 users/s, sau do cu tang them 20 users/s
                // Giu o moi bac 10 giay roi chuyen bac mat 5 giay, lam 5 lan tat ca
                incrementUsersPerSec(20.0)
                    .times(5)
                    .eachLevelLasting(10)
                    .separatedByRampsLasting(5)
                    .startingFrom(10.0)
            )
        ).protocols(HttpConfig.httpProtocol)
        .assertions(
            global().responseTime().percentile3().lt(1000), // Stress test chi can dam bao he thong khong chet < 1s
            global().successfulRequests().percent().gt(90.0) // Stress test de tim botttleneck, yeu cau 90% thoi
        );
    }
}
