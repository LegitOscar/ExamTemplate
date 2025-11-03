package app.controllers;

import app.config.HibernateConfig;
import app.config.Populate;
import app.controllers.IController;
import app.daos.PlaceholderEOneDAO;
import app.dtos.PlaceholderEOneDTO;
import app.exceptions.Message;
import io.javalin.http.Context;
import io.javalin.validation.ValidationException;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Controller for at håndtere CRUD-operationer for PlaceholderEOne entiteten.
 * Denne klasse fungerer som et API-lag mellem klienten og DAO'en.
 * Bruger Javalin Context til at håndtere HTTP-requests og responses.
 */
public class PlaceholderEOneController implements IController<PlaceholderEOneDTO, Integer> {

    private final PlaceholderEOneDAO dao;
    private static final Logger logger = LoggerFactory.getLogger(PlaceholderEOneController.class);

    public PlaceholderEOneController() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = PlaceholderEOneDAO.getInstance(emf);
    }

    @Override
    public void read(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class)
                .check(this::validatePrimaryKey, "Invalid ID").get();
        PlaceholderEOneDTO dto = dao.read(id);
        ctx.status(200).json(dto);
    }

    @Override
    public void readAll(Context ctx) {
        List<PlaceholderEOneDTO> dtos = dao.readAll();
        ctx.status(200).json(dtos);
    }

    // Med eksempel på Exceptin handling i Logger
    @Override
    public void create(Context ctx) {
        try {
        PlaceholderEOneDTO body = validateEntity(ctx);
        PlaceholderEOneDTO created = dao.create(body);
        ctx.status(201).json(created);
        } catch (ValidationException e) {
            logger.warn("Validation failed for input: {}", e.getMessage());
            ctx.status(400).json(new Message(400, e.getMessage()));
        } catch (EntityNotFoundException e) {
            logger.warn("Entity not found: {}", e.getMessage());
            ctx.status(404).json(new Message(404, e.getMessage()));
        } catch (Exception e) {
            logger.error("Unexpected error in create()", e);
            ctx.status(500).json(new Message(500, "Internal server error"));
        }
    }

    @Override
    public void update(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class)
                .check(this::validatePrimaryKey, "Invalid ID").get();
        PlaceholderEOneDTO updated = dao.update(id, validateEntity(ctx));
        ctx.status(200).json(updated);
    }

    @Override
    public void delete(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class)
                .check(this::validatePrimaryKey, "Invalid ID").get();
        dao.delete(id);
        ctx.status(204);
    }

    @Override
    public boolean validatePrimaryKey(Integer id) {
        return dao.validatePrimaryKey(id);
    }

    @Override
    public PlaceholderEOneDTO validateEntity(Context ctx) {
        // TODO: Ret regler hvis nødvendigt
        return ctx.bodyValidator(PlaceholderEOneDTO.class)
                .check(p -> p.getName() != null && !p.getName().isEmpty(), "Name must be set")
                .check(p -> p.getAddress() != null && !p.getAddress().isEmpty(), "Address must be set")
                .check(p -> p.getType() != null, "Type must be set")
                .get();
    }

    /** Bruges til at fylde testdata i databasen (kun til udvikling). */
    public void populate(Context ctx) {
        try {
            Populate.populateDatabase(); // kalder den centrale statiske metode
            ctx.status(200).result("Database populated successfully!");
            logger.info("Database populated successfully via populate endpoint.");
        } catch (Exception e) {
            logger.error("Error populating database", e);
            ctx.status(500).json(new Message(500, "Failed to populate database"));
        }
    }
}
