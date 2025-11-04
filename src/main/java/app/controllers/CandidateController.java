package app.controllers;

import app.daos.CandidateDAO;
import app.daos.SkillDAO;
import app.dtos.CandidateDTO;
import app.entities.Candidate;
import app.entities.Skill;
import app.exceptions.ApiException;
import app.exceptions.EntityNotFoundException;
import io.javalin.http.Context;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class CandidateController {

    private final CandidateDAO candidateDAO = new CandidateDAO();
    private final SkillDAO skillDAO = new SkillDAO();

    public void getAll(Context ctx) {
        List<CandidateDTO> result = candidateDAO.findAll()
                .stream()
                .map(CandidateDTO::new)
                .collect(Collectors.toList());
        ctx.json(result);
    }

    public void getById(Context ctx) throws EntityNotFoundException {
        Long id = parseId(ctx);
        Candidate candidate = candidateDAO.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Candidate with ID " + id + " not found"));
        ctx.json(new CandidateDTO(candidate));
    }

    public void create(Context ctx) throws ApiException {
        CandidateDTO dto = ctx.bodyAsClass(CandidateDTO.class);

        // Validation
        if (dto.getFullName() == null || dto.getEmail() == null) {
            throw new ApiException(400, "Full name and email are required");
        }

        // Build skill set
        Set<Skill> skills = new HashSet<>();
        if (dto.getSkills() != null) {
            for (String skillName : dto.getSkills()) {
                Skill skill = skillDAO.findByName(skillName)
                        .orElseGet(() -> skillDAO.create(Skill.builder().name(skillName).build()));
                skills.add(skill);
            }
        }

        Candidate created = candidateDAO.create(dto.toEntity(skills));
        ctx.status(201).json(new CandidateDTO(created));
    }

    public void update(Context ctx) throws EntityNotFoundException, ApiException {
        Long id = parseId(ctx);
        CandidateDTO dto = ctx.bodyAsClass(CandidateDTO.class);

        Candidate existing = candidateDAO.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Candidate with ID " + id + " not found"));

        if (dto.getFullName() == null || dto.getEmail() == null) {
            throw new ApiException(400, "Full name and email are required");
        }

        existing.setFullName(dto.getFullName());
        existing.setEmail(dto.getEmail());
        existing.setPhone(dto.getPhone());
        existing.setLocation(dto.getLocation());

        Set<Skill> skills = new HashSet<>();
        if (dto.getSkills() != null) {
            for (String skillName : dto.getSkills()) {
                Skill skill = skillDAO.findByName(skillName)
                        .orElseGet(() -> skillDAO.create(Skill.builder().name(skillName).build()));
                skills.add(skill);
            }
        }
        existing.setSkills(skills);

        Candidate updated = candidateDAO.update(existing);
        ctx.json(new CandidateDTO(updated));
    }

    public void delete(Context ctx) throws EntityNotFoundException {
        Long id = parseId(ctx);
        Candidate existing = candidateDAO.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Candidate with ID " + id + " not found"));
        candidateDAO.delete(existing.getId());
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
