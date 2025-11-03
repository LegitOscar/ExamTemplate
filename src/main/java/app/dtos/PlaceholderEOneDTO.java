package app.dtos;

import app.entities.PlaceholderEOne;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * DTO til PlaceholderEOne (fx "HotelDTO" eller "TripDTO").
 * Bruges til at sende data mellem backend og frontend uden at eksponere entity-logik.
 */
@Getter
@NoArgsConstructor
public class PlaceholderEOneDTO {

    // Felter der matcher entity
    private Integer id;
    private String name;
    private String address;
    private PlaceholderEOne.PlaceholderType type; // Enum-type fra entity

    // Relationer
    private Set<PlaceholderChildDTO> children = new HashSet<>();
    private PlaceholderETwoDTO placeholderETwo;
    private Set<PlaceholderEThreeDTO> placeholderEThrees = new HashSet<>();


    public PlaceholderEOneDTO(Integer id, String name, String address) {
        this.id = id;
        this.name = name;
        this.address = address;
    }

    // -------------------------------------------------------
    // Konstruktør der konverterer fra entity til DTO
    // -------------------------------------------------------
    public PlaceholderEOneDTO(PlaceholderEOne entity) {
        this.id = entity.getId();
        this.name = entity.getName();
        this.address = entity.getAddress();
        this.type = entity.getType();

        // Konverter child entities til child DTOs
        if (entity.getChildren() != null) {
            entity.getChildren().forEach(child -> children.add(new PlaceholderChildDTO(child)));
        }

        // Konverter OneToOne-relationsobjekt
        if (entity.getPlaceholderETwo() != null) {
            this.placeholderETwo = new PlaceholderETwoDTO(entity.getPlaceholderETwo());
        }

        // Konverter ManyToMany-relationsobjekter
        if (entity.getPlaceholderEThrees() != null) {
            entity.getPlaceholderEThrees().forEach(e3 -> placeholderEThrees.add(new PlaceholderEThreeDTO(e3)));
        }
    }

    // -------------------------------------------------------
    // Hjælpemetode til at konvertere lister af entities til DTO-lister
    // -------------------------------------------------------
    public static List<PlaceholderEOneDTO> toDTOList(List<PlaceholderEOne> entities) {
        return entities.stream().map(PlaceholderEOneDTO::new).collect(Collectors.toList());
    }

    // -------------------------------------------------------
    // equals og hashCode (brug id som unikt felt)
    // -------------------------------------------------------
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlaceholderEOneDTO dto)) return false;
        return id != null && id.equals(dto.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
