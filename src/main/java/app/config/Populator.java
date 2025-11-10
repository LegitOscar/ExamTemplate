package app.config;

import app.daos.impl.CandidateDAO;
import app.daos.impl.SkillDAO;
import app.dtos.CandidateDTO;
import app.dtos.SkillDTO;
import app.entities.SkillCategory;

import java.util.Set;

public class Populator {

    public static void populate() {

        var emf = HibernateConfig.getEntityManagerFactory();
        CandidateDAO candidateDAO = CandidateDAO.getInstance(emf);
        SkillDAO skillDAO = SkillDAO.getInstance(emf);

        if (!candidateDAO.findAll().isEmpty()) {
            System.out.println("Database already contains data. Skipping populate..");
            return;
        }
        System.out.println("Populating database..");

        // --- Create skills via DTOs ---
        SkillDTO javaDto = skillDAO.create(
                SkillDTO.builder().name("Java").category(SkillCategory.PROG_LANG).build()
        );
        SkillDTO springDto = skillDAO.create(
                SkillDTO.builder().name("Spring Boot").category(SkillCategory.FRAMEWORK).build()
        );
        SkillDTO pgDto = skillDAO.create(
                SkillDTO.builder().name("PostgreSQL").category(SkillCategory.DB).build()
        );
        SkillDTO dockerDto = skillDAO.create(
                SkillDTO.builder().name("Docker").category(SkillCategory.DEVOPS).build()
        );

        // --- Build candidates as DTOs and attach skills by DTO (ids) ---
        CandidateDTO alice = CandidateDTO.builder()
                .name("Alice Johnson")
                .email("alice@example.com")
                .phone(5551234)
                .education("Computer Science")
                .skills(Set.of(javaDto, springDto))
                .build();

        CandidateDTO bob = CandidateDTO.builder()
                .name("Bob Andersen")
                .email("bob@example.com")
                .phone(5555678)
                .education("Software Engineering")
                .skills(Set.of(pgDto, dockerDto))
                .build();

        CandidateDTO charlie = CandidateDTO.builder()
                .name("Charlie Hansen")
                .email("charlie@example.com")
                .phone(5559012)
                .education("IT Management")
                .skills(Set.of(javaDto, pgDto))
                .build();

        // --- Persist via DTO-based DAO ---
        candidateDAO.create(alice);
        candidateDAO.create(bob);
        candidateDAO.create(charlie);

    }
}
