package app.dtos;

import app.entities.Candidate;
import app.entities.Skill;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillDTO {
    private Long id;
    private String name;
    private String description;
    private Double marketDemandIndex;
    private Double averageSalary;

    public SkillDTO(Skill skill) {
        this.id = skill.getId();
        this.name = skill.getName();
        this.description = skill.getDescription();
        this.marketDemandIndex = skill.getMarketDemandIndex();
        this.averageSalary = skill.getAverageSalary();
    }

    public Skill toEntity() {
        return Skill.builder()
                .id(id)
                .name(name)
                .description(description)
                .marketDemandIndex(marketDemandIndex)
                .averageSalary(averageSalary)
                .build();
    }
}

