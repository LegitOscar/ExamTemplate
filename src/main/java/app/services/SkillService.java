package app.services;

import app.dtos.SkillDTO;
import app.dtos.external.SkillStatsDTO;
import app.dtos.external.SkillStatsResponse;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SkillService {


    private static SkillService instance;

    private static final String API_URL =
            "https://apiprovider.cphbusinessapps.dk/api/v1/skills/stats?slugs=";


    private SkillService() {
    }


    public static SkillService getInstance() {
        if (instance == null) {
            instance = new SkillService();
        }
        return instance;
    }

    public List<SkillDTO> enrichSkills(List<SkillDTO> skills) {

        if (skills == null || skills.isEmpty())
            return skills;

        String slugs = skills.stream()
                .map(SkillDTO::getSlug)
                .distinct()
                .collect(Collectors.joining(","));

        String uri = API_URL + slugs;

        SkillStatsResponse response = new FetchTools().getFromApi(uri, SkillStatsResponse.class);

        if (response == null || response.getData() == null) {
            System.out.println("External API unavailable — returning skills without enrichment.");
            return skills;
        }

        Map<String, SkillStatsDTO> apiMap = response.getData().stream()
                .collect(Collectors.toMap(SkillStatsDTO::getSlug, s -> s));

        for (SkillDTO skill : skills) {
            SkillStatsDTO apiSkill = apiMap.get(skill.getSlug());
            if (apiSkill != null) {
                skill.setDescription(apiSkill.getDescription());
                skill.setPopularityScore(apiSkill.getPopularityScore());
                skill.setAverageSalary(apiSkill.getAverageSalary());
                skill.setUpdatedAt(apiSkill.getUpdatedAt());
            }
        }
        System.out.println("DEBUG API RESPONSE: " + response);

        return skills;
    }
}
