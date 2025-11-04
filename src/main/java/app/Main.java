package app;

import app.config.HibernateConfig;
import app.routes.CandidateRoutes;
import app.routes.SkillRoutes;

import io.javalin.Javalin;
import static io.javalin.apibuilder.ApiBuilder.*;   // required for DSL (path, get, post, etc.)

public class Main {
    public static void main(String[] args) {
        // Initialize Hibernate
        HibernateConfig.getEntityManagerFactory();

        // Create the Javalin application
        Javalin app = Javalin.create(config -> {
            config.bundledPlugins.enableDevLogging();   // simple logging
            config.http.defaultContentType = "application/json";
        });

        // Register routes (Javalin 6 syntax)
        app.routes(() -> {           // ✅ router() alias was renamed back to routes() in 6.3.0 bundle
            path("api", () -> {
                CandidateRoutes.register();
                SkillRoutes.register();
            });
        });

        // Start the server
        app.start(7070);
        System.out.println("✅ Candidate Matcher API running on http://localhost:7070/api");
    }
}
