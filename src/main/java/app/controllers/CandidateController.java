package app.controllers;

import app.daos.CandidateDAO;
import app.daos.SkillDAO;
import app.dtos.CandidateDTO;
import app.entities.Candidate;
import app.entities.Skill;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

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

    public void getById(Context ctx) {
        Long id = Long.parseLong(ctx.pathParam("id"));
        candidateDAO.findById(id)
                .map(CandidateDTO::new)
                .ifPresentOrElse(
                        dto -> ctx.json(dto),
                        () -> ctx.status(HttpStatus.NOT_FOUND).json("Candidate not found")
                );
    }

    public void create(Context ctx) {
        CandidateDTO dto = ctx.bodyAsClass(CandidateDTO.class);
        if (dto.getFullName() == null || dto.getEmail() == null) {
            ctx.status(HttpStatus.BAD_REQUEST).json("Full name and email are required");
            return;
        }

        Set<Skill> skills = new HashSet<>();
        if (dto.getSkills() != null) {
            for (String skillName : dto.getSkills()) {
                Skill skill = skillDAO.findByName(skillName)
                        .orElseGet(() -> skillDAO.create(Skill.builder().name(skillName).build()));
                skills.add(skill);
            }
        }

        Candidate created = candidateDAO.create(dto.toEntity(skills));
        ctx.status(HttpStatus.CREATED).json(new CandidateDTO(created));
    }

    public void update(Context ctx) {
        Long id = Long.parseLong(ctx.pathParam("id"));
        CandidateDTO dto = ctx.bodyAsClass(CandidateDTO.class);

        Candidate existing = candidateDAO.findById(id).orElse(null);
        if (existing == null) {
            ctx.status(HttpStatus.NOT_FOUND).json("Candidate not found");
            return;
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

    public void delete(Context ctx) {
        Long id = Long.parseLong(ctx.pathParam("id"));
        candidateDAO.delete(id);
        ctx.status(HttpStatus.NO_CONTENT);
    }
}

