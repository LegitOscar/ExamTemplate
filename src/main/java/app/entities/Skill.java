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
@Table(name = "skills")
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "skill_id")
    private Integer id;

    @Column(name = "skill_name", nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String slug;

    @Enumerated(EnumType.STRING)
    private SkillCategory category; // optional enum/string for skill type

    @ManyToMany(mappedBy = "skills", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Candidate> candidates = new HashSet<>();

    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if (!(o instanceof Skill skill)) return false;
        return name != null && name.equals(skill.name);
    }

    @Override
    public int hashCode(){
        return name != null ? name.hashCode() : 0;
    }

    public void addCandidate(Candidate candidate){
        this.candidates.add(candidate);
        candidate.getSkills().add(this);
    }

}
