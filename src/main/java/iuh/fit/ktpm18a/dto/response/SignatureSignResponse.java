package iuh.fit.ktpm18a.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignatureSignResponse {
    private String transactionId;
    private String hash;
    private String signature;
    private String certificate;
    private LocalDateTime signedTime;
    private String downloadUrl;
}
