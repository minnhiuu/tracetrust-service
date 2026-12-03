package iuh.fit.ktpm18a.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import iuh.fit.ktpm18a.dto.response.PublicTraceDisplayInfo;
import iuh.fit.ktpm18a.dto.response.PublicTraceHistoryEntry;
import iuh.fit.ktpm18a.dto.response.PublicTraceResponse;
import iuh.fit.ktpm18a.dto.response.PublicTraceSummary;
import iuh.fit.ktpm18a.entity.BatchDetail;
import iuh.fit.ktpm18a.entity.ExternalSaleRecord;
import iuh.fit.ktpm18a.entity.InspectionRequest;
import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.exception.AppException;
import iuh.fit.ktpm18a.exception.ErrorCode;
import iuh.fit.ktpm18a.repository.BatchDetailRepository;
import iuh.fit.ktpm18a.repository.ExternalSaleRecordRepository;
import iuh.fit.ktpm18a.repository.InspectionRequestRepository;
import iuh.fit.ktpm18a.repository.OrganizationRepository;
import iuh.fit.ktpm18a.service.FabricBatchService;
import iuh.fit.ktpm18a.service.PublicTraceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hyperledger.fabric.client.GatewayException;
import org.hyperledger.fabric.protos.gateway.ErrorDetail;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PublicTraceServiceImpl implements PublicTraceService {

    private static final String STATUS_RECEIVED_AT_SLAUGHTER = "RECEIVED_AT_SLAUGHTER";
    private static final String STATUS_RECEIVED_BY_WHOLESALE = "RECEIVED_BY_WHOLESALE";
    private static final String STATUS_RECEIVED_BY_RETAIL = "RECEIVED_BY_RETAIL";
    private static final String STATUS_SOLD_EXTERNAL = "SOLD_EXTERNAL";

    private final FabricBatchService fabricBatchService;
    private final InspectionRequestRepository inspectionRequestRepository;
    private final BatchDetailRepository batchDetailRepository;
    private final ExternalSaleRecordRepository externalSaleRecordRepository;
    private final OrganizationRepository organizationRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${fabric.public-read-msp-id:FarmOrgMSP}")
    private String publicReadMspId;

    @Override
    public PublicTraceResponse traceBatch(String batchId) {
        try {
            JsonNode batch = objectMapper.readTree(fabricBatchService.getBatch(publicReadMspId, batchId));
            JsonNode historyNode = objectMapper.readTree(fabricBatchService.getBatchHistory(publicReadMspId, batchId));
            List<PublicTraceHistoryEntry> history = toPublicHistory(historyNode);
            ExternalSaleRecord externalSaleRecord = externalSaleRecordRepository
                    .findTopByBatchIdOrderByExitedAtDesc(batchId)
                    .orElse(null);
            if (externalSaleRecord != null) {
                history.add(toExternalSaleHistory(externalSaleRecord));
            }
            JsonNode publicBatch = sanitizeBatch(batch, externalSaleRecord);
            BatchDetail batchDetail = batchDetailRepository.findByBatchId(batchId).orElse(null);
            InspectionRequest inspectionRequest = inspectionRequestRepository
                    .findTopByBatchIdOrderByRequestedAtDesc(batchId)
                    .orElse(null);
            Organization producer = findProducer(publicBatch, batchDetail).orElse(null);

            return PublicTraceResponse.builder()
                    .summary(toSummary(publicBatch, history, inspectionRequest, externalSaleRecord))
                    .batch(toMap(publicBatch))
                    .history(history)
                    .display(toDisplayInfo(publicBatch, history, batchDetail, inspectionRequest, producer, externalSaleRecord))
                    .build();
        } catch (GatewayException e) {
            if (isBatchNotFound(e)) {
                throw new AppException(ErrorCode.BATCH_NOT_FOUND);
            }

            log.warn("Unable to read public trace data for batch {}: {}", batchId, e.getMessage());
            throw new AppException(ErrorCode.TRACE_DATA_UNAVAILABLE);
        } catch (JsonProcessingException e) {
            log.warn("Unable to parse public trace data for batch {}: {}", batchId, e.getMessage());
            throw new AppException(ErrorCode.TRACE_DATA_UNAVAILABLE);
        }
    }

    private List<PublicTraceHistoryEntry> toPublicHistory(JsonNode historyNode) {
        List<PublicTraceHistoryEntry> history = new ArrayList<>();
        if (historyNode == null || !historyNode.isArray()) {
            return history;
        }

        for (JsonNode record : historyNode) {
            JsonNode value = record.path("value");
            history.add(PublicTraceHistoryEntry.builder()
                    .timestamp(text(record, "timestamp"))
                    .deleted(record.path("deleted").asBoolean(false))
                    .status(text(value, "status"))
                    .currentOwner(text(value, "currentOwner"))
                    .veterinaryResult(text(value, "veterinaryResult"))
                    .inspectionResult(text(value, "inspectionResult"))
                    .transportInfo(text(value, "transportInfo"))
                    .slaughterInfo(text(value, "slaughterInfo"))
                    .packageInfo(text(value, "packageInfo"))
                    .recallReason(text(value, "recallReason"))
                    .build());
        }

        return history;
    }

    private PublicTraceHistoryEntry toExternalSaleHistory(ExternalSaleRecord externalSaleRecord) {
        return PublicTraceHistoryEntry.builder()
                .timestamp(externalSaleRecord.getExitedAt() != null ? externalSaleRecord.getExitedAt().toString() : null)
                .deleted(false)
                .status(STATUS_SOLD_EXTERNAL)
                .currentOwner(externalSaleRecord.getExternalBuyerName())
                .externalBuyerName(externalSaleRecord.getExternalBuyerName())
                .chainExitReason(externalSaleRecord.getExitReason())
                .build();
    }

    private JsonNode sanitizeBatch(JsonNode batch, ExternalSaleRecord externalSaleRecord) {
        ObjectNode publicBatch = batch.deepCopy();
        publicBatch.remove("currentOwnerMsp");
        if (externalSaleRecord != null) {
            publicBatch.put("statusBeforeExternalSale", text(batch, "status"));
            publicBatch.put("status", STATUS_SOLD_EXTERNAL);
            publicBatch.put("currentOwner", externalSaleRecord.getExternalBuyerName());
            if (externalSaleRecord.getExitedAt() != null) {
                publicBatch.put("updatedAt", externalSaleRecord.getExitedAt().toString());
            }
        }
        return publicBatch;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> toMap(JsonNode node) {
        return objectMapper.convertValue(node, Map.class);
    }

    private PublicTraceSummary toSummary(
            JsonNode batch,
            List<PublicTraceHistoryEntry> history,
            InspectionRequest inspectionRequest,
            ExternalSaleRecord externalSaleRecord
    ) {
        return PublicTraceSummary.builder()
                .batchId(text(batch, "batchId"))
                .status(text(batch, "status"))
                .animalType(text(batch, "animalType"))
                .quantity(text(batch, "quantity"))
                .farmId(text(batch, "farmId"))
                .currentOwner(text(batch, "currentOwner"))
                .createdAt(text(batch, "createdAt"))
                .updatedAt(text(batch, "updatedAt"))
                .healthRecord(text(batch, "healthRecord"))
                .veterinaryResult(text(batch, "veterinaryResult"))
                .inspectionResult(text(batch, "inspectionResult"))
                .inspectionRequestedByEmail(inspectionRequest != null ? inspectionRequest.getRequestedByEmail() : null)
                .inspectionFarmOrgCode(inspectionRequest != null ? inspectionRequest.getFarmOrgCode() : null)
                .assignedVeterinaryOrgCode(inspectionRequest != null ? inspectionRequest.getVeterinaryOrgCode() : null)
                .assignedVeterinaryOrgName(inspectionRequest != null ? inspectionRequest.getVeterinaryOrgName() : null)
                .assignedVeterinaryMspId(inspectionRequest != null ? inspectionRequest.getVeterinaryMspId() : null)
                .healthApprovedByEmail(inspectionRequest != null ? inspectionRequest.getHealthApprovedByEmail() : null)
                .healthApprovedAt(inspectionRequest != null && inspectionRequest.getHealthApprovedAt() != null
                        ? inspectionRequest.getHealthApprovedAt().toString()
                        : null)
                .meatInspectedByEmail(inspectionRequest != null ? inspectionRequest.getMeatInspectedByEmail() : null)
                .meatInspectedAt(inspectionRequest != null && inspectionRequest.getMeatInspectedAt() != null
                        ? inspectionRequest.getMeatInspectedAt().toString()
                        : null)
                .transportInfo(text(batch, "transportInfo"))
                .slaughterId(ownerAt(history, STATUS_RECEIVED_AT_SLAUGHTER))
                .slaughterInfo(text(batch, "slaughterInfo"))
                .packageInfo(text(batch, "packageInfo"))
                .wholesaleId(ownerAt(history, STATUS_RECEIVED_BY_WHOLESALE))
                .retailId(ownerAt(history, STATUS_RECEIVED_BY_RETAIL))
                .recallReason(text(batch, "recallReason"))
                .chainExited(externalSaleRecord != null)
                .chainExitReason(externalSaleRecord != null ? externalSaleRecord.getExitReason() : null)
                .externalBuyerName(externalSaleRecord != null ? externalSaleRecord.getExternalBuyerName() : null)
                .externalBuyerTaxCode(externalSaleRecord != null ? externalSaleRecord.getExternalBuyerTaxCode() : null)
                .externalSaleContractId(externalSaleRecord != null ? externalSaleRecord.getContractId() : null)
                .externalSaleAt(externalSaleRecord != null && externalSaleRecord.getExitedAt() != null
                        ? externalSaleRecord.getExitedAt().toString()
                        : null)
                .statusBeforeExternalSale(externalSaleRecord != null ? externalSaleRecord.getStatusBeforeExit() : null)
                .build();
    }

    private String ownerAt(List<PublicTraceHistoryEntry> history, String status) {
        return history.stream()
                .filter(entry -> status.equals(entry.getStatus()))
                .map(PublicTraceHistoryEntry::getCurrentOwner)
                .filter(owner -> owner != null && !owner.isBlank())
                .findFirst()
                .orElse(null);
    }

    private Optional<Organization> findProducer(JsonNode batch, BatchDetail batchDetail) {
        if (batchDetail != null) {
            if (hasText(batchDetail.getFarmOrgId())) {
                Optional<Organization> byId = organizationRepository.findById(batchDetail.getFarmOrgId());
                if (byId.isPresent()) {
                    return byId;
                }
            }
            if (hasText(batchDetail.getFarmOrgCode())) {
                Optional<Organization> byCode = organizationRepository.findByCode(batchDetail.getFarmOrgCode());
                if (byCode.isPresent()) {
                    return byCode;
                }
            }
        }

        String farmId = text(batch, "farmId");
        return hasText(farmId) ? organizationRepository.findByCode(farmId) : Optional.empty();
    }

    private PublicTraceDisplayInfo toDisplayInfo(
            JsonNode batch,
            List<PublicTraceHistoryEntry> history,
            BatchDetail batchDetail,
            InspectionRequest inspectionRequest,
            Organization producer,
            ExternalSaleRecord externalSaleRecord
    ) {
        String packageDate = timestampAt(history, "PACKAGED");
        String species = firstText(batchDetail != null ? batchDetail.getSpecies() : null, text(batch, "animalType"));
        String certificate = batchDetail != null ? batchDetail.getCertificate() : null;
        String transportCode = ownerAtAny(
                history,
                "IN_TRANSPORT_TO_SLAUGHTER",
                "DELIVERED_TO_SLAUGHTER",
                "IN_TRANSPORT_TO_RETAIL",
                "DELIVERED_TO_RETAIL"
        );
        String slaughterCode = ownerAt(history, STATUS_RECEIVED_AT_SLAUGHTER);
        String wholesaleCode = ownerAt(history, STATUS_RECEIVED_BY_WHOLESALE);
        String retailCode = ownerAt(history, STATUS_RECEIVED_BY_RETAIL);
        String currentOwnerCode = text(batch, "currentOwner");
        Organization transport = findOrganizationByCode(transportCode).orElse(null);
        Organization slaughter = findOrganizationByCode(slaughterCode).orElse(null);
        Organization wholesale = findOrganizationByCode(wholesaleCode).orElse(null);
        Organization retail = findOrganizationByCode(retailCode).orElse(null);
        Organization currentOwner = findOrganizationByCode(currentOwnerCode).orElse(null);

        return PublicTraceDisplayInfo.builder()
                .productName(null)
                .traceCode(text(batch, "batchId"))
                .species(species)
                .breed(batchDetail != null ? batchDetail.getBreed() : null)
                .quantity(firstText(batchDetail != null ? batchDetail.getHeadCount() : null, text(batch, "quantity")))
                .productionArea(batchDetail != null ? batchDetail.getProductionArea() : null)
                .penCode(batchDetail != null ? batchDetail.getPenCode() : null)
                .lotCode(batchDetail != null ? batchDetail.getPenCode() : null)
                .packageDate(packageDate)
                .expiryDate(null)
                .storageCondition(null)
                .feedProgram(batchDetail != null ? batchDetail.getFeedProgram() : null)
                .initialHealthNote(batchDetail != null ? batchDetail.getInitialHealthNote() : null)
                .certificates(splitCertificates(certificate))
                .producerCode(producer != null ? producer.getCode() : firstText(
                        batchDetail != null ? batchDetail.getFarmOrgCode() : null,
                        text(batch, "farmId")
                ))
                .producerName(producer != null ? producer.getName() : batchDetail != null ? batchDetail.getFarmOrgName() : null)
                .producerType(producer != null ? producer.getType() : null)
                .producerAddress(producer != null ? producer.getAddress() : null)
                .veterinaryOrgCode(inspectionRequest != null ? inspectionRequest.getVeterinaryOrgCode() : null)
                .veterinaryOrgName(inspectionRequest != null ? inspectionRequest.getVeterinaryOrgName() : null)
                .transportOrgCode(transportCode)
                .transportOrgName(transport != null ? transport.getName() : null)
                .transportOrgAddress(transport != null ? transport.getAddress() : null)
                .slaughterOrgCode(slaughterCode)
                .slaughterOrgName(slaughter != null ? slaughter.getName() : null)
                .slaughterOrgAddress(slaughter != null ? slaughter.getAddress() : null)
                .wholesaleOrgCode(wholesaleCode)
                .wholesaleOrgName(wholesale != null ? wholesale.getName() : null)
                .wholesaleOrgAddress(wholesale != null ? wholesale.getAddress() : null)
                .retailOrgCode(retailCode)
                .retailOrgName(retail != null ? retail.getName() : null)
                .retailOrgAddress(retail != null ? retail.getAddress() : null)
                .currentOwnerCode(currentOwnerCode)
                .currentOwnerName(currentOwner != null ? currentOwner.getName() : null)
                .currentOwnerAddress(currentOwner != null ? currentOwner.getAddress() : null)
                .inspectionStatus(inspectionRequest != null ? inspectionRequest.getInspectionStatus() : null)
                .healthResult(firstText(
                        inspectionRequest != null ? inspectionRequest.getHealthResult() : null,
                        text(batch, "veterinaryResult")
                ))
                .meatInspectionResult(firstText(
                        inspectionRequest != null ? inspectionRequest.getMeatInspectionResult() : null,
                        text(batch, "inspectionResult")
                ))
                .healthApprovedAt(inspectionRequest != null && inspectionRequest.getHealthApprovedAt() != null
                        ? inspectionRequest.getHealthApprovedAt().toString()
                        : null)
                .meatInspectedAt(inspectionRequest != null && inspectionRequest.getMeatInspectedAt() != null
                        ? inspectionRequest.getMeatInspectedAt().toString()
                        : null)
                .chainExited(externalSaleRecord != null)
                .chainExitReason(externalSaleRecord != null ? externalSaleRecord.getExitReason() : null)
                .externalBuyerName(externalSaleRecord != null ? externalSaleRecord.getExternalBuyerName() : null)
                .externalBuyerTaxCode(externalSaleRecord != null ? externalSaleRecord.getExternalBuyerTaxCode() : null)
                .externalSaleAt(externalSaleRecord != null && externalSaleRecord.getExitedAt() != null
                        ? externalSaleRecord.getExitedAt().toString()
                        : null)
                .statusBeforeExternalSale(externalSaleRecord != null ? externalSaleRecord.getStatusBeforeExit() : null)
                .build();
    }

    private Optional<Organization> findOrganizationByCode(String code) {
        return hasText(code) ? organizationRepository.findByCode(code) : Optional.empty();
    }

    private String ownerAtAny(List<PublicTraceHistoryEntry> history, String... statuses) {
        for (String status : statuses) {
            String owner = ownerAt(history, status);
            if (hasText(owner)) {
                return owner;
            }
        }
        return null;
    }

    private String timestampAt(List<PublicTraceHistoryEntry> history, String status) {
        return history.stream()
                .filter(entry -> status.equals(entry.getStatus()))
                .map(PublicTraceHistoryEntry::getTimestamp)
                .filter(this::hasText)
                .findFirst()
                .orElse(null);
    }

    private List<String> splitCertificates(String certificate) {
        if (!hasText(certificate)) {
            return List.of();
        }
        return Arrays.stream(certificate.split("[,;/|]"))
                .map(String::trim)
                .filter(this::hasText)
                .toList();
    }

    private String firstText(String... values) {
        for (String value : values) {
            if (hasText(value)) {
                return value;
            }
        }
        return null;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String text(JsonNode node, String fieldName) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return null;
        }

        JsonNode field = node.get(fieldName);
        return field != null && !field.isNull() ? field.asText() : null;
    }

    private boolean isBatchNotFound(GatewayException e) {
        String message = e.getMessage();
        if (containsNotFound(message)) {
            return true;
        }

        return e.getDetails().stream()
                .map(ErrorDetail::getMessage)
                .anyMatch(this::containsNotFound);
    }

    private boolean containsNotFound(String message) {
        if (message == null) {
            return false;
        }

        String lowerMessage = message.toLowerCase(Locale.ROOT);
        return lowerMessage.contains("not found") || lowerMessage.contains("khong tim thay") || lowerMessage.contains("không tìm thấy");
    }
}
