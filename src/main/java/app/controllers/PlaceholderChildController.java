package app.controllers;

import app.config.HibernateConfig;
import app.controllers.IController;
import app.daos.PlaceholderChildDAO;
import app.dtos.PlaceholderChildDTO;
import io.javalin.http.Context;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

/**
 * Controller for PlaceholderChildEntity.
 * Håndterer CRUD-operationer for child-elementer.
 */
public class PlaceholderChildController implements IController<PlaceholderChildDTO, Integer> {

    private final PlaceholderChildDAO dao;

    public PlaceholderChildController() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = PlaceholderChildDAO.getInstance(emf);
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
        PlaceholderChildDTO dto = dao.create(validateEntity(ctx));
        ctx.status(201).json(dto);
    }

    @Override
    public void update(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class)
                .check(this::validatePrimaryKey, "Invalid ID").get();
        PlaceholderChildDTO dto = dao.update(id, validateEntity(ctx));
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
    public PlaceholderChildDTO validateEntity(Context ctx) {
        // TODO: Ret regler efter behov
        return ctx.bodyValidator(PlaceholderChildDTO.class)
                .check(c -> c.getName() != null && c.getName().isEmpty(), "Name must be valid")
                .get();
    }
}
