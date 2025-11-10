package app.daos;

import app.config.HibernateConfig;
import app.daos.impl.CandidateDAO;
import app.daos.impl.SkillDAO;
import app.dtos.CandidateDTO;
import app.dtos.SkillDTO;
import app.entities.SkillCategory;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CandidateDAOTest {

    private EntityManagerFactory emf;
    private CandidateDAO candidateDAO;
    private SkillDAO skillDAO;

    @BeforeAll
    void setup() {
        HibernateConfig.setTest(true);
        emf = HibernateConfig.getEntityManagerFactoryForTest();
        candidateDAO = CandidateDAO.getInstance(emf);
        skillDAO = SkillDAO.getInstance(emf);

        // Create reusable skills in DB
        skillDAO.create(
                SkillDTO.builder()
                        .name("Java")
                        .category(SkillCategory.PROG_LANG)
                        .slug("java")
                        .build()
        );

        skillDAO.create(
                SkillDTO.builder()
                        .name("Docker")
                        .category(SkillCategory.DEVOPS)
                        .slug("docker")
                        .build()
        );
    }

    @Test
    @Order(1)
    void testCreateCandidate() {
        CandidateDTO dto = CandidateDTO.builder()
                .name("Alice Johnson")
                .email("alice@example.com")
                .phone(5551234)
                .education("Computer Science")
                .skills(Set.of()) // no skills yet
                .build();

        CandidateDTO created = candidateDAO.create(dto);

        assertThat(created, notNullValue());
        assertThat(created.getId(), notNullValue());
        assertThat(created.getName(), is("Alice Johnson"));
    }

    @Test
    @Order(2)
    void testReadCandidate() {
        CandidateDTO candidate = candidateDAO.findAll().get(0);
        CandidateDTO found = candidateDAO.find(candidate.getId());

        assertThat(found, notNullValue());
        assertThat(found.getEmail(), containsString("@"));
    }

    @Test
    @Order(3)
    void testAddSkillToCandidate() {
        CandidateDTO candidate = candidateDAO.findAll().get(0);
        SkillDTO skill = skillDAO.findAll().get(0);

        CandidateDTO updated = candidateDAO.addSkillToCandidate(candidate.getId(), skill.getId());

        assertThat(updated.getSkills(), hasItem(hasProperty("name", is(skill.getName()))));
    }

    @Test
    @Order(4)
    void testUpdateCandidate() {
        CandidateDTO candidate = candidateDAO.findAll().get(0);

        candidate.setName("Updated Name");
        CandidateDTO updated = candidateDAO.update(candidate.getId(), candidate);

        assertThat(updated.getName(), is("Updated Name"));
    }

    @Test
    @Order(5)
    void testDeleteCandidate() {
        CandidateDTO temp = CandidateDTO.builder()
                .name("Temp Delete")
                .email("delete@example.com")
                .phone(2222)
                .education("None")
                .skills(Set.of())
                .build();

        CandidateDTO created = candidateDAO.create(temp);

        candidateDAO.delete(created.getId());

        assertThat(candidateDAO.find(created.getId()), nullValue());
    }
}
