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
@Table(name = "candidate")
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "candidate_id", nullable = false, unique = true)
    private Integer id;

    @Column(name = "candidate_name", nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "phone")
    private int phone;

    @Column(name = "education")
    private String education;

    @ManyToMany // Vælg cascade.type/MappedBy
    @JoinTable(
            name = "candidate_skills",
            joinColumns = @JoinColumn(name = "candidate_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id"))

    @Builder.Default
    private Set<Skill> skills = new HashSet<>();

    // Utility methods
    public void addSkill(Skill skill) {
        if (skill != null){
            this.skills.add(skill);
            skill.getCandidates().add(this);
        }
    }

    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if (!(o instanceof Candidate that)) return false;
        return email != null && email.equals(that.email);
    }

    @Override
    public int hashCode(){
        return email != null ?  email.hashCode() : 0;
    }

}
