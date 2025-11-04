package app.daos;

import app.config.HibernateConfig;
import app.entities.Candidate;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Optional;

public class CandidateDAO {

    public Candidate create(Candidate candidate) {
        EntityManager em = HibernateConfig.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(candidate);
            tx.commit();
            return candidate;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Candidate update(Candidate candidate) {
        EntityManager em = HibernateConfig.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Candidate merged = em.merge(candidate);
            tx.commit();
            return merged;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Candidate> findById(Long id) {
        EntityManager em = HibernateConfig.getEntityManagerFactory().createEntityManager();
        Candidate candidate = em.find(Candidate.class, id);
        em.close();
        return Optional.ofNullable(candidate);
    }

    public List<Candidate> findAll() {
        EntityManager em = HibernateConfig.getEntityManagerFactory().createEntityManager();
        List<Candidate> candidates = em.createQuery("SELECT c FROM Candidate c", Candidate.class).getResultList();
        em.close();
        return candidates;
    }

    public void delete(Long id) {
        EntityManager em = HibernateConfig.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Candidate candidate = em.find(Candidate.class, id);
            if (candidate != null) em.remove(candidate);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}

