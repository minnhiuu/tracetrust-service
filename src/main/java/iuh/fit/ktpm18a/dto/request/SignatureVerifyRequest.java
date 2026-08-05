package iuh.fit.ktpm18a.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignatureVerifyRequest {
    
    @NotBlank(message = "TRANSACTION_ID_REQUIRED")
    private String transactionId;
}
