package iuh.fit.ktpm18a.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import iuh.fit.ktpm18a.constant.EntityStatus;
import iuh.fit.ktpm18a.entity.OrganizationType;
import iuh.fit.ktpm18a.entity.SmartCaStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrganizationResponse {
    private String id;
    private String code;
    private String name;
    private OrganizationType type;
    private String taxCode;
    private String address;
    private String representativeName;
    private String representativeEmail;
    private String representativePhone;
    private String businessLicenseUrl;
    private String fabricMspId;
    private String smartCaUserId;
    private String smartCaCertificateSerial;
    private String smartCaCertificateSubject;
    private String smartCaCertificateIssuer;
    private String smartCaCertificateFingerprint;
    private SmartCaStatus smartCaStatus;
    private EntityStatus status;
}
