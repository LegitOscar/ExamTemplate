package app.controllers;

import app.daos.CandidateDAO;
import app.daos.SkillDAO;
import app.dtos.CandidateDTO;
import app.entities.Candidate;
import app.entities.Skill;
import app.exceptions.ApiException;
import app.exceptions.EntityNotFoundException;
import io.javalin.http.Context;

import java.util.List;
import java.util.stream.Collectors;

public class CandidateController {

    private final CandidateDAO candidateDAO = new CandidateDAO();
    private final SkillDAO skillDAO = new SkillDAO();

    // --- GET all candidates ---
    public void getAll(Context ctx) {
        List<CandidateDTO> result = candidateDAO.findAll()
                .stream()
                .map(CandidateDTO::new)
                .collect(Collectors.toList());
        ctx.json(result);
    }

    // --- GET candidate by ID ---
    public void getById(Context ctx) throws EntityNotFoundException {
        Long id = parseId(ctx);
        Candidate candidate = candidateDAO.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Candidate with ID " + id + " not found"));
        ctx.json(new CandidateDTO(candidate));
    }

    // --- POST create candidate ---
    public void create(Context ctx) throws ApiException {
        CandidateDTO dto = ctx.bodyAsClass(CandidateDTO.class);

        if (dto.getFullName() == null || dto.getEmail() == null) {
            throw new ApiException(400, "Full name and email are required");
        }

        Candidate candidate = new Candidate();
        candidate.setFullName(dto.getFullName());
        candidate.setEmail(dto.getEmail());
        candidate.setPhone(dto.getPhone());
        candidate.setLocation(dto.getLocation());

        // Link any provided skills
        if (dto.getSkills() != null) {
            for (String skillName : dto.getSkills()) {
                Skill skill = skillDAO.findByName(skillName)
                        .orElseGet(() -> skillDAO.create(Skill.builder().name(skillName).build()));
                candidate.addSkill(skill);
            }
        }

        Candidate created = candidateDAO.create(candidate);
        ctx.status(201).json(new CandidateDTO(created));
    }

    // --- PUT update candidate ---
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

        // Clear and reassign skills
        existing.getSkills().clear();
        if (dto.getSkills() != null) {
            for (String skillName : dto.getSkills()) {
                Skill skill = skillDAO.findByName(skillName)
                        .orElseGet(() -> skillDAO.create(Skill.builder().name(skillName).build()));
                existing.addSkill(skill);
            }
        }

        Candidate updated = candidateDAO.update(existing);
        ctx.json(new CandidateDTO(updated));
    }

    // --- DELETE candidate ---
    public void delete(Context ctx) throws EntityNotFoundException {
        Long id = parseId(ctx);
        Candidate existing = candidateDAO.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Candidate with ID " + id + " not found"));
        candidateDAO.delete(existing.getId());
        ctx.status(204);
    }

    // --- Helper to parse ID safely ---
    private Long parseId(Context ctx) throws ApiException {
        try {
            return Long.parseLong(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            throw new ApiException(400, "Invalid ID format");
        }
    }

    // --- PUT /candidates/{candidateId}/skills/{skillId} → link skill to candidate ---
    public void linkSkill(Context ctx) throws EntityNotFoundException {
        Long candidateId = Long.parseLong(ctx.pathParam("candidateId"));
        Long skillId = Long.parseLong(ctx.pathParam("skillId"));

        Candidate candidate = candidateDAO.findById(candidateId)
                .orElseThrow(() -> new EntityNotFoundException("Candidate not found"));
        Skill skill = skillDAO.findById(skillId)
                .orElseThrow(() -> new EntityNotFoundException("Skill not found"));

        candidate.addSkill(skill);
        candidateDAO.update(candidate);

        ctx.status(200).json(new CandidateDTO(candidate));
    }
}
