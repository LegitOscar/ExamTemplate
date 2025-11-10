package app.controllers;


import app.config.HibernateConfig;
import app.config.Populator;
import app.daos.impl.CandidateDAO;
import app.dtos.CandidateDTO;
import app.dtos.SkillDTO;
import app.entities.SkillCategory;
import app.exceptions.Message;
import app.services.CandidateService;
import app.services.SkillService;
import io.javalin.http.Context;
import io.javalin.validation.ValidationException;
import jakarta.persistence.EntityManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CandidateController implements IController<CandidateDTO, Integer> {

    private final CandidateDAO dao;
    private static final Logger logger = LoggerFactory.getLogger(CandidateController.class);
    private final SkillService skillService = SkillService.getInstance();

    public CandidateController() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = CandidateDAO.getInstance(emf);
    }

    @Override
    public void read(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class)
                .check(this::validatePrimaryKey, "Invalid ID").get();

        CandidateDTO dto = dao.find(id);

        // ✅ Enrich skill data
        if (dto.getSkills() != null && !dto.getSkills().isEmpty()) {
            var enriched = skillService.enrichSkills(dto.getSkills().stream().toList());
            dto.setSkills(new HashSet<>(enriched));
        }

        ctx.status(200).json(dto);
    }



    @Override
    public void readAll(Context ctx) {
        String categoryParam = ctx.queryParam("category");

        List<CandidateDTO> dtos;

        if (categoryParam != null) {
            try {
                SkillCategory category = SkillCategory.valueOf(categoryParam.toUpperCase());
                dtos = dao.findBySkillCategory(category);
            } catch (IllegalArgumentException e) {
                ctx.status(400).json(new Message(400, "Invalid category: " + categoryParam));
                return;
            }
        } else {
            dtos = dao.findAll();
        }

        // ✅ Enrich correctly: Set → List → Enrich → Set
        dtos.forEach(candidate -> {
            List<SkillDTO> enriched = SkillService.getInstance().enrichSkills(
                    candidate.getSkills().stream().toList()
            );
            candidate.setSkills(new java.util.HashSet<>(enriched));
        });

        ctx.status(200).json(dtos);
    }




    @Override
    public void create(Context ctx) {
        try {
            CandidateDTO body = validateEntity(ctx);
            CandidateDTO created = dao.create(body);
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

        CandidateDTO updated = dao.update(id, validateEntity(ctx));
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
    public CandidateDTO validateEntity(Context ctx) {
        return ctx.bodyValidator(CandidateDTO.class)
                .check(p -> p.getName() != null && !p.getName().isEmpty(), "Name must be set")
                .check(p -> p.getEmail() != null && !p.getEmail().isEmpty(), "Email must be set")
                .check(p -> p.getPhone() > 0, "Phone must be positive")
                .get();
    }

    public void populate(Context ctx) {
        Populator.populate();
        ctx.status(200).json(Map.of("message", "Database populated successfully"));
    }



    public void addSkill(Context ctx) {
        int candidateId = ctx.pathParamAsClass("candidateId", Integer.class)
                .check(this::validatePrimaryKey, "Invalid candidate ID").get();

        int skillId = ctx.pathParamAsClass("skillId", Integer.class)
                .check(id -> id > 0, "Invalid skill ID").get();

        CandidateDTO updated = dao.addSkillToCandidate(candidateId, skillId);
        ctx.status(200).json(updated);
    }

    public void getTopByPopularity(Context ctx) {
        CandidateDTO dto = CandidateService.getInstance(dao).getTopByPopularity();
        if (dto == null) {
            ctx.status(404).json(new Message(404, "No candidates found"));
        } else {
            ctx.status(200).json(dto);
        }
    }


}

