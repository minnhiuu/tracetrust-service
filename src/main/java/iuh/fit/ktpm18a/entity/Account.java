package iuh.fit.ktpm18a.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Document(collection = "accounts")
public class Account extends BaseEntity {
    @Indexed(unique = true)
    private String email;
    private String password;
    private String fullName;
    private String phone;
    private String employeeId;
    private List<String> groupIds;
    private String organizationId;
    private String organizationCode;
    private String roleInOrganization;
    private String smartCaUserId;
    private String smartCaCertificateSerial;
    private String smartCaCertificateSubject;
    private String smartCaCertificateFingerprint;
    private SmartCaStatus smartCaStatus;
    private String refreshToken;
}
