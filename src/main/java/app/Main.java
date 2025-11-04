package app;

import app.config.HibernateConfig;
import jakarta.persistence.EntityManager;

public class Main {
    public static void main(String[] args) {
        EntityManager em = HibernateConfig.getEntityManagerFactory().createEntityManager();
        System.out.println("✅ Hibernate initialized successfully!");
        em.close();
    }
}
