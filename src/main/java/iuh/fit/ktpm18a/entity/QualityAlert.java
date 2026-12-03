package iuh.fit.ktpm18a.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Document(collection = "quality_alerts")
public class QualityAlert extends BaseEntity {
    @Indexed
    private String batchId;
    private String batchStatusAtReport;
    private String currentOwnerAtReport;
    private String reporterName;
    private String reporterContact;
    private String purchaseLocation;
    private String issueCategory;
    private String description;
    @Indexed
    private QualityAlertStatus alertStatus;
    private Instant reportedAt;
    private String reviewedByAccountId;
    private String reviewedByEmail;
    private String reviewedByOrgCode;
    private Instant reviewedAt;
    private String regulatorNote;
    private String recallReason;
    private String recallTransactionId;
}
