package app.routes;

import app.controllers.CandidateController;
import io.javalin.apibuilder.ApiBuilder;

public class CandidateRoutes {
    private static final CandidateController controller = new CandidateController();

    public static void register() {
        ApiBuilder.path("candidates", () -> {
            ApiBuilder.get(controller::getAll);
            ApiBuilder.post(controller::create);
            ApiBuilder.get("{id}", controller::getById);     // ✅ updated
            ApiBuilder.put("{id}", controller::update);       // ✅ updated
            ApiBuilder.delete("{id}", controller::delete);    // ✅ updated
        });
    }
}
