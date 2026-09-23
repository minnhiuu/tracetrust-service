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
@Document(collection = "inspection_requests")
public class InspectionRequest extends BaseEntity {
    @Indexed
    private String batchId;
    private InspectionRequestType type;
    @Indexed
    private String requesterOrgId;
    private String requesterOrgCode;
    private String requesterOrgName;
    private String requesterMspId;
    @Indexed
    private String targetOrgId;
    private String targetOrgCode;
    private String targetOrgName;
    private String targetMspId;
    @Indexed
    private String farmOrgId;
    private String farmOrgCode;
    private String farmMspId;
    private String requestedByEmail;
    private Instant requestedAt;
    private String requestNote;

    @Indexed
    private String veterinaryOrganizationId;
    private String veterinaryOrgCode;
    private String veterinaryOrgName;
    @Indexed
    private String veterinaryMspId;

    private InspectionRequestStatus inspectionStatus;
    private String healthResult;
    private String healthApprovedByEmail;
    private String healthApprovedByOrgCode;
    private String healthApprovedByMspId;
    private Instant healthApprovedAt;

    private String meatInspectionResult;
    private String meatInspectedByEmail;
    private String meatInspectedByOrgCode;
    private String meatInspectedByMspId;
    private Instant meatInspectedAt;
}
