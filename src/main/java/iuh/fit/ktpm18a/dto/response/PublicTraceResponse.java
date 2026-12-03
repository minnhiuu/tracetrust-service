package iuh.fit.ktpm18a.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicTraceResponse {
    private PublicTraceSummary summary;
    private Map<String, Object> batch;
    private List<PublicTraceHistoryEntry> history;
    private PublicTraceDisplayInfo display;
}
