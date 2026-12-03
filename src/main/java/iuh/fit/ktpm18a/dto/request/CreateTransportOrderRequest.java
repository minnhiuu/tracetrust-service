package iuh.fit.ktpm18a.dto.request;

import iuh.fit.ktpm18a.entity.TransportDestinationType;
import lombok.Data;

@Data
public class CreateTransportOrderRequest {
    private String batchId;
    private String contractId;
    private String assignedTransportOrgId;
    private String destinationOrgId;
    private TransportDestinationType destinationType;
    private String transportInfo;
}
