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

    // List of skill names for readability
    private Set<String> skills;

    // --- Construct from entity ---
    public CandidateDTO(Candidate candidate) {
        this.id = candidate.getId();
        this.fullName = candidate.getFullName();
        this.email = candidate.getEmail();
        this.phone = candidate.getPhone();
        this.location = candidate.getLocation();

        if (candidate.getSkills() != null) {
            this.skills = candidate.getSkills().stream()
                    .map(Skill::getName)
                    .collect(Collectors.toSet());
        }
    }

    // --- Convert DTO to entity (without skill linking, done elsewhere) ---
    public Candidate toEntity() {
        return Candidate.builder()
                .id(this.id)
                .fullName(this.fullName)
                .email(this.email)
                .phone(this.phone)
                .location(this.location)
                .build();
    }
}
