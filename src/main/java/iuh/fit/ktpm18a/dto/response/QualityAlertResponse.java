package iuh.fit.ktpm18a.dto.response;

import iuh.fit.ktpm18a.entity.QualityAlertStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityAlertResponse {
    private String id;
    private String batchId;
    private String batchStatusAtReport;
    private String currentOwnerAtReport;
    private String reporterName;
    private String reporterContact;
    private String purchaseLocation;
    private String issueCategory;
    private String description;
    private QualityAlertStatus alertStatus;
    private Instant reportedAt;
    private String reviewedByEmail;
    private String reviewedByOrgCode;
    private Instant reviewedAt;
    private String regulatorNote;
    private String recallReason;
    private String recallTransactionId;
}
