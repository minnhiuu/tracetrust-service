package iuh.fit.ktpm18a.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BatchDetailResponse {
    private String batchId;
    private String farmOrgId;
    private String farmOrgCode;
    private String farmOrgName;
    private String species;
    private String breed;
    private String headCount;
    private String productionArea;
    private String penCode;
    private String feedProgram;
    private String certificate;
    private String expectedShippingDate;
    private String initialHealthNote;
}
