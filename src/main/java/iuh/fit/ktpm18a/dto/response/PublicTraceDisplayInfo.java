package iuh.fit.ktpm18a.dto.response;

import iuh.fit.ktpm18a.entity.InspectionRequestStatus;
import iuh.fit.ktpm18a.entity.OrganizationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicTraceDisplayInfo {
    private String productName;
    private String traceCode;
    private String species;
    private String breed;
    private String quantity;
    private String productionArea;
    private String penCode;
    private String lotCode;
    private String packageDate;
    private String expiryDate;
    private String storageCondition;
    private String feedProgram;
    private String initialHealthNote;
    private List<String> certificates;

    private String producerCode;
    private String producerName;
    private OrganizationType producerType;
    private String producerAddress;

    private String veterinaryOrgCode;
    private String veterinaryOrgName;
    private String transportOrgCode;
    private String transportOrgName;
    private String transportOrgAddress;
    private String slaughterOrgCode;
    private String slaughterOrgName;
    private String slaughterOrgAddress;
    private String wholesaleOrgCode;
    private String wholesaleOrgName;
    private String wholesaleOrgAddress;
    private String retailOrgCode;
    private String retailOrgName;
    private String retailOrgAddress;
    private String currentOwnerCode;
    private String currentOwnerName;
    private String currentOwnerAddress;
    private InspectionRequestStatus inspectionStatus;
    private String healthResult;
    private String meatInspectionResult;
    private String healthApprovedAt;
    private String meatInspectedAt;
    private boolean chainExited;
    private String chainExitReason;
    private String externalBuyerName;
    private String externalBuyerTaxCode;
    private String externalSaleAt;
    private String statusBeforeExternalSale;
}
