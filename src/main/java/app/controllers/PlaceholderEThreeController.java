package app.controllers;

import app.config.HibernateConfig;
import app.controllers.IController;
import app.daos.PlaceholderEThreeDAO;
import app.dtos.PlaceholderEThreeDTO;
import io.javalin.http.Context;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

/**
 * Controller til PlaceholderEThree entiteten.
 * Bruges til CRUD-operationer og validering af input.
 */
public class PlaceholderEThreeController implements IController<PlaceholderEThreeDTO, Integer> {

    private final PlaceholderEThreeDAO dao;

    public PlaceholderEThreeController() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = PlaceholderEThreeDAO.getInstance(emf);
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
        PlaceholderEThreeDTO dto = dao.create(validateEntity(ctx));
        ctx.status(201).json(dto);
    }

    @Override
    public void update(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class)
                .check(this::validatePrimaryKey, "Invalid ID").get();
        PlaceholderEThreeDTO dto = dao.update(id, validateEntity(ctx));
        ctx.status(200).json(dto);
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
    public PlaceholderEThreeDTO validateEntity(Context ctx) {
        // TODO: Tilpas regler
        return ctx.bodyValidator(PlaceholderEThreeDTO.class)
                .check(p -> p.getName() != null && !p.getName().isEmpty(), "Name must be set")
                .get();
    }
}
