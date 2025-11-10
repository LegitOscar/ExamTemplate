package app.dtos.external;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.OffsetDateTime;

@Data
public class SkillStatsDTO {
    private String id;
    private String slug;
    private String name;

    @JsonProperty("categoryKey")
    private String categoryKey;

    private String description;

    @JsonProperty("popularityScore")
    private Integer popularityScore;

    @JsonProperty("averageSalary")
    private Integer averageSalary;

    @JsonProperty("updatedAt")
    private OffsetDateTime updatedAt; // IMPORTANT: must be OffsetDateTime
}
