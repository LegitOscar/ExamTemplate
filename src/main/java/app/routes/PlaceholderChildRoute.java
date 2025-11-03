package app.routes;

import app.controllers.PlaceholderChildController;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

/**
 * Routes for PlaceholderChildEntity (child) entiteten.
 * Indeholder CRUD endpoints. Parent-id kan bruges i create endpoint.
 */
public class PlaceholderChildRoute {

    private final PlaceholderChildController controller = new PlaceholderChildController();

    protected EndpointGroup getRoutes() {
        return () -> {
            post("/parent/{id}", controller::create); // Opret child til parent med id
            get("/", controller::readAll);             // Læs alle children
            get("/{id}", controller::read);            // Læs én child
            put("/{id}", controller::update);          // Opdater én child
            delete("/{id}", controller::delete);       // Slet én child
        };
    }
}

/*

EndpointGroup: Samler endpoints under en fælles basepath.

Parent vs Child: Child-route indeholder parent-id i POST-endpoint, så controller kan forbinde child til parent.

Populate: Kun i parent-route, fylder databasen med testdata.

Controller: Routes kalder controller-metoder (create, read, update, delete) som i sidste ende kommunikerer med DAO og database.

Adgangskontrol: Kan tilføjes via middleware (fx Role.USER), hvis ønsket.

 */