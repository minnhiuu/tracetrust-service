package iuh.fit.ktpm18a.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOrganizationProfileRequest {
    private String name;
    private String taxCode;
    private String address;
    private String representativeName;
    private String representativeEmail;
    private String representativePhone;
    private String businessLicenseUrl;
}
