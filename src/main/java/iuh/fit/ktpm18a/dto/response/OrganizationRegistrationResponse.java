package iuh.fit.ktpm18a.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import iuh.fit.ktpm18a.entity.OrganizationRegistrationStatus;
import iuh.fit.ktpm18a.entity.OrganizationType;
import iuh.fit.ktpm18a.entity.SmartCaStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrganizationRegistrationResponse {
    private String id;
    private OrganizationType organizationType;
    private OrganizationRegistrationStatus registrationStatus;
    private String businessName;
    private String taxCode;
    private String address;
    private String representativeName;
    private String representativeEmail;
    private String representativePhone;
    private String businessLicenseUrl;
    private String smartCaUserId;
    private String smartCaCertificateSerial;
    private String smartCaCertificateSubject;
    private String smartCaCertificateIssuer;
    private String smartCaCertificateFingerprint;
    private SmartCaStatus smartCaStatus;
    private String note;
    private Instant submittedAt;
    private String reviewedByEmail;
    private Instant reviewedAt;
    private String reviewNote;
    private String approvedOrganizationId;
    private String approvedAccountId;
    private String approvedOrganizationCode;
    private String approvedFabricMspId;
    private String representativeInitialPassword;
}
