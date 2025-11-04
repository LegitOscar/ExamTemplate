package app.routes;

import app.security.controllers.AuthController;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

public class AuthRoutes {
    private static final AuthController controller = new AuthController();

    public static EndpointGroup register() {
        return () -> {
            path("auth", () -> {
                post("/register", controller::register);
                post("/login", controller::login);
            });
        };
    }
}

