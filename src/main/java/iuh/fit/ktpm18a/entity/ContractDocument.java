package iuh.fit.ktpm18a.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Document(collection = "contract_documents")
public class ContractDocument extends BaseEntity {
    @Indexed
    private String contractId;
    @Indexed
    private String batchId;
    private ContractDocumentType documentType;
    private String originalFileName;
    private String storedFileName;
    private String filePath;
    private String contentType;
    private long fileSize;
    private String fileHash;
    private String uploadedByAccountId;
    private String uploadedByEmail;
    private String uploadedByOrgId;
    private String uploadedByOrgCode;
    private String uploadedByMspId;
    private ContractDocumentVerificationStatus verificationStatus;
    private String verifiedByAccountId;
    private String verifiedByEmail;
    private String verifiedByOrgId;
    private String verifiedByMspId;
    private Instant uploadedAt;
    private Instant verifiedAt;
    private String rejectionReason;
}
