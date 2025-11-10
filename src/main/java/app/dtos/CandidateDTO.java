package app.dtos;

import app.entities.Candidate;
import app.entities.Skill;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateDTO {

    private Integer id;
    private String name;
    private String email;
    private int phone;
    private String education;
    private Set<SkillDTO> skills = new HashSet<>();

    // --- Construct from entity ---
    public CandidateDTO(Candidate entity) {
        this.id = entity.getId();
        this.name = entity.getName();
        this.email = entity.getEmail();
        this.phone = entity.getPhone();
        this.education = entity.getEducation();

        if (entity.getSkills() != null) {
            this.skills = entity.getSkills().stream()
                    .map(SkillDTO::new)
                    .collect(Collectors.toSet());
        }
    }

    public Candidate toEntity() {
        Candidate c = Candidate.builder()
                .id(this.id)
                .name(this.name)
                .email(this.email)
                .phone(this.phone)
                .education(this.education)
                .build();

        if (this.skills != null) {
            for (SkillDTO s : this.skills) {
                Skill skillEntity = s.toEntity();
                c.addSkill(skillEntity);
            }
        }
        return c;
    }


    public static java.util.List<CandidateDTO> toDTOList(java.util.List<Candidate> entities){
        return entities.stream().map(CandidateDTO::new).collect(java.util.stream.Collectors.toList());
    }

    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if (!(o instanceof CandidateDTO dto)) return false;
        return id != null && id.equals(dto.id);
    }

    @Override
    public int hashCode(){
        return id != null ? id.hashCode() : 0;
    }

}
