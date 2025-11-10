package app.daos;

import app.config.HibernateConfig;
import jakarta.persistence.EntityManagerFactory;

public abstract class BaseDAOTest {

    protected static EntityManagerFactory emf;

    @org.junit.jupiter.api.BeforeAll
    public static void setup() {
        HibernateConfig.setTest(true);
        emf = HibernateConfig.getEntityManagerFactoryForTest();
    }

    @org.junit.jupiter.api.AfterAll
    public static void tearDown() {
        if (emf != null) emf.close();
    }
}
