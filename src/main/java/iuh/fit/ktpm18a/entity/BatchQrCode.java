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
@Document(collection = "batch_qr_codes")
public class BatchQrCode extends BaseEntity {

    @Indexed(unique = true)
    private String batchId;

    private String traceUrl;
    private String qrCodeImageBase64;
    private String qrCodeDataUrl;
    private String statusAtGeneration;
    private String generatedByMspId;
    private Instant generatedAt;
}
