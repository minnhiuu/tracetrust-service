package iuh.fit.ktpm18a.dto.request;

import iuh.fit.ktpm18a.entity.InspectionRequestType;
import lombok.Data;

@Data
public class RequestInspectionDto {
    private InspectionRequestType type;
    private String veterinaryOrganizationId;
    private String veterinaryMspId;
    private String targetOrgId;
    private String note;
}
