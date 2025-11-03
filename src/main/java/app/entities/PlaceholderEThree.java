package app.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Eksempel på Many-to-Many entity.
 * Bruges fx til "Tag", "Category", "Skill", osv.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "placeholder_three") // TODO: Ret tabelnavn
public class PlaceholderEThree {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "placeholder_three_id") // TODO: Ret navn
    private Integer id;

    @Column(name = "placeholder_three_name", nullable = false, unique = true)
    private String name;

    /**
     * Bi-directional Many-to-Many:
     * Mange EOne kan have mange EThree.
     * mappedBy peger tilbage på feltet i EOne.
     */
    @ManyToMany(mappedBy = "placeholderEThrees")
    private Set<PlaceholderEOne> placeholderEOnes = new HashSet<>();

    // Hjælper-metode til at opretholde bi-directional sammenhæng
    public void addPlaceholderEOne(PlaceholderEOne eOne) {
        if (eOne != null) {
            placeholderEOnes.add(eOne);
            eOne.getPlaceholderEThrees().add(this);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlaceholderEThree that)) return false;
        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
