package iuh.fit.ktpm18a.service;

import iuh.fit.ktpm18a.dto.response.InspectionRequestResponse;
import iuh.fit.ktpm18a.dto.response.OrganizationOptionResponse;
import iuh.fit.ktpm18a.entity.InspectionRequestType;
import org.hyperledger.fabric.client.GatewayException;

import java.util.List;
import java.util.Optional;

public interface InspectionRequestService {
    List<OrganizationOptionResponse> getVeterinaryOrganizations();
    InspectionRequestResponse requestInspection(
            String batchId,
            String veterinaryOrganizationId,
            String veterinaryMspId,
            InspectionRequestType type,
            String targetOrgId,
            String note
    ) throws GatewayException;
    Optional<InspectionRequestResponse> getLatestByBatchId(String batchId);
    List<InspectionRequestResponse> getVisibleRequests();
    void requireAssignedVeterinary(String batchId);
    InspectionRequestResponse recordHealthDecision(String batchId, String result);
    InspectionRequestResponse recordMeatInspectionDecision(String batchId, String result);
}
