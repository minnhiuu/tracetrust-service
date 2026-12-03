package iuh.fit.ktpm18a.dto.request;

import iuh.fit.ktpm18a.entity.ContractType;
import lombok.Data;

import java.util.Map;

@Data
public class CreateSupplyContractRequest {
    private String contractCode;
    private String batchId;
    private ContractType contractType;
    private String toOrgId;
    private String transportOrgId;
    private boolean externalCounterparty;
    private String externalCounterpartyName;
    private String externalCounterpartyTaxCode;
    private String externalCounterpartyAddress;
    private String externalCounterpartyRepresentative;
    private String externalCounterpartyPhone;
    private String externalCounterpartyEmail;
    private boolean requiresPaperDocument;
    private Map<String, Object> terms;
}
