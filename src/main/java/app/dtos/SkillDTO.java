package app.dtos;

import app.entities.Skill;
import app.entities.SkillCategory;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import java.util.Locale;
import java.time.OffsetDateTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillDTO {

    private Integer id;
    private String name;
    private SkillCategory category;
    private String slug;
    private String description;
    private Integer popularityScore;
    private Integer averageSalary;
    private OffsetDateTime updatedAt;

    public SkillDTO(Skill entity) {
        this.id = entity.getId();
        this.name = entity.getName();
        this.category = entity.getCategory();
        this.slug = entity.getSlug();
    }

    // Serialize as ISO-8601 formatted String for output
    public String getUpdatedAt() {
        return updatedAt != null ? updatedAt.toString() : null;
    }

    // Keep setter the same — it receives OffsetDateTime from external API
    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @JsonIgnore
    public Skill toEntity() {
        return Skill.builder()
                .id(this.id)
                .name(this.name)
                .category(this.category)
                .slug(this.getSlug())
                .build();
    }

    public String getSlug() {
        if (slug != null && !slug.isBlank()) return slug;
        if (name == null) return null;
        return name.trim()
                .toLowerCase(Locale.ROOT)
                .replace("&", "and")
                .replace("+", "plus")
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SkillDTO dto)) return false;
        return id != null && id.equals(dto.id);
    }

    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

}

