package iuh.fit.ktpm18a.dto.response;

import iuh.fit.ktpm18a.entity.ContractStatus;
import iuh.fit.ktpm18a.entity.ContractType;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class SupplyContractResponse {
    private String id;
    private String contractCode;
    private String batchId;
    private ContractType contractType;
    private String fromOrgId;
    private String fromOrgCode;
    private String fromOrgName;
    private String fromMspId;
    private String toOrgId;
    private String toOrgCode;
    private String toOrgName;
    private String toMspId;
    private String transportOrgId;
    private String transportOrgCode;
    private String transportOrgName;
    private String transportMspId;
    private boolean externalCounterparty;
    private String externalCounterpartyName;
    private String externalCounterpartyTaxCode;
    private String externalCounterpartyAddress;
    private String externalCounterpartyRepresentative;
    private String externalCounterpartyPhone;
    private String externalCounterpartyEmail;
    private ContractStatus contractStatus;
    private Map<String, Object> terms;
    private String contractHash;
    private boolean requiresPaperDocument;
    private String createdByEmail;
    private Instant issuedAt;
    private Instant activatedAt;
    private Instant completedAt;
    private Instant cancelledAt;
    private String cancellationReason;
    private List<ContractDocumentResponse> documents;
    private List<ContractSignatureResponse> signatures;
    private List<ContractLedgerEventResponse> ledgerEvents;
}
