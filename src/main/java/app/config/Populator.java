package app.config;

import app.daos.CandidateDAO;
import app.daos.SkillDAO;
import app.entities.Candidate;
import app.entities.Skill;

public class Populator {

    public static void populate() {
        CandidateDAO candidateDAO = new CandidateDAO();
        SkillDAO skillDAO = new SkillDAO();

        // If already populated, skip
        if (!candidateDAO.findAll().isEmpty()) {
            System.out.println("✅ Database already contains data, skipping population...");
            return;
        }

        System.out.println("🚀 Populating database with sample data...");

        // --- Create sample skills ---
        skillDAO.create(Skill.builder()
                .name("Java")
                .description("General-purpose backend programming language")
                .build());

        skillDAO.create(Skill.builder()
                .name("Spring Boot")
                .description("Java framework for microservices and REST APIs")
                .build());

        skillDAO.create(Skill.builder()
                .name("PostgreSQL")
                .description("Open-source relational database")
                .build());

        skillDAO.create(Skill.builder()
                .name("Docker")
                .description("Containerization and DevOps tool")
                .build());

        // --- Re-fetch managed Skill entities from DB (so they’re attached) ---
        Skill java = skillDAO.findByName("Java").orElseThrow();
        Skill springBoot = skillDAO.findByName("Spring Boot").orElseThrow();
        Skill postgresql = skillDAO.findByName("PostgreSQL").orElseThrow();
        Skill docker = skillDAO.findByName("Docker").orElseThrow();

        // --- Create sample candidates ---
        Candidate alice = Candidate.builder()
                .fullName("Alice Johnson")
                .email("alice@example.com")
                .phone("555-1234")
                .location("Copenhagen")
                .build();

        Candidate bob = Candidate.builder()
                .fullName("Bob Andersen")
                .email("bob@example.com")
                .phone("555-5678")
                .location("Aarhus")
                .build();

        Candidate charlie = Candidate.builder()
                .fullName("Charlie Hansen")
                .email("charlie@example.com")
                .phone("555-9012")
                .location("Odense")
                .build();

        // --- Link skills ---
        alice.addSkill(java);
        alice.addSkill(springBoot);

        bob.addSkill(postgresql);
        bob.addSkill(docker);

        charlie.addSkill(java);
        charlie.addSkill(postgresql);

        // --- Save candidates ---
        candidateDAO.create(alice);
        candidateDAO.create(bob);
        candidateDAO.create(charlie);

        System.out.println("✅ Database populated successfully!");
    }
}
