package app.controllers;

import app.config.HibernateConfig;
import app.daos.impl.SkillDAO;
import app.dtos.SkillDTO;
import app.entities.SkillCategory;
import app.exceptions.Message;
import app.services.SkillService;
import io.javalin.http.Context;
import io.javalin.validation.ValidationException;
import jakarta.persistence.EntityManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class SkillController implements IController<SkillDTO, Integer> {

    private final SkillDAO dao;
    private static final Logger logger = LoggerFactory.getLogger(SkillController.class);

    public SkillController(){
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = SkillDAO.getInstance(emf);
    }

    @Override
    public void read(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class)
                .check(this::validatePrimaryKey, "Invalid ID").get();

        SkillDTO dto = dao.find(id);

        dto = SkillService.getInstance().enrichSkills(List.of(dto)).get(0);

        ctx.status(200).json(dto);
    }

    @Override
    public void readAll(Context ctx) {
        String categoryParam = ctx.queryParam("category");

        List<SkillDTO> dtos;
        if (categoryParam != null) {
            SkillCategory category = SkillCategory.valueOf(categoryParam.toUpperCase());
            dtos = dao.findByCategory(category);
        } else {
            dtos = dao.findAll();
        }


        dtos = SkillService.getInstance().enrichSkills(dtos);

        ctx.status(200).json(dtos);
    }
    @Override
    public void create(Context ctx) {
        try {
            SkillDTO body = validateEntity(ctx);
            SkillDTO created = dao.create(body);
            ctx.status(201).json(created);

        } catch (ValidationException e) {
            logger.warn("Validation failed: {}", e.getMessage());
            ctx.status(400).json(new Message(400, e.getMessage()));

        } catch (Exception e) {
            logger.error("Unexpected error in create()", e);
            ctx.status(500).json(new Message(500, "Internal server error"));
        }
    }

    @Override
    public void update(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class)
                .check(this::validatePrimaryKey, "Invalid ID").get();

        SkillDTO updated = dao.update(id, validateEntity(ctx));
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
    public SkillDTO validateEntity(Context ctx) {
        return ctx.bodyValidator(SkillDTO.class)
                .check(s -> s.getName() != null && !s.getName().isEmpty(), "Name is required")
                .check(s -> s.getCategory() != null, "Category is required")
                .get();
    }
}



