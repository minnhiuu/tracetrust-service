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
@Document(collection = "contract_ledger_events")
public class ContractLedgerEvent extends BaseEntity {
    @Indexed
    private String contractId;
    @Indexed
    private String batchId;
    private ContractLedgerEventType eventType;
    private String eventPayloadJson;
    private String payloadHash;
    private String actorAccountId;
    private String actorEmail;
    private String actorOrgId;
    private String actorOrgCode;
    private String actorMspId;
    private String signatureTransactionId;
    private String fabricTxId;
    private ContractLedgerSyncStatus syncStatus;
    private Instant occurredAt;
}
