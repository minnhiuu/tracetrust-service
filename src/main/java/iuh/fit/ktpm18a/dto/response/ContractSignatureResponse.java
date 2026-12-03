package iuh.fit.ktpm18a.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class ContractSignatureResponse {
    private String id;
    private String contractId;
    private String batchId;
    private String signerEmail;
    private String signerOrgCode;
    private String signerOrgName;
    private String signerMspId;
    private String signatureTransactionId;
    private String signedPayloadHash;
    private Instant signedAt;
}
