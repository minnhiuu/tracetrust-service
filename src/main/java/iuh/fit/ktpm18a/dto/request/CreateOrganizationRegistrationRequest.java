package iuh.fit.ktpm18a.dto.request;

import iuh.fit.ktpm18a.entity.OrganizationType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrganizationRegistrationRequest {
    @NotNull(message = "ORGANIZATION_TYPE_REQUIRED")
    private OrganizationType organizationType;

    @NotBlank(message = "ORGANIZATION_NAME_REQUIRED")
    private String businessName;

    private String taxCode;
    private String address;

    @NotBlank(message = "REPRESENTATIVE_NAME_REQUIRED")
    private String representativeName;

    @Email(message = "INVALID_EMAIL")
    @NotBlank(message = "EMAIL_REQUIRED")
    private String representativeEmail;

    private String representativePhone;
    private String businessLicenseUrl;
    private String smartCaUserId;
    private String smartCaCertificateSerial;
    private String smartCaCertificateSubject;
    private String note;
}
