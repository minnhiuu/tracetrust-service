package iuh.fit.ktpm18a.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Document(collection = "batch_details")
public class BatchDetail extends BaseEntity {
    @Indexed(unique = true)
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
