package app.dtos;

import app.entities.Candidate;
import app.entities.Skill;
import lombok.*;

import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateDTO {

    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String location;
    private Set<String> skills;  // Only send skill names to frontend

    public CandidateDTO(Candidate candidate) {
        this.id = candidate.getId();
        this.fullName = candidate.getFullName();
        this.email = candidate.getEmail();
        this.phone = candidate.getPhone();
        this.location = candidate.getLocation();
        this.skills = candidate.getSkills()
                .stream()
                .map(Skill::getName)
                .collect(Collectors.toSet());
    }

    public Candidate toEntity(Set<Skill> skillEntities) {
        Candidate candidate = new Candidate();
        candidate.setId(this.id);
        candidate.setFullName(this.fullName);
        candidate.setEmail(this.email);
        candidate.setPhone(this.phone);
        candidate.setLocation(this.location);
        candidate.setSkills(skillEntities);
        return candidate;
    }
}

