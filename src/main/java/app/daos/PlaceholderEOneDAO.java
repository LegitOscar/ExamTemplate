package app.daos;

import app.daos.IDAO;
import app.dtos.PlaceholderEOneDTO;
import app.entities.PlaceholderEOne;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Data Access Object (DAO) for PlaceholderEOne.
 * Håndterer CRUD-operationer mellem database og DTO-laget.
 * Typisk repræsenterer EOne en "hovedentitet" (fx Hotel, Trip, Customer).
 */
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class PlaceholderEOneDAO implements IDAO<PlaceholderEOneDTO, Integer> {

    private static PlaceholderEOneDAO instance;
    private static EntityManagerFactory emf;

    public static PlaceholderEOneDAO getInstance(EntityManagerFactory _emf) {
        if (instance == null) {
            emf = _emf;
            instance = new PlaceholderEOneDAO();
        }
        return instance;
    }

    /** Læs én entitet ud fra dens primærnøgle */
    @Override
    public PlaceholderEOneDTO read(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            PlaceholderEOne entity = em.find(PlaceholderEOne.class, id);
            return entity != null ? new PlaceholderEOneDTO(entity) : null;
        }
    }

    /** Hent alle entiteter fra databasen */
    @Override
    public List<PlaceholderEOneDTO> readAll() {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<PlaceholderEOneDTO> query =
                    em.createQuery("SELECT new app.dtos.PlaceholderEOneDTO(e) FROM PlaceholderEOne e", PlaceholderEOneDTO.class);
            return query.getResultList();
        }
    }

    /** Opret ny EOne i databasen */
    @Override
    public PlaceholderEOneDTO create(PlaceholderEOneDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            PlaceholderEOne entity = new PlaceholderEOne();
            entity.setName(dto.getName());
            entity.setAddress(dto.getAddress());
            entity.setType(dto.getType());
            em.persist(entity);
            em.getTransaction().commit();
            return new PlaceholderEOneDTO(entity);
        }
    }

    /** Opdater eksisterende EOne */
    @Override
    public PlaceholderEOneDTO update(Integer id, PlaceholderEOneDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            PlaceholderEOne entity = em.find(PlaceholderEOne.class, id);
            if (entity == null) return null;
            entity.setName(dto.getName());
            entity.setAddress(dto.getAddress());
            entity.setType(dto.getType());
            PlaceholderEOne merged = em.merge(entity);
            em.getTransaction().commit();
            return new PlaceholderEOneDTO(merged);
        }
    }

    /** Slet en EOne baseret på id */
    @Override
    public void delete(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            PlaceholderEOne entity = em.find(PlaceholderEOne.class, id);
            if (entity != null) em.remove(entity);
            em.getTransaction().commit();
        }
    }

    /** Valider om en primærnøgle eksisterer */
    @Override
    public boolean validatePrimaryKey(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.find(PlaceholderEOne.class, id) != null;
        }
    }

}
