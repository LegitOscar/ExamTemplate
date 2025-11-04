package app.controllers;

import app.daos.SkillDAO;
import app.dto.SkillDTO;
import app.entities.Skill;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

import java.util.List;
import java.util.stream.Collectors;

public class SkillController {

    private final SkillDAO skillDAO = new SkillDAO();

    public void getAll(Context ctx) {
        List<SkillDTO> skills = skillDAO.findAll().stream()
                .map(SkillDTO::new)
                .collect(Collectors.toList());
        ctx.json(skills);
    }

    public void getById(Context ctx) {
        Long id = Long.parseLong(ctx.pathParam("id"));
        skillDAO.findById(id)
                .map(SkillDTO::new)
                .ifPresentOrElse(
                        dto -> ctx.json(dto),
                        () -> ctx.status(HttpStatus.NOT_FOUND).json("Skill not found")
                );
    }

    public void create(Context ctx) {
        SkillDTO dto = ctx.bodyAsClass(SkillDTO.class);
        if (dto.getName() == null) {
            ctx.status(HttpStatus.BAD_REQUEST).json("Skill name is required");
            return;
        }
        Skill created = skillDAO.create(dto.toEntity());
        ctx.status(HttpStatus.CREATED).json(new SkillDTO(created));
    }

    public void update(Context ctx) {
        Long id = Long.parseLong(ctx.pathParam("id"));
        SkillDTO dto = ctx.bodyAsClass(SkillDTO.class);

        Skill existing = skillDAO.findById(id).orElse(null);
        if (existing == null) {
            ctx.status(HttpStatus.NOT_FOUND).json("Skill not found");
            return;
        }

        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        existing.setAverageSalary(dto.getAverageSalary());
        existing.setMarketDemandIndex(dto.getMarketDemandIndex());

        Skill updated = skillDAO.update(existing);
        ctx.json(new SkillDTO(updated));
    }

    public void delete(Context ctx) {
        Long id = Long.parseLong(ctx.pathParam("id"));
        skillDAO.delete(id);
        ctx.status(HttpStatus.NO_CONTENT);
    }
}

