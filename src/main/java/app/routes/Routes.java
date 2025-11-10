package app.routes;

import static io.javalin.apibuilder.ApiBuilder.*;

public class Routes {

    public static void registerRoutes() {
        CandidateRoutes.register();
        SkillRoutes.register();
    }

    public static io.javalin.apibuilder.EndpointGroup getRoutes() {
        return Routes::registerRoutes;
    }
}
