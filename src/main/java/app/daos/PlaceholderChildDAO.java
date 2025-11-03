package app.daos;

import app.daos.IDAO;
import app.dtos.PlaceholderChildDTO;
import app.dtos.PlaceholderEOneDTO;
import app.entities.PlaceholderChildEntity;
import app.entities.PlaceholderEOne;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DAO for PlaceholderChildEntity.
 * Bruges til at håndtere underordnede entiteter (fx Room, TripItem, ProductLine).
 */
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class PlaceholderChildDAO implements IDAO<PlaceholderChildDTO, Integer> {

    private static PlaceholderChildDAO instance;
    private static EntityManagerFactory emf;

    public static PlaceholderChildDAO getInstance(EntityManagerFactory _emf) {
        if (instance == null) {
            emf = _emf;
            instance = new PlaceholderChildDAO();
        }
        return instance;
    }

    /** Tilføj et child-objekt til en parent */
    public PlaceholderEOneDTO addChildToParent(Integer parentId, PlaceholderChildDTO childDTO) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            PlaceholderEOne parent = em.find(PlaceholderEOne.class, parentId);
            PlaceholderChildEntity child = new PlaceholderChildEntity();
            child.setName(childDTO.getName());
            parent.addChild(child);
            em.persist(child);
            em.merge(parent);
            em.getTransaction().commit();
            return new PlaceholderEOneDTO(parent);
        }
    }

    @Override
    public PlaceholderChildDTO read(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            PlaceholderChildEntity entity = em.find(PlaceholderChildEntity.class, id);
            return entity != null ? new PlaceholderChildDTO(entity) : null;
        }
    }

    @Override
    public List<PlaceholderChildDTO> readAll() {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<PlaceholderChildDTO> query =
                    em.createQuery("SELECT new app.dtos.PlaceholderChildDTO(c) FROM PlaceholderChildEntity c", PlaceholderChildDTO.class);
            return query.getResultList();
        }
    }

    @Override
    public PlaceholderChildDTO create(PlaceholderChildDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            PlaceholderChildEntity entity = new PlaceholderChildEntity();
            entity.setName(dto.getName());
            em.persist(entity);
            em.getTransaction().commit();
            return new PlaceholderChildDTO(entity);
        }
    }

    @Override
    public PlaceholderChildDTO update(Integer id, PlaceholderChildDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            PlaceholderChildEntity entity = em.find(PlaceholderChildEntity.class, id);
            if (entity == null) return null;
            entity.setName(dto.getName());
            PlaceholderChildEntity merged = em.merge(entity);
            em.getTransaction().commit();
            return new PlaceholderChildDTO(merged);
        }
    }

    @Override
    public void delete(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            PlaceholderChildEntity entity = em.find(PlaceholderChildEntity.class, id);
            if (entity != null) em.remove(entity);
            em.getTransaction().commit();
        }
    }

    @Override
    public boolean validatePrimaryKey(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.find(PlaceholderChildEntity.class, id) != null;
        }
    }
}
