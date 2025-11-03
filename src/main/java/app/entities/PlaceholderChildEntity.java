package app.entities;

import jakarta.persistence.*;
import lombok.*;

/**
 * Child-entity i en One-to-Many relation.
 * Fx et Room i et Hotel.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "placeholder_child")
public class PlaceholderChildEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "child_id")
    private Integer id;

    @Column(name = "child_name")
    private String name;

    @ManyToOne
    @JoinColumn(name = "parent_id") // TODO: Ret kolonnenavn
    private PlaceholderEOne parentEntity; // TODO: Ret navn (fx "hotel")

    // Bi-directional helper
    public void setParent(PlaceholderEOne parent) {
        this.parentEntity = parent;
        if (parent != null) {
            parent.getChildren().add(this);
        }
    }
}
