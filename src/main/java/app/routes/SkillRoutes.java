package app.routes;

import app.controllers.SkillController;
import io.javalin.apibuilder.ApiBuilder;

public class SkillRoutes {
    private static final SkillController controller = new SkillController();

    public static void register() {
        ApiBuilder.path("skills", () -> {
            ApiBuilder.get(controller::getAll);
            ApiBuilder.post(controller::create);
            ApiBuilder.get(":id", controller::getById);
            ApiBuilder.put(":id", controller::update);
            ApiBuilder.delete(":id", controller::delete);
        });
    }
}

