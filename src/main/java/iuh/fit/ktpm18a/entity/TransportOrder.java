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
@Document(collection = "transport_orders")
public class TransportOrder extends BaseEntity {
    @Indexed
    private String batchId;
    @Indexed
    private String contractId;

    @Indexed
    private String requestedByOrgId;
    private String requestedByOrgCode;
    private String requestedByOrgName;
    private String requestedByMspId;
    private String requestedByEmail;
    private Instant requestedAt;

    @Indexed
    private String assignedTransportOrgId;
    private String assignedTransportOrgCode;
    private String assignedTransportOrgName;
    private String assignedTransportMspId;

    @Indexed
    private String destinationOrgId;
    private String destinationOrgCode;
    private String destinationOrgName;
    private String destinationMspId;
    private TransportDestinationType destinationType;

    private TransportOrderStatus orderStatus;
    private String transportInfo;
    private String acceptedByEmail;
    private Instant acceptedAt;
    private String deliveredByEmail;
    private Instant deliveredAt;
}
