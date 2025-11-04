package app.routes;

import app.controllers.CandidateController;
import io.javalin.apibuilder.ApiBuilder;

public class CandidateRoutes {
    private static final CandidateController controller = new CandidateController();

    public static void register() {
        ApiBuilder.path("candidates", () -> {
            ApiBuilder.get(controller::getAll);
            ApiBuilder.post(controller::create);
            ApiBuilder.get(":id", controller::getById);
            ApiBuilder.put(":id", controller::update);
            ApiBuilder.delete(":id", controller::delete);
        });
    }
}

