package app.daos;

import app.config.HibernateConfig;
import app.entities.Candidate;
import jakarta.persistence.*;
import java.util.List;
import java.util.Optional;

public class CandidateDAO {

    private static final EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();

    public List<Candidate> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            // Fetch candidates and their skills eagerly in one query
            return em.createQuery(
                    "SELECT DISTINCT c FROM Candidate c LEFT JOIN FETCH c.skills",
                    Candidate.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public Optional<Candidate> findById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            Candidate candidate = em.createQuery(
                            "SELECT c FROM Candidate c LEFT JOIN FETCH c.skills WHERE c.id = :id",
                            Candidate.class
                    )
                    .setParameter("id", id)
                    .getSingleResult();
            return Optional.ofNullable(candidate);
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    public Candidate create(Candidate candidate) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Candidate managed = em.merge(candidate);
            tx.commit();
            return managed;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }


    public Candidate update(Candidate candidate) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Candidate updated = em.merge(candidate);
            tx.commit();
            return updated;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Candidate candidate = em.find(Candidate.class, id);
            if (candidate != null) {
                em.remove(candidate);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
