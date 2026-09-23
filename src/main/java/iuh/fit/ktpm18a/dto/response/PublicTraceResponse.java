package iuh.fit.ktpm18a.dto.response;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicTraceResponse {
    private PublicTraceSummary summary;
    private JsonNode batch;
    private List<PublicTraceHistoryEntry> history;
}
