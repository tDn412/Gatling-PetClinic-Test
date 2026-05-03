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
                // Tang dan len 100 user trong vong 30 giay dau
                rampUsers(100).during(30),
                
                // Sau do giu nguyen muc 100 user/giay chay lien tuc trong 1 phut
                constantUsersPerSec(100).during(60)
            )
        ).protocols(HttpConfig.httpProtocol);
    }
}
