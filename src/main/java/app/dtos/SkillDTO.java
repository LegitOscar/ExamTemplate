package app.dto;

import app.entities.Skill;
import lombok.*;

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
        Skill skill = new Skill();
        skill.setId(this.id);
        skill.setName(this.name);
        skill.setDescription(this.description);
        skill.setMarketDemandIndex(this.marketDemandIndex);
        skill.setAverageSalary(this.averageSalary);
        return skill;
    }
}

