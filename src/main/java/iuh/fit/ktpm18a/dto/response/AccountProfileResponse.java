package iuh.fit.ktpm18a.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import iuh.fit.ktpm18a.constant.EntityStatus;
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
public class AccountProfileResponse {
    private String id;
    private String email;
    private String fullName;
    private String phone;
    private String employeeId;
    private String organizationId;
    private String organizationCode;
    private String roleInOrganization;
    private String fabricMspId;
    private String smartCaUserId;
    private String smartCaCertificateSerial;
    private String smartCaCertificateSubject;
    private String smartCaCertificateFingerprint;
    private SmartCaStatus smartCaStatus;
    private EntityStatus status;
}
