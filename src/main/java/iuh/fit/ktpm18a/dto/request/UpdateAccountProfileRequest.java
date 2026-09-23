package iuh.fit.ktpm18a.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAccountProfileRequest {
    private String fullName;
    private String phone;
    private String employeeId;
}
