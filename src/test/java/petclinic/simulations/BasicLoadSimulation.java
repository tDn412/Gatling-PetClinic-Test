package petclinic.simulations;

import io.gatling.javaapi.core.Simulation;
import petclinic.config.HttpConfig;
import petclinic.scenarios.PetClinicScenarios;

import static io.gatling.javaapi.core.CoreDsl.*;

public class BasicLoadSimulation extends Simulation {

    public BasicLoadSimulation() {
        // Bai test tai co ban (Normal Load)
        setUp(
            PetClinicScenarios.mainScn.injectOpen(
                // Tao tong cong 100 virtual users trong vong 30 giay dau de lam nong he thong
                rampUsers(100).during(30),
                
                // Sau do giu toc do 100 virtual users moi moi giay trong 1 phut
                constantUsersPerSec(100).during(60)
            )
        ).protocols(HttpConfig.httpProtocol)
        .assertions(
            global().responseTime().percentile3().lt(500), // 95% request phai duoi 500ms
            global().successfulRequests().percent().gt(99.0) // 99% request phai thanh cong
        );
    }
}
