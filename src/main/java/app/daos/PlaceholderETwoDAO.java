package app.daos;

import app.daos.IDAO;
import app.dtos.PlaceholderETwoDTO;
import app.entities.PlaceholderETwo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DAO for PlaceholderETwo.
 * Bruges til CRUD-adgang til ETwo-entiteter (fx profil eller info-del).
 */
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class PlaceholderETwoDAO implements IDAO<PlaceholderETwoDTO, Integer> {

    private static PlaceholderETwoDAO instance;
    private static EntityManagerFactory emf;

    public static PlaceholderETwoDAO getInstance(EntityManagerFactory _emf) {
        if (instance == null) {
            emf = _emf;
            instance = new PlaceholderETwoDAO();
        }
        return instance;
    }

    @Override
    public PlaceholderETwoDTO read(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            PlaceholderETwo entity = em.find(PlaceholderETwo.class, id);
            return entity != null ? new PlaceholderETwoDTO(entity) : null;
        }
    }

    @Override
    public List<PlaceholderETwoDTO> readAll() {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<PlaceholderETwoDTO> query =
                    em.createQuery("SELECT new app.dtos.PlaceholderETwoDTO(e) FROM PlaceholderETwo e", PlaceholderETwoDTO.class);
            return query.getResultList();
        }
    }

    @Override
    public PlaceholderETwoDTO create(PlaceholderETwoDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            PlaceholderETwo entity = new PlaceholderETwo();
            entity.setName(dto.getName());
            em.persist(entity);
            em.getTransaction().commit();
            return new PlaceholderETwoDTO(entity);
        }
    }

    @Override
    public PlaceholderETwoDTO update(Integer id, PlaceholderETwoDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            PlaceholderETwo entity = em.find(PlaceholderETwo.class, id);
            if (entity == null) return null;
            entity.setName(dto.getName());
            PlaceholderETwo merged = em.merge(entity);
            em.getTransaction().commit();
            return new PlaceholderETwoDTO(merged);
        }
    }

    @Override
    public void delete(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            PlaceholderETwo entity = em.find(PlaceholderETwo.class, id);
            if (entity != null) em.remove(entity);
            em.getTransaction().commit();
        }
    }

    @Override
    public boolean validatePrimaryKey(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.find(PlaceholderETwo.class, id) != null;
        }
    }
}
