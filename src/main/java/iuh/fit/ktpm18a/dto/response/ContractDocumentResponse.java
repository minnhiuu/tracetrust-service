package iuh.fit.ktpm18a.dto.response;

import iuh.fit.ktpm18a.entity.ContractDocumentType;
import iuh.fit.ktpm18a.entity.ContractDocumentVerificationStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class ContractDocumentResponse {
    private String id;
    private String contractId;
    private String batchId;
    private ContractDocumentType documentType;
    private String originalFileName;
    private String contentType;
    private long fileSize;
    private String fileHash;
    private String uploadedByEmail;
    private String uploadedByOrgCode;
    private String uploadedByMspId;
    private ContractDocumentVerificationStatus verificationStatus;
    private String verifiedByEmail;
    private String verifiedByMspId;
    private Instant uploadedAt;
    private Instant verifiedAt;
    private String rejectionReason;
}
