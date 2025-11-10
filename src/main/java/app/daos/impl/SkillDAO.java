package app.daos.impl;

import app.config.HibernateConfig;
import app.daos.IDAO;
import app.dtos.SkillDTO;
import app.entities.Skill;
import app.entities.SkillCategory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class SkillDAO implements IDAO<SkillDTO, Integer> {

    private static SkillDAO instance;
    private static EntityManagerFactory emf;


    public static SkillDAO getInstance(EntityManagerFactory Emf){
        if(instance == null){
            emf = Emf;
            instance = new SkillDAO();
        }
        return instance;
    }

    public SkillDTO create(SkillDTO dto) {
      try (EntityManager em = emf.createEntityManager()){
          em.getTransaction().begin();
          Skill entity = dto.toEntity();
          em.persist(entity);
          em.getTransaction().commit();
          return new SkillDTO(entity);
      }
    }


    //Reference SkillDTO and not just skill, we need the Data transfer objects and not the direct entities.

    public SkillDTO update (Integer id, SkillDTO dto){
        try (EntityManager em = emf.createEntityManager()){
            em.getTransaction().begin();
            Skill entity = em.find(Skill.class, id);
            if (entity == null) return null;

            entity.setName(dto.getName());
            entity.setCategory(dto.getCategory());

            Skill merged = em.merge(entity);
            em.getTransaction().commit();
            return new SkillDTO(merged);
        }
    }



    public SkillDTO find(Integer id) {
        try (EntityManager em = emf.createEntityManager()){
            Skill entity = em.find(Skill.class, id);
            return entity != null ? new SkillDTO(entity) : null;
        }
    }


    //Maybe make some changes to this method ? not sure if its up to date (CHECK)
    public Optional<Skill> findByName(String name) {
        EntityManager em = HibernateConfig.getEntityManagerFactory().createEntityManager();
        try {
            Skill skill = em.createQuery("select s from Skill s where s.name = :name", Skill.class)
                    .setParameter("name", name)
                    .getSingleResult();
            return Optional.of(skill);
        } catch (Exception e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    public List<SkillDTO> findAll() {
        try (EntityManager em = emf.createEntityManager()){
            TypedQuery<Skill> query = em.createQuery("select s from Skill s", Skill.class);
            return query.getResultList().stream()
                    .map(SkillDTO::new)
                    .collect(Collectors.toList());
        }
    }

    public void delete(Integer id) {
        EntityManager em = HibernateConfig.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Skill skill = em.find(Skill.class, id);
            if (skill != null) em.remove(skill);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<SkillDTO> findByCategory(SkillCategory category) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(
                            "SELECT s FROM Skill s WHERE s.category = :cat",
                            Skill.class
                    )
                    .setParameter("cat", category)
                    .getResultList()
                    .stream()
                    .map(SkillDTO::new)
                    .collect(Collectors.toList());
        }
    }


    public boolean validatePrimaryKey(Integer id){
        try (EntityManager em = emf.createEntityManager()){
            return em.find(Skill.class, id) != null;
        }
    }
}

