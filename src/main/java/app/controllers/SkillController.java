package app.controllers;

import app.daos.SkillDAO;
import app.dtos.SkillDTO;
import app.entities.Skill;
import app.exceptions.ApiException;
import app.exceptions.EntityNotFoundException;
import io.javalin.http.Context;

import java.util.List;
import java.util.stream.Collectors;

public class SkillController {

    private final SkillDAO skillDAO = new SkillDAO();

    public void getAll(Context ctx) {
        List<SkillDTO> skills = skillDAO.findAll()
                .stream()
                .map(SkillDTO::new)
                .collect(Collectors.toList());
        ctx.json(skills);
    }

    public void getById(Context ctx) throws EntityNotFoundException, ApiException {
        Long id = parseId(ctx);
        Skill skill = skillDAO.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Skill with ID " + id + " not found"));
        ctx.json(new SkillDTO(skill));
    }

    public void create(Context ctx) throws ApiException {
        SkillDTO dto = ctx.bodyAsClass(SkillDTO.class);
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new ApiException(400, "Skill name is required");
        }

        Skill skill = dto.toEntity();
        Skill created = skillDAO.create(skill);
        ctx.status(201).json(new SkillDTO(created));
    }

    public void update(Context ctx) throws EntityNotFoundException, ApiException {
        Long id = parseId(ctx);
        SkillDTO dto = ctx.bodyAsClass(SkillDTO.class);

        Skill existing = skillDAO.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Skill with ID " + id + " not found"));

        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new ApiException(400, "Skill name is required");
        }

        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        existing.setAverageSalary(dto.getAverageSalary());
        existing.setMarketDemandIndex(dto.getMarketDemandIndex());

        Skill updated = skillDAO.update(existing);
        ctx.json(new SkillDTO(updated));
    }

    public void delete(Context ctx) throws EntityNotFoundException, ApiException {
        Long id = parseId(ctx);
        Skill skill = skillDAO.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Skill with ID " + id + " not found"));
        skillDAO.delete(skill.getId());
        ctx.status(204);
    }

    private Long parseId(Context ctx) throws ApiException {
        try {
            return Long.parseLong(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            throw new ApiException(400, "Invalid ID format");
        }
    }
}
