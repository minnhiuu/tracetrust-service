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
@Document(collection = "batch_indexes")
public class BatchIndex extends BaseEntity {
    @Indexed(unique = true)
    private String batchId;
    private String firstSeenByMspId;
    private String lastSeenByMspId;
    private Instant firstSeenAt;
    private Instant lastSeenAt;
}
