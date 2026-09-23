package iuh.fit.ktpm18a.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Document(collection = "organizations")
public class Organization extends BaseEntity {
    @Indexed(unique = true)
    private String code;
    private String name;
    private OrganizationType type;
    @Indexed
    private String taxCode;
    private String address;
    private String representativeName;
    private String representativeEmail;
    private String representativePhone;
    private String businessLicenseUrl;
    @Indexed
    private String fabricMspId;
    private String smartCaUserId;
    private String smartCaCertificateSerial;
    private String smartCaCertificateSubject;
    private String smartCaCertificateIssuer;
    private String smartCaCertificateFingerprint;
    private SmartCaStatus smartCaStatus;
}
