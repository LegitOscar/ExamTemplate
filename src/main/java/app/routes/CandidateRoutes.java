package app.routes;

import app.controllers.CandidateController;
import static io.javalin.apibuilder.ApiBuilder.*;
import app.security.enums.Role;

public class CandidateRoutes {

    private static final CandidateController controller = new CandidateController();

    public static void register() {
        path("candidates", () -> {

            // Allowed for USER + ADMIN
            get(controller::readAll, Role.USER, Role.ADMIN);
            get("{id}", controller::read, Role.USER, Role.ADMIN);
            get("top/popularity", controller::getTopByPopularity, Role.USER, Role.ADMIN);

            // ADMIN only routes
            post(controller::create, Role.ADMIN);
            put("{id}", controller::update, Role.ADMIN);
            delete("{id}", controller::delete, Role.ADMIN);
            put("{candidateId}/skills/{skillId}", controller::addSkill, Role.ADMIN);

            // This is likely admin/development-only
            get("populate", controller::populate, Role.ADMIN);
        });
    }
}
