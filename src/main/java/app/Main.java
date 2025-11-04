package app;

import app.config.HibernateConfig;
import app.config.Populator;
import app.exceptions.ApiException;
import app.routes.AuthRoutes;
import app.routes.CandidateRoutes;
import app.routes.SkillRoutes;
import app.utils.Utils;
import io.javalin.Javalin;
import io.javalin.apibuilder.ApiBuilder;
import io.javalin.http.Context;
import io.javalin.json.JavalinJackson;
import io.javalin.validation.ValidationException;
import jakarta.persistence.EntityManagerFactory;

public class Main {

    public static void main(String[] args) {
        Populator.populate();
        new Main().startServer(7070);
    }

    private void startServer(int port) {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        Utils utils = new Utils();

        Javalin app = Javalin.create(config -> {
            config.plugins.enableCors(cors -> cors.add(it -> it.anyHost()));
            config.jsonMapper(new JavalinJackson(utils.getObjectMapper()));
        });

        // exception handling
        app.exception(ApiException.class, (e, ctx) -> handleApiException(ctx, e));
        app.exception(ValidationException.class, (e, ctx) -> ctx.status(400).json(e.getErrors()));
        app.exception(Exception.class, (e, ctx) -> {
            e.printStackTrace();
            ctx.status(500).json("{\"message\": \"Internal server error\"}");
        });

        // routes
        app.routes(() -> {
            ApiBuilder.path("api", () -> {
                CandidateRoutes.register();
                SkillRoutes.register();
            });
            ApiBuilder.path("", AuthRoutes.register());
        });

        app.start(port);
        System.out.println(" Server running on http://localhost:" + port);
    }

    private void handleApiException(Context ctx, ApiException e) {
        ctx.status(e.getStatusCode());
        ctx.json(Utils.convertToJsonMessage(ctx, "error", e.getMessage()));
    }
}
