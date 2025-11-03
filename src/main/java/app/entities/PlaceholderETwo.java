package app.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.Objects;

/**
 * Eksempel på One-to-One eller Many-to-One entity.
 * Kan bruges som fx "Address", "Profile", "GuideDetails", osv.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "placeholder_two") // TODO: Ret tabelnavn
public class PlaceholderETwo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "placeholder_two_id") // TODO: Ret kolonnenavn
    private Integer id;

    @Column(name = "placeholder_two_name") // TODO: Ret navn
    private String name;

    // Eksempel på bi-directional One-to-One
    @OneToOne(mappedBy = "placeholderETwo")
    private PlaceholderEOne placeholderEOne; // TODO: Ret felt hvis du ændrer navne

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlaceholderETwo that)) return false;
        return Objects.equals(name, that.name); // TODO: Ret felt
    }

    @Override
    public int hashCode() {
        return Objects.hash(name); // TODO: Ret felt
    }
}
