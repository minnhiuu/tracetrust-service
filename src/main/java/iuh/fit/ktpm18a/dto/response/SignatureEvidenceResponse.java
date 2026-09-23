package iuh.fit.ktpm18a.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class SignatureEvidenceResponse {
    private String transactionId;
    private String provider;
    private String signaturePurpose;
    private String action;
    private String batchId;
    private String signerAccountId;
    private String signerEmail;
    private String signerName;
    private String organizationId;
    private String organizationCode;
    private String organizationName;
    private String fabricMspId;
    private String businessPayloadHash;
    private String signatureHash;
    private String certificateSerial;
    private String certificateSubject;
    private String signatureStatus;
    private LocalDateTime signedTime;
}
