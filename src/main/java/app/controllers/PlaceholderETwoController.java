package app.controllers;

import app.config.HibernateConfig;
import app.controllers.IController;
import app.daos.PlaceholderETwoDAO;
import app.dtos.PlaceholderETwoDTO;
import io.javalin.http.Context;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

/**
 * Controller for PlaceholderETwo.
 * Håndterer CRUD-operationer via HTTP-endpoints.
 */
public class PlaceholderETwoController implements IController<PlaceholderETwoDTO, Integer> {

    private final PlaceholderETwoDAO dao;

    public PlaceholderETwoController() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = PlaceholderETwoDAO.getInstance(emf);
    }

    @Override
    public void read(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class)
                .check(this::validatePrimaryKey, "Invalid ID").get();
        ctx.status(200).json(dao.read(id));
    }

    @Override
    public void readAll(Context ctx) {
        ctx.status(200).json(dao.readAll());
    }

    @Override
    public void create(Context ctx) {
        PlaceholderETwoDTO created = dao.create(validateEntity(ctx));
        ctx.status(201).json(created);
    }

    @Override
    public void update(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class)
                .check(this::validatePrimaryKey, "Invalid ID").get();
        ctx.status(200).json(dao.update(id, validateEntity(ctx)));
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
    public PlaceholderETwoDTO validateEntity(Context ctx) {
        // TODO: Tilpas valideringslogik til din entity
        return ctx.bodyValidator(PlaceholderETwoDTO.class)
                .check(p -> p.getName() != null && !p.getName().isEmpty(), "Name must be set")
                .get();
    }
}
