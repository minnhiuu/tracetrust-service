package iuh.fit.ktpm18a.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicTraceSummary {
    private String batchId;
    private String status;
    private String animalType;
    private String quantity;
    private String farmId;
    private String currentOwner;
    private String createdAt;
    private String updatedAt;
    private String healthRecord;
    private String veterinaryResult;
    private String inspectionResult;
    private String inspectionRequestedByEmail;
    private String inspectionFarmOrgCode;
    private String assignedVeterinaryOrgCode;
    private String assignedVeterinaryOrgName;
    private String assignedVeterinaryMspId;
    private String healthApprovedByEmail;
    private String healthApprovedAt;
    private String meatInspectedByEmail;
    private String meatInspectedAt;
    private String transportInfo;
    private String slaughterId;
    private String slaughterInfo;
    private String packageInfo;
    private String wholesaleId;
    private String retailId;
    private String recallReason;
    private boolean chainExited;
    private String chainExitReason;
    private String externalBuyerName;
    private String externalBuyerTaxCode;
    private String externalSaleContractId;
    private String externalSaleAt;
    private String statusBeforeExternalSale;
}
