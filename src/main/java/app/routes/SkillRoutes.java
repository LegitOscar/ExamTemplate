package app.routes;

import app.controllers.SkillController;
import static io.javalin.apibuilder.ApiBuilder.*;
import app.security.enums.Role;

public class SkillRoutes {

    private static final SkillController controller = new SkillController();

    public static void register() {
        path("skills", () -> {

            // USER + ADMIN can view
            get(controller::readAll, Role.USER, Role.ADMIN);
            get("{id}", controller::read, Role.USER, Role.ADMIN);

            // ADMIN only can modify data
            post(controller::create, Role.ADMIN);
            put("{id}", controller::update, Role.ADMIN);
            delete("{id}", controller::delete, Role.ADMIN);
        });
    }
}
