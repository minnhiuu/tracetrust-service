package iuh.fit.ktpm18a.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicTraceHistoryEntry {
    private String timestamp;
    private boolean deleted;
    private String status;
    private String currentOwner;
    private String veterinaryResult;
    private String inspectionResult;
    private String transportInfo;
    private String slaughterInfo;
    private String packageInfo;
    private String recallReason;
    private String externalBuyerName;
    private String chainExitReason;
}
