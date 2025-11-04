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
        return Candidate.builder()
                .id(id)
                .fullName(fullName)
                .email(email)
                .phone(phone)
                .location(location)
                .skills(skillEntities)
                .build();
    }
}

