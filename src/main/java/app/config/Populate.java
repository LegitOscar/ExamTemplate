package app.config;

import app.entities.PlaceholderEOne;
import app.entities.PlaceholderChildEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.Set;

/**
 * Populate-klassen anvendes til at initialisere databasen med testdata.
 *
 * Formålet er at oprette et sæt foruddefinerede entiteter, så applikationen
 * har meningsfulde data at arbejde med under udvikling og test.
 *
 * Denne klasse skal kun bruges under udvikling og bør ikke køres i et produktionsmiljø.
 */
public class Populate {

    public static void populateDatabase() {

        // Hent EntityManagerFactory fra HibernateConfig
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();

        // Opret eksempeldata
        Set<PlaceholderChildEntity> childSet1 = getPlaceholderChildren1();
        Set<PlaceholderChildEntity> childSet2 = getPlaceholderChildren2();

        // Opret EntityManager og gem data
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            // Eksempel på to hovedentiteter (fx to forskellige Trip- eller Hotel-objekter)
            PlaceholderEOne parent1 = new PlaceholderEOne();
            parent1.setName("Parent One");
            parent1.setAddress("Copenhagen");
            parent1.setType(PlaceholderEOne.PlaceholderType.TYPE1);

            PlaceholderEOne parent2 = new PlaceholderEOne();
            parent2.setName("Parent Two");
            parent2.setAddress("Aarhus");
            parent2.setType(PlaceholderEOne.PlaceholderType.TYPE2);

            // Tilføj child-objekter til forældrene (bi-direktionelt)
            parent1.setChildren(childSet1);
            parent2.setChildren(childSet2);

            // Persistér data
            em.persist(parent1);
            em.persist(parent2);

            em.getTransaction().commit();
            System.out.println("Database populated successfully!");
        }
    }

    /**
     * Opretter et sæt af underentiteter til den første parent.
     */
    private static Set<PlaceholderChildEntity> getPlaceholderChildren1() {
        PlaceholderChildEntity c1 = new PlaceholderChildEntity();
        c1.setName("Child 1A");

        PlaceholderChildEntity c2 = new PlaceholderChildEntity();
        c2.setName("Child 1B");

        PlaceholderChildEntity c3 = new PlaceholderChildEntity();
        c3.setName("Child 1C");

        return Set.of(c1, c2, c3);
    }

    /**
     * Opretter et sæt af underentiteter til den anden parent.
     */
    private static Set<PlaceholderChildEntity> getPlaceholderChildren2() {
        PlaceholderChildEntity c4 = new PlaceholderChildEntity();
        c4.setName("Child 2A");

        PlaceholderChildEntity c5 = new PlaceholderChildEntity();
        c5.setName("Child 2B");

        PlaceholderChildEntity c6 = new PlaceholderChildEntity();
        c6.setName("Child 2C");

        return Set.of(c4, c5, c6);
    }
}
