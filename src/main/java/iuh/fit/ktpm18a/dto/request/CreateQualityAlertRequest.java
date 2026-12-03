package iuh.fit.ktpm18a.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateQualityAlertRequest {
    @NotBlank(message = "QUALITY_ALERT_BATCH_REQUIRED")
    private String batchId;
    private String reporterName;
    private String reporterContact;
    private String purchaseLocation;
    private String issueCategory;
    @NotBlank(message = "QUALITY_ALERT_DESCRIPTION_REQUIRED")
    private String description;
}
