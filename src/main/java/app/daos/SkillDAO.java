package app.daos;

import app.config.HibernateConfig;
import app.entities.Skill;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Optional;

public class SkillDAO {

    public Skill create(Skill skill) {
        EntityManager em = HibernateConfig.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(skill);
            tx.commit();
            return skill;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Skill update(Skill skill) {
        EntityManager em = HibernateConfig.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Skill merged = em.merge(skill);
            tx.commit();
            return merged;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Skill> findById(Long id) {
        EntityManager em = HibernateConfig.getEntityManagerFactory().createEntityManager();
        Skill skill = em.find(Skill.class, id);
        em.close();
        return Optional.ofNullable(skill);
    }

    public Optional<Skill> findByName(String name) {
        EntityManager em = HibernateConfig.getEntityManagerFactory().createEntityManager();
        try {
            Skill skill = em.createQuery("SELECT s FROM Skill s WHERE s.name = :name", Skill.class)
                    .setParameter("name", name)
                    .getSingleResult();
            return Optional.of(skill);
        } catch (Exception e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    public List<Skill> findAll() {
        EntityManager em = HibernateConfig.getEntityManagerFactory().createEntityManager();
        List<Skill> skills = em.createQuery("SELECT s FROM Skill s", Skill.class).getResultList();
        em.close();
        return skills;
    }

    public void delete(Long id) {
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
}

