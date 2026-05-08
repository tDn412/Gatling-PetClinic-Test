package petclinic.simulations;

import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.core.ScenarioBuilder;
import petclinic.config.HttpConfig;
import petclinic.scenarios.PetClinicScenarios;

import static io.gatling.javaapi.core.CoreDsl.*;

public class SmokeSimulation extends Simulation {

    public SmokeSimulation() {
        ScenarioBuilder smokeScn = scenario("PetClinic Smoke Scenario")
            .exec(PetClinicScenarios.viewVetsChain)
            .exec(PetClinicScenarios.searchOwnerChain)
            .exec(PetClinicScenarios.addOwnerPetVisitChain)
            .exec(PetClinicScenarios.invalidOwnerChain);

        // Bai test nho de kiem tra nhanh tat ca flow va correlation truoc khi chay tai nang
        setUp(
            smokeScn.injectOpen(
                atOnceUsers(1)
            )
        ).protocols(HttpConfig.httpProtocol)
        .assertions(
            global().failedRequests().count().is(0L)
        );
    }
}
