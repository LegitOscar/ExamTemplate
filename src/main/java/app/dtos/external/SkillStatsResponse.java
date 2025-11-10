package app.dtos.external;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class SkillStatsResponse {

    @JsonProperty("data")
    private List<SkillStatsDTO> data;
}
