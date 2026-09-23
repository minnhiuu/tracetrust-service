package iuh.fit.ktpm18a.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrganizationOptionResponse {
    private String id;
    private String code;
    private String name;
    private String type;
    private String fabricMspId;
}
