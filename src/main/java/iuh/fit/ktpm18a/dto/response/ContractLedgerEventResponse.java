package iuh.fit.ktpm18a.dto.response;

import iuh.fit.ktpm18a.entity.ContractLedgerEventType;
import iuh.fit.ktpm18a.entity.ContractLedgerSyncStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class ContractLedgerEventResponse {
    private String id;
    private String contractId;
    private String batchId;
    private ContractLedgerEventType eventType;
    private String payloadHash;
    private String actorEmail;
    private String actorOrgCode;
    private String actorMspId;
    private String signatureTransactionId;
    private String fabricTxId;
    private ContractLedgerSyncStatus syncStatus;
    private Instant occurredAt;
}
