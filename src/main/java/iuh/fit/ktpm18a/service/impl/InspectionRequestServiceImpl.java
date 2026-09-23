package iuh.fit.ktpm18a.service.impl;

import iuh.fit.ktpm18a.dto.response.InspectionRequestResponse;
import iuh.fit.ktpm18a.dto.response.OrganizationOptionResponse;
import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.entity.InspectionRequest;
import iuh.fit.ktpm18a.entity.InspectionRequestStatus;
import iuh.fit.ktpm18a.entity.InspectionRequestType;
import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.entity.OrganizationType;
import iuh.fit.ktpm18a.exception.AppException;
import iuh.fit.ktpm18a.exception.ErrorCode;
import iuh.fit.ktpm18a.repository.InspectionRequestRepository;
import iuh.fit.ktpm18a.repository.OrganizationRepository;
import iuh.fit.ktpm18a.service.FabricAccessService;
import iuh.fit.ktpm18a.service.FabricBatchService;
import iuh.fit.ktpm18a.service.InspectionRequestService;
import lombok.RequiredArgsConstructor;
import org.hyperledger.fabric.client.GatewayException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InspectionRequestServiceImpl implements InspectionRequestService {

    private static final String FARM_MSP_ID = "FarmOrgMSP";
    private static final String SLAUGHTER_MSP_ID = "SlaughterOrgMSP";
    private static final String VETERINARY_MSP_ID = "VeterinaryOrgMSP";
    private static final String REGULATOR_MSP_ID = "RegulatorOrgMSP";

    private final InspectionRequestRepository inspectionRequestRepository;
    private final OrganizationRepository organizationRepository;
    private final FabricAccessService fabricAccessService;
    private final FabricBatchService fabricBatchService;

    @Override
    public List<OrganizationOptionResponse> getVeterinaryOrganizations() {
        return organizationRepository.findByTypeOrderByNameAsc(OrganizationType.VETERINARY).stream()
                .map(this::toOrganizationOption)
                .toList();
    }

    @Override
    public InspectionRequestResponse requestInspection(
            String batchId,
            String veterinaryOrganizationId,
            String veterinaryMspId,
            InspectionRequestType type,
            String targetOrgId,
            String note
    ) throws GatewayException {
        InspectionRequestType requestType = type == null ? InspectionRequestType.HEALTH_INSPECTION : type;
        String requesterMspId = requestType == InspectionRequestType.MEAT_INSPECTION
                ? fabricAccessService.requireCurrentOrg(SLAUGHTER_MSP_ID)
                : fabricAccessService.requireCurrentOrg(FARM_MSP_ID);
        Account account = fabricAccessService.currentAccount();
        Organization requesterOrganization = fabricAccessService.currentOrganization();
        Organization targetOrganization = resolveTargetOrganization(targetOrgId, requesterOrganization);
        Organization veterinaryOrganization = resolveVeterinaryOrganization(veterinaryOrganizationId, veterinaryMspId)
                .orElseThrow(() -> new AppException(ErrorCode.INSPECTION_VETERINARY_INVALID));

        fabricBatchService.getBatch(requesterMspId, batchId);

        InspectionRequest request = inspectionRequestRepository.findTopByBatchIdOrderByRequestedAtDesc(batchId)
                .orElseGet(InspectionRequest::new);
        request.setBatchId(batchId);
        request.setType(requestType);
        request.setRequesterOrgId(requesterOrganization.getId());
        request.setRequesterOrgCode(requesterOrganization.getCode());
        request.setRequesterOrgName(requesterOrganization.getName());
        request.setRequesterMspId(requesterMspId);
        request.setTargetOrgId(targetOrganization.getId());
        request.setTargetOrgCode(targetOrganization.getCode());
        request.setTargetOrgName(targetOrganization.getName());
        request.setTargetMspId(targetOrganization.getFabricMspId());
        if (requestType == InspectionRequestType.HEALTH_INSPECTION) {
            request.setFarmOrgId(requesterOrganization.getId());
            request.setFarmOrgCode(requesterOrganization.getCode());
            request.setFarmMspId(requesterMspId);
        }
        request.setRequestedByEmail(account.getEmail());
        request.setRequestedAt(Instant.now());
        request.setRequestNote(note);
        request.setVeterinaryOrganizationId(veterinaryOrganization.getId());
        request.setVeterinaryOrgCode(veterinaryOrganization.getCode());
        request.setVeterinaryOrgName(veterinaryOrganization.getName());
        request.setVeterinaryMspId(veterinaryOrganization.getFabricMspId());
        request.setInspectionStatus(InspectionRequestStatus.PENDING);
        clearDecisions(request);

        return toResponse(inspectionRequestRepository.save(request));
    }

    @Override
    public Optional<InspectionRequestResponse> getLatestByBatchId(String batchId) {
        return inspectionRequestRepository.findTopByBatchIdOrderByRequestedAtDesc(batchId)
                .map(this::toResponse);
    }

    @Override
    public List<InspectionRequestResponse> getVisibleRequests() {
        String currentMspId = fabricAccessService.currentFabricMspId();
        if (REGULATOR_MSP_ID.equals(currentMspId)) {
            return inspectionRequestRepository.findAll().stream()
                    .map(this::toResponse)
                    .toList();
        }
        Organization currentOrganization = fabricAccessService.currentOrganization();
        if (VETERINARY_MSP_ID.equals(currentMspId)) {
            return inspectionRequestRepository
                    .findByVeterinaryOrganizationIdOrderByRequestedAtDesc(currentOrganization.getId()).stream()
                    .map(this::toResponse)
                    .toList();
        }
        if (FARM_MSP_ID.equals(currentMspId) || SLAUGHTER_MSP_ID.equals(currentMspId)) {
            return inspectionRequestRepository.findByRequesterOrgIdOrderByRequestedAtDesc(currentOrganization.getId()).stream()
                    .map(this::toResponse)
                    .toList();
        }
        return List.of();
    }

    @Override
    public void requireAssignedVeterinary(String batchId) {
        fabricAccessService.requireCurrentOrg(VETERINARY_MSP_ID);
        Organization currentOrganization = fabricAccessService.currentOrganization();
        InspectionRequest request = latestOrThrow(batchId);
        if (request.getVeterinaryOrganizationId() != null
                && !currentOrganization.getId().equals(request.getVeterinaryOrganizationId())) {
            throw new AppException(ErrorCode.INSPECTION_VETERINARY_NOT_ASSIGNED);
        }
    }

    @Override
    public InspectionRequestResponse recordHealthDecision(String batchId, String result) {
        requireAssignedVeterinary(batchId);
        Account account = fabricAccessService.currentAccount();
        Organization organization = fabricAccessService.currentOrganization();
        InspectionRequest request = latestOrThrow(batchId);
        request.setHealthResult(result);
        request.setHealthApprovedByEmail(account.getEmail());
        request.setHealthApprovedByOrgCode(organization.getCode());
        request.setHealthApprovedByMspId(organization.getFabricMspId());
        request.setHealthApprovedAt(Instant.now());
        request.setInspectionStatus("PASS".equalsIgnoreCase(result)
                ? InspectionRequestStatus.HEALTH_APPROVED
                : InspectionRequestStatus.HEALTH_REJECTED);
        return toResponse(inspectionRequestRepository.save(request));
    }

    @Override
    public InspectionRequestResponse recordMeatInspectionDecision(String batchId, String result) {
        requireAssignedVeterinary(batchId);
        Account account = fabricAccessService.currentAccount();
        Organization organization = fabricAccessService.currentOrganization();
        InspectionRequest request = latestOrThrow(batchId);
        request.setMeatInspectionResult(result);
        request.setMeatInspectedByEmail(account.getEmail());
        request.setMeatInspectedByOrgCode(organization.getCode());
        request.setMeatInspectedByMspId(organization.getFabricMspId());
        request.setMeatInspectedAt(Instant.now());
        request.setInspectionStatus("PASS".equalsIgnoreCase(result)
                ? InspectionRequestStatus.MEAT_APPROVED
                : InspectionRequestStatus.MEAT_REJECTED);
        return toResponse(inspectionRequestRepository.save(request));
    }

    private InspectionRequest latestOrThrow(String batchId) {
        return inspectionRequestRepository.findTopByBatchIdOrderByRequestedAtDesc(batchId)
                .orElseThrow(() -> new AppException(ErrorCode.INSPECTION_REQUEST_NOT_FOUND));
    }

    private void clearDecisions(InspectionRequest request) {
        request.setHealthResult(null);
        request.setHealthApprovedByEmail(null);
        request.setHealthApprovedByOrgCode(null);
        request.setHealthApprovedByMspId(null);
        request.setHealthApprovedAt(null);
        request.setMeatInspectionResult(null);
        request.setMeatInspectedByEmail(null);
        request.setMeatInspectedByOrgCode(null);
        request.setMeatInspectedByMspId(null);
        request.setMeatInspectedAt(null);
    }

    private Optional<Organization> resolveVeterinaryOrganization(String organizationId, String mspId) {
        if (organizationId != null && !organizationId.isBlank()) {
            return organizationRepository.findById(organizationId)
                    .filter(organization -> organization.getType() == OrganizationType.VETERINARY);
        }
        if (mspId != null && !mspId.isBlank()) {
            return organizationRepository.findFirstByFabricMspId(mspId)
                    .filter(organization -> organization.getType() == OrganizationType.VETERINARY);
        }
        return Optional.empty();
    }

    private Organization resolveTargetOrganization(String targetOrgId, Organization fallback) {
        if (targetOrgId == null || targetOrgId.isBlank()) {
            return fallback;
        }
        return organizationRepository.findById(targetOrgId).orElse(fallback);
    }

    private OrganizationOptionResponse toOrganizationOption(Organization organization) {
        return OrganizationOptionResponse.builder()
                .id(organization.getId())
                .code(organization.getCode())
                .name(organization.getName())
                .type(organization.getType() == null ? null : organization.getType().name())
                .fabricMspId(organization.getFabricMspId())
                .build();
    }

    private InspectionRequestResponse toResponse(InspectionRequest request) {
        return InspectionRequestResponse.builder()
                .id(request.getId())
                .batchId(request.getBatchId())
                .type(request.getType())
                .requesterOrgId(request.getRequesterOrgId())
                .requesterOrgCode(request.getRequesterOrgCode())
                .requesterOrgName(request.getRequesterOrgName())
                .requesterMspId(request.getRequesterMspId())
                .targetOrgId(request.getTargetOrgId())
                .targetOrgCode(request.getTargetOrgCode())
                .targetOrgName(request.getTargetOrgName())
                .targetMspId(request.getTargetMspId())
                .farmOrgId(request.getFarmOrgId())
                .farmOrgCode(request.getFarmOrgCode())
                .farmMspId(request.getFarmMspId())
                .requestedByEmail(request.getRequestedByEmail())
                .requestedAt(request.getRequestedAt())
                .requestNote(request.getRequestNote())
                .veterinaryOrganizationId(request.getVeterinaryOrganizationId())
                .veterinaryOrgCode(request.getVeterinaryOrgCode())
                .veterinaryOrgName(request.getVeterinaryOrgName())
                .veterinaryMspId(request.getVeterinaryMspId())
                .inspectionStatus(request.getInspectionStatus())
                .healthResult(request.getHealthResult())
                .healthApprovedByEmail(request.getHealthApprovedByEmail())
                .healthApprovedByOrgCode(request.getHealthApprovedByOrgCode())
                .healthApprovedByMspId(request.getHealthApprovedByMspId())
                .healthApprovedAt(request.getHealthApprovedAt())
                .meatInspectionResult(request.getMeatInspectionResult())
                .meatInspectedByEmail(request.getMeatInspectedByEmail())
                .meatInspectedByOrgCode(request.getMeatInspectedByOrgCode())
                .meatInspectedByMspId(request.getMeatInspectedByMspId())
                .meatInspectedAt(request.getMeatInspectedAt())
                .build();
    }
}
