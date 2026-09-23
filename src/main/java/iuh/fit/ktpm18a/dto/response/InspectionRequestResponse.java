package iuh.fit.ktpm18a.dto.response;

import iuh.fit.ktpm18a.entity.InspectionRequestStatus;
import iuh.fit.ktpm18a.entity.InspectionRequestType;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class InspectionRequestResponse {
    private String id;
    private String batchId;
    private InspectionRequestType type;
    private String requesterOrgId;
    private String requesterOrgCode;
    private String requesterOrgName;
    private String requesterMspId;
    private String targetOrgId;
    private String targetOrgCode;
    private String targetOrgName;
    private String targetMspId;
    private String farmOrgId;
    private String farmOrgCode;
    private String farmMspId;
    private String requestedByEmail;
    private Instant requestedAt;
    private String requestNote;

    private String veterinaryOrganizationId;
    private String veterinaryOrgCode;
    private String veterinaryOrgName;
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
