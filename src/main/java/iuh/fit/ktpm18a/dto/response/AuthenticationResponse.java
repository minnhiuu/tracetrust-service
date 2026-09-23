package iuh.fit.ktpm18a.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticationResponse {
    private String token;
    private String refreshToken;
    private String accountId;
    private String email;
    private String fullName;
    private String organizationId;
    private String organizationCode;
    private String roleInOrganization;
    private String fabricMspId;
    private String smartCaStatus;
}
