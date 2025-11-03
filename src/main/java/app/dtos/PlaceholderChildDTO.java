package app.dtos;

import app.entities.PlaceholderChildEntity;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO til PlaceholderChildEntity (fx "RoomDTO" eller "TripItemDTO").
 */
@Getter
@NoArgsConstructor
public class PlaceholderChildDTO {

    private Integer id;
    private String name;

    // Hvis du vil inkludere parent, så tag kun parent-navn for at undgå uendelige loops
    private String parentName;

    public PlaceholderChildDTO(PlaceholderChildEntity entity) {
        this.id = entity.getId();
        this.name = entity.getName();
        if (entity.getParentEntity() != null) {
            this.parentName = entity.getParentEntity().getName();
        }
    }

    public static List<PlaceholderChildDTO> toDTOList(List<PlaceholderChildEntity> entities) {
        return entities.stream().map(PlaceholderChildDTO::new).collect(Collectors.toList());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlaceholderChildDTO dto)) return false;
        return id != null && id.equals(dto.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
