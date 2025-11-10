package app.services;

import app.daos.impl.CandidateDAO;
import app.dtos.CandidateDTO;
import app.dtos.SkillDTO;

import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;

public class CandidateService {

    private static CandidateService instance;
    private final CandidateDAO dao;

    private CandidateService(CandidateDAO dao) {
        this.dao = dao;
    }

    public static CandidateService getInstance(CandidateDAO dao) {
        if (instance == null) {
            instance = new CandidateService(dao);
        }
        return instance;
    }

    public CandidateDTO getTopByPopularity() {
        List<CandidateDTO> candidates = dao.findAll();

        // Enrich skills for each candidate (convert Set <-> List properly)
        candidates.forEach(candidate -> {
            List<SkillDTO> enriched = SkillService.getInstance()
                    .enrichSkills(new java.util.ArrayList<>(candidate.getSkills()));
            candidate.setSkills(new java.util.HashSet<>(enriched));
        });

        return candidates.stream()
                .max(Comparator.comparing(this::calculateAveragePopularity))
                .orElse(null);
    }


    private double calculateAveragePopularity(CandidateDTO c) {
        OptionalDouble avg = c.getSkills().stream()
                .filter(s -> s.getPopularityScore() != null)
                .mapToInt(SkillDTO::getPopularityScore)
                .average();
        return avg.orElse(0);
    }
}
