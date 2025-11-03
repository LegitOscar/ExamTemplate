package app.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "placeholder") // TODO: Ret til faktisk tabelnavn
public class PlaceholderEOne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "placeholder_id", nullable = false, unique = true) // TODO: Ret kolonnenavn
    private Integer id;

    @Setter
    @Column(name = "placeholder_name", nullable = false, unique = true) // TODO: Ret kolonnenavn
    private String name;

    @Setter
    @Column(name = "placeholder_address") // TODO: Fjern eller ret kolonnenavn (brug kun hvis relevant)
    private String address;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "placeholder_type") // TODO: Ret navn/fjern enum hvis ikke relevant
    private PlaceholderType type;

    // -------------------------------------------------------
    // Relationer
    // -------------------------------------------------------

    /**
     * One-to-Many eksempel:
     * Ét PlaceholderEOne kan have mange "children" (fx et Hotel med mange Rooms)
     * mappedBy = "parentEntity" refererer til feltet i child-klassen, der ejer relationen.
     */
    @OneToMany(mappedBy = "parentEntity", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private Set<PlaceholderChildEntity> children = new HashSet<>();

    /**
     * One-to-One eksempel:
     * Én PlaceholderEOne har præcis én PlaceholderETwo
     */
    @OneToOne
    private PlaceholderETwo placeholderETwo;

    /**
     * Many-to-Many eksempel:
     * Mange PlaceholderEOne kan være forbundet til mange PlaceholderEThree
     */
    @ManyToMany
    private Set<PlaceholderEThree> placeholderEThrees = new HashSet<>();

    // -------------------------------------------------------
    // Bi-direktionel relationsstyring
    // -------------------------------------------------------

    /**
     * Sætter alle børn og sikrer at de peger tilbage på dette objekt.
     */
    public void setChildren(Set<PlaceholderChildEntity> children) {
        if (children != null) {
            this.children = children;
            for (PlaceholderChildEntity child : children) {
                child.setParent(this); // TODO: Ret metode til den relevante i child-klassen
            }
        }
    }

    /**
     * Tilføjer et child-objekt og sørger for at relationen går begge veje.
     */
    public void addChild(PlaceholderChildEntity child) {
        if (child != null) {
            this.children.add(child);
            child.setParent(this); // TODO: Ret metode
        }
    }

    // -------------------------------------------------------
    // Equals & hashCode
    // -------------------------------------------------------

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlaceholderEOne that)) return false;
        return Objects.equals(name, that.name); // TODO: Ret sammenligningsfelt (fx id)
    }

    @Override
    public int hashCode() {
        return Objects.hash(name); // TODO: Ret felt
    }

    // -------------------------------------------------------
    // Enum eksempel
    // -------------------------------------------------------
    public enum PlaceholderType {
        TYPE1, TYPE2, TYPE3 // TODO: Ret enum til fx HOTEL, HOSTEL, CABIN
    }
}
