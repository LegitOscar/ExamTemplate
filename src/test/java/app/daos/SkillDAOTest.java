package app.daos;

import app.config.HibernateConfig;
import app.daos.impl.SkillDAO;
import app.entities.SkillCategory;
import app.dtos.SkillDTO;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SkillDAOTest {

    private EntityManagerFactory emf;
    private SkillDAO skillDAO;

    @BeforeAll
    void setup() {
        HibernateConfig.setTest(true);
        emf = HibernateConfig.getEntityManagerFactoryForTest();
        skillDAO = SkillDAO.getInstance(emf);
    }

    @Test
    @Order(1)
    void testCreateSkill() {
        SkillDTO dto = SkillDTO.builder()
                .name("Kotlin")
                .category(SkillCategory.PROG_LANG)
                .slug("kotlin")
                .build();

        SkillDTO created = skillDAO.create(dto);

        assertThat(created, notNullValue());
        assertThat(created.getId(), notNullValue());
        assertThat(created.getName(), is("Kotlin"));
    }

    @Test
    @Order(2)
    void testReadSkill() {
        SkillDTO skill = skillDAO.findAll().get(0);
        SkillDTO found = skillDAO.find(skill.getId());

        assertThat(found, notNullValue());
        assertThat(found.getCategory(), notNullValue());
    }

    @Test
    @Order(3)
    void testUpdateSkill() {
        SkillDTO skill = skillDAO.findAll().get(0);
        skill.setName("UpdatedName");

        SkillDTO updated = skillDAO.update(skill.getId(), skill);

        assertThat(updated.getName(), is("UpdatedName"));
    }


    @Test
    @Order(4)
    void testFindByCategory() {
        // Add another skill so category has 2 results
        skillDAO.create(
                SkillDTO.builder()
                        .name("Java")
                        .category(SkillCategory.PROG_LANG)
                        .slug("java")
                        .build()
        );

        List<SkillDTO> results = skillDAO.findByCategory(SkillCategory.PROG_LANG);

        assertThat(results, not(empty()));
        assertThat(results, hasItem(hasProperty("name", is("Java"))));
    }

    @Test
    @Order(5)
    void testDeleteSkill() {
        SkillDTO temp = skillDAO.create(
                SkillDTO.builder()
                        .name("TemporarySkill")
                        .category(SkillCategory.DEVOPS)
                        .slug("temporaryskill")
                        .build()
        );

        skillDAO.delete(temp.getId());

        assertThat(skillDAO.find(temp.getId()), nullValue());
    }
}
