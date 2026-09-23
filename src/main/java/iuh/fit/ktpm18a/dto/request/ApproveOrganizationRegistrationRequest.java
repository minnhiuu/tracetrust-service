package iuh.fit.ktpm18a.dto.request;

import iuh.fit.ktpm18a.entity.SmartCaStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApproveOrganizationRegistrationRequest {
    private String organizationCode;
    private String accountPassword;
    private String smartCaUserId;
    private String smartCaCertificateSerial;
    private String smartCaCertificateSubject;
    private String smartCaCertificateIssuer;
    private String smartCaCertificateFingerprint;
    private SmartCaStatus smartCaStatus;
    private String reviewNote;
}
