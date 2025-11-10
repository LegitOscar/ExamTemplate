package app.daos.impl;

import app.config.HibernateConfig;
import app.daos.IDAO;
import app.dtos.CandidateDTO;
import app.dtos.SkillDTO;
import app.entities.Candidate;
import app.entities.Skill;
import app.entities.SkillCategory;
import jakarta.persistence.*;

import javax.swing.text.html.parser.Entity;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class CandidateDAO implements IDAO<CandidateDTO, Integer> {

    private static final EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();

    private static CandidateDAO instance;
    private static EntityManagerFactory _emf;

    public static CandidateDAO getInstance(EntityManagerFactory emf) {
        if (instance == null) {
            _emf = emf;
            instance = new CandidateDAO();
        }
        return instance;
    }

    private CandidateDAO() {}

    @Override
    public CandidateDTO find(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            Candidate entity = em.find(Candidate.class, id);
            return entity != null ? new CandidateDTO(entity) : null;
        }
    }

    @Override
    public List<CandidateDTO> findAll() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select c from Candidate c", Candidate.class)
                    .getResultList()
                    .stream()
                    .map(CandidateDTO::new)
                    .toList();
        }
    }

    public CandidateDTO create(CandidateDTO dto) {
        try (EntityManager em = _emf.createEntityManager()) {
            em.getTransaction().begin();

            Candidate candidate = dto.toEntity();

            Set<SkillDTO> inputSkills = dto.getSkills() != null
                    ? dto.getSkills()
                    : new HashSet<SkillDTO>();

            for (SkillDTO s : inputSkills) {
                Skill skill = em.find(Skill.class, s.getId());
                if (skill != null) {
                    candidate.addSkill(skill);
                }
            }

            em.persist(candidate);
            em.getTransaction().commit();
            return new CandidateDTO(candidate);
        }
    }



    @Override
    public CandidateDTO update(Integer id, CandidateDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Candidate entity = em.find(Candidate.class, id);
            if (entity == null) return null;

            entity.setName(dto.getName());
            entity.setEmail(dto.getEmail());
            entity.setPhone(dto.getPhone());
            entity.setEducation(dto.getEducation());

            entity.getSkills().clear();
            for (SkillDTO skillDTO : dto.getSkills()) {
                Skill skill = em.find(Skill.class, skillDTO.getId());
                if (skill != null) {
                    entity.addSkill(skill);
                }
            }
            em.getTransaction().commit();
            return new CandidateDTO(entity);
        }
    }


        @Override
        public void delete (Integer id){
            try (EntityManager em = emf.createEntityManager()) {
                em.getTransaction().begin();
                Candidate entity = em.find(Candidate.class, id);
                if (entity != null) {
                    em.remove(entity);
                }
                em.getTransaction().commit();
            }
        }

        @Override
        public boolean validatePrimaryKey (Integer id){
            try (EntityManager em = emf.createEntityManager()) {
                return em.find(Candidate.class, id) != null;
            }
        }

    public CandidateDTO addSkillToCandidate(Integer candidateId, Integer skillId) {
        try (EntityManager em = _emf.createEntityManager()) {
            em.getTransaction().begin();

            Candidate candidate = em.find(Candidate.class, candidateId);
            Skill skill = em.find(Skill.class, skillId);

            if (candidate == null || skill == null) return null;

            candidate.addSkill(skill);

            em.getTransaction().commit();
            return new CandidateDTO(candidate);
        }
    }


    public List<CandidateDTO> findBySkillCategory(SkillCategory category) {
        try (EntityManager em = _emf.createEntityManager()) {
            return em.createQuery(
                            "SELECT DISTINCT c FROM Candidate c JOIN c.skills s WHERE s.category = :cat",
                            Candidate.class
                    )
                    .setParameter("cat", category)
                    .getResultList()
                    .stream()
                    .map(CandidateDTO::new)
                    .toList();
        }
    }

}
