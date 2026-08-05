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
public class SignatureSignRequest {
    
    @NotBlank(message = "SIGNER_NAME_REQUIRED")
    private String signerName;

    @NotBlank(message = "DOCUMENT_TITLE_REQUIRED")
    private String documentTitle;

    @NotBlank(message = "CONTENT_REQUIRED")
    private String content;
}
