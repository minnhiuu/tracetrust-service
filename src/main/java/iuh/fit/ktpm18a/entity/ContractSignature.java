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
@Document(collection = "contract_signatures")
public class ContractSignature extends BaseEntity {
    @Indexed
    private String contractId;
    @Indexed
    private String batchId;
    private String signerAccountId;
    private String signerEmail;
    @Indexed
    private String signerOrgId;
    private String signerOrgCode;
    private String signerOrgName;
    private String signerMspId;
    private String signatureTransactionId;
    private String signedPayloadHash;
    private Instant signedAt;
}
