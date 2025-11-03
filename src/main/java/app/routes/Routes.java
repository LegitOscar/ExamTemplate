package app.routes;

import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

/**
 * Routes-klasse der samler alle endpoints for applikationen.
 * Definerer basepaths og forbinder dem til de enkelte route-klasser.
 */
public class Routes {

    // Parent-route (fx PlaceholderEOne)
    private final PlaceholderERoute parentRoute = new PlaceholderERoute();

    // Child-route (fx PlaceholderChildEntity)
    private final PlaceholderChildRoute childRoute = new PlaceholderChildRoute();

    /**
     * Returnerer hele EndpointGroup for Javalin
     */
    public EndpointGroup getRoutes() {
        return () -> {
            path("/parents", parentRoute.getRoutes()); // fx /parents → CRUD for PlaceholderEOne
            path("/children", childRoute.getRoutes()); // fx /children → CRUD for PlaceholderChildEntity
        };
    }
}
