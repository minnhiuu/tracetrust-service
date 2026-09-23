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
@Document(collection = "organization_registration_requests")
public class OrganizationRegistrationRequest extends BaseEntity {
    private OrganizationType organizationType;
    private OrganizationRegistrationStatus registrationStatus;
    private String businessName;
    @Indexed
    private String taxCode;
    private String address;
    private String representativeName;
    @Indexed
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
    private String reviewedByAccountId;
    private String reviewedByEmail;
    private Instant reviewedAt;
    private String reviewNote;
    private String approvedOrganizationId;
    private String approvedAccountId;
}
