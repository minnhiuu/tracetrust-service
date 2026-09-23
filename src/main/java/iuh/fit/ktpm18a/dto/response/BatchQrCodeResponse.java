package iuh.fit.ktpm18a.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchQrCodeResponse {
    private String id;
    private String batchId;
    private String traceUrl;
    private String qrCodeImageBase64;
    private String qrCodeDataUrl;
    private String statusAtGeneration;
    private String generatedByMspId;
    private Instant generatedAt;
}
