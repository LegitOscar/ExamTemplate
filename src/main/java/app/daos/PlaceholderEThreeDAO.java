package app.daos;

import app.daos.IDAO;
import app.dtos.PlaceholderEThreeDTO;
import app.entities.PlaceholderEThree;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DAO for PlaceholderEThree.
 * Repræsenterer typisk mange-til-mange relationer (fx kategorier, tags, labels).
 */
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class PlaceholderEThreeDAO implements IDAO<PlaceholderEThreeDTO, Integer> {

    private static PlaceholderEThreeDAO instance;
    private static EntityManagerFactory emf;

    public static PlaceholderEThreeDAO getInstance(EntityManagerFactory _emf) {
        if (instance == null) {
            emf = _emf;
            instance = new PlaceholderEThreeDAO();
        }
        return instance;
    }

    @Override
    public PlaceholderEThreeDTO read(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            PlaceholderEThree entity = em.find(PlaceholderEThree.class, id);
            return entity != null ? new PlaceholderEThreeDTO(entity) : null;
        }
    }

    @Override
    public List<PlaceholderEThreeDTO> readAll() {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<PlaceholderEThreeDTO> query =
                    em.createQuery("SELECT new app.dtos.PlaceholderEThreeDTO(e) FROM PlaceholderEThree e", PlaceholderEThreeDTO.class);
            return query.getResultList();
        }
    }

    @Override
    public PlaceholderEThreeDTO create(PlaceholderEThreeDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            PlaceholderEThree entity = new PlaceholderEThree();
            entity.setName(dto.getName());
            em.persist(entity);
            em.getTransaction().commit();
            return new PlaceholderEThreeDTO(entity);
        }
    }

    @Override
    public PlaceholderEThreeDTO update(Integer id, PlaceholderEThreeDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            PlaceholderEThree entity = em.find(PlaceholderEThree.class, id);
            if (entity == null) return null;
            entity.setName(dto.getName());
            PlaceholderEThree merged = em.merge(entity);
            em.getTransaction().commit();
            return new PlaceholderEThreeDTO(merged);
        }
    }

    @Override
    public void delete(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            PlaceholderEThree entity = em.find(PlaceholderEThree.class, id);
            if (entity != null) em.remove(entity);
            em.getTransaction().commit();
        }
    }

    @Override
    public boolean validatePrimaryKey(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.find(PlaceholderEThree.class, id) != null;
        }
    }
}
