package app.routes;

import app.controllers.PlaceholderEOneController;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

/**
 * Routes for PlaceholderEOne (parent) entiteten.
 * Indeholder CRUD endpoints og en populate-endpoint.
 */
public class PlaceholderERoute {

    private final PlaceholderEOneController controller = new PlaceholderEOneController();

    protected EndpointGroup getRoutes() {
        return () -> {
            get("/populate", controller::populate); // Kun til udvikling/test
            post("/", controller::create);          // Opret ny parent
            get("/", controller::readAll);          // Læs alle parent
            get("/{id}", controller::read);         // Læs én parent
            put("/{id}", controller::update);       // Opdater én parent
            delete("/{id}", controller::delete);    // Slet én parent
        };
    }
}
