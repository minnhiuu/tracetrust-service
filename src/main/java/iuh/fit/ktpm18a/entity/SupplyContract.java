package iuh.fit.ktpm18a.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Document(collection = "supply_contracts")
public class SupplyContract extends BaseEntity {
    @Indexed(unique = true)
    private String contractCode;

    @Indexed
    private String batchId;

    @Indexed
    private ContractType contractType;

    @Indexed
    private String fromOrgId;
    private String fromOrgCode;
    private String fromOrgName;
    private String fromMspId;

    @Indexed
    private String toOrgId;
    private String toOrgCode;
    private String toOrgName;
    private String toMspId;

    @Indexed
    private String transportOrgId;
    private String transportOrgCode;
    private String transportOrgName;
    private String transportMspId;

    @Indexed
    private boolean externalCounterparty;
    private String externalCounterpartyName;
    private String externalCounterpartyTaxCode;
    private String externalCounterpartyAddress;
    private String externalCounterpartyRepresentative;
    private String externalCounterpartyPhone;
    private String externalCounterpartyEmail;

    @Indexed
    private ContractStatus contractStatus;
    private Map<String, Object> terms;
    private String contractHash;
    private boolean requiresPaperDocument;
    private String createdByAccountId;
    private String createdByEmail;
    private Instant issuedAt;
    private Instant activatedAt;
    private Instant completedAt;
    private Instant cancelledAt;
    private String cancellationReason;
}
