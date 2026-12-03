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
@Document(collection = "external_sale_records")
public class ExternalSaleRecord extends BaseEntity {
    @Indexed
    private String contractId;
    @Indexed
    private String batchId;
    private ContractType contractType;
    private String statusBeforeExit;
    private String exitStatus;
    private String exitReason;
    private String externalBuyerName;
    private String externalBuyerTaxCode;
    private String externalBuyerAddress;
    private String externalBuyerRepresentative;
    private String externalBuyerPhone;
    private String externalBuyerEmail;
    private String sellerOrgId;
    private String sellerOrgCode;
    private String sellerOrgName;
    private String sellerMspId;
    private String soldByAccountId;
    private String soldByEmail;
    private String signatureTransactionId;
    private Instant exitedAt;
}
