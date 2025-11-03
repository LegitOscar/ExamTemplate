package app.dtos;

import app.entities.PlaceholderETwo;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO til PlaceholderETwo (fx "ProfileDTO" eller "GuideDetailDTO").
 */
@Getter
@NoArgsConstructor
public class PlaceholderETwoDTO {

    private Integer id;
    private String name;

    // Konstruktør der modtager entity
    public PlaceholderETwoDTO(PlaceholderETwo entity) {
        this.id = entity.getId();
        this.name = entity.getName();
    }

    // Liste-konvertering
    public static List<PlaceholderETwoDTO> toDTOList(List<PlaceholderETwo> entities) {
        return entities.stream().map(PlaceholderETwoDTO::new).collect(Collectors.toList());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlaceholderETwoDTO dto)) return false;
        return id != null && id.equals(dto.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
