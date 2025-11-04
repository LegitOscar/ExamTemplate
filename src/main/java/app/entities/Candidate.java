package app.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "candidates")
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;
    private String location;

    @ManyToMany(fetch = FetchType.EAGER, cascade = {
            CascadeType.PERSIST,
            CascadeType.MERGE
    })
    @JoinTable(
            name = "candidate_skills",
            joinColumns = @JoinColumn(name = "candidate_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    @Builder.Default
    private Set<Skill> skills = new HashSet<>();

    // Utility methods
    public void addSkill(Skill skill) {
        // Add the skill to this candidate
        this.skills.add(skill);

        // Only update the reverse side if it’s loaded and non-null
        try {
            if (skill.getCandidates() != null) {
                skill.getCandidates().add(this);
            }
        } catch (org.hibernate.LazyInitializationException e) {
            // Ignore this in non-transactional contexts (like Populator)
        }
    }


    public void removeSkill(Skill skill) {
        skills.remove(skill);
        skill.getCandidates().remove(this);
    }
}
