package app.dtos;

import app.entities.PlaceholderEThree;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * DTO til PlaceholderEThree (fx "CategoryDTO" eller "TagDTO").
 */
@Getter
@NoArgsConstructor
public class PlaceholderEThreeDTO {

    private Integer id;
    private String name;

    // Mange EThree kan være linket til mange EOne — vi tager kun navne her for at undgå cirkulær reference.
    private Set<String> relatedEOneNames = new HashSet<>();

    public PlaceholderEThreeDTO(PlaceholderEThree entity) {
        this.id = entity.getId();
        this.name = entity.getName();

        if (entity.getPlaceholderEOnes() != null) {
            entity.getPlaceholderEOnes().forEach(eOne -> relatedEOneNames.add(eOne.getName()));
        }
    }

    public static List<PlaceholderEThreeDTO> toDTOList(List<PlaceholderEThree> entities) {
        return entities.stream().map(PlaceholderEThreeDTO::new).collect(Collectors.toList());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlaceholderEThreeDTO dto)) return false;
        return id != null && id.equals(dto.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
