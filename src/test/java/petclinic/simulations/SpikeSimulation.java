package petclinic.simulations;

import io.gatling.javaapi.core.Simulation;
import petclinic.config.HttpConfig;
import petclinic.scenarios.PetClinicScenarios;

import static io.gatling.javaapi.core.CoreDsl.*;

public class SpikeSimulation extends Simulation {

    public SpikeSimulation() {
        // Bai test tai dot bien (Spike) - giong kieu den gio flash sale
        setUp(
            PetClinicScenarios.mainScn.injectOpen(
                // Nhoi cung luc 300 user vao luon 1 phat
                atOnceUsers(300)
            )
        ).protocols(HttpConfig.httpProtocol)
        .assertions(
            global().responseTime().percentile3().lt(800), // Voi spike, chap nhan do tre cao hon mot chut
            global().successfulRequests().percent().gt(95.0) // Voi spike, chap nhan fail rate 5%
        );
    }
}
