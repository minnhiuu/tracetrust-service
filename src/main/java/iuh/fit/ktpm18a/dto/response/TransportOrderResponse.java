package iuh.fit.ktpm18a.dto.response;

import iuh.fit.ktpm18a.entity.TransportDestinationType;
import iuh.fit.ktpm18a.entity.TransportOrderStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class TransportOrderResponse {
    private String id;
    private String batchId;
    private String contractId;
    private String requestedByOrgId;
    private String requestedByOrgCode;
    private String requestedByOrgName;
    private String requestedByMspId;
    private String requestedByEmail;
    private Instant requestedAt;
    private String assignedTransportOrgId;
    private String assignedTransportOrgCode;
    private String assignedTransportOrgName;
    private String assignedTransportMspId;
    private String destinationOrgId;
    private String destinationOrgCode;
    private String destinationOrgName;
    private String destinationMspId;
    private TransportDestinationType destinationType;
    private TransportOrderStatus status;
    private String transportInfo;
    private String acceptedByEmail;
    private Instant acceptedAt;
    private String deliveredByEmail;
    private Instant deliveredAt;
}
