package app.controllers;

import app.exceptions.ApiException;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExceptionController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExceptionController.class);

    public void apiExceptionHandler(ApiException e, Context ctx) {
        LOGGER.error("API Exception: {}", e.getMessage());
        ctx.status(e.getStatusCode());
        ctx.json(new app.exceptions.Message(e.getStatusCode(), e.getMessage()));
    }

    public void exceptionHandler(Exception e, Context ctx) {
        LOGGER.error("Unhandled Exception: {}", e.getMessage());
        ctx.status(500);
        ctx.json(new app.exceptions.Message(500, e.getMessage()));
    }
}
