package iuh.fit.ktpm18a.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import iuh.fit.ktpm18a.dto.response.PublicTraceHistoryEntry;
import iuh.fit.ktpm18a.dto.response.PublicTraceResponse;
import iuh.fit.ktpm18a.dto.response.PublicTraceSummary;
import iuh.fit.ktpm18a.entity.InspectionRequest;
import iuh.fit.ktpm18a.exception.AppException;
import iuh.fit.ktpm18a.exception.ErrorCode;
import iuh.fit.ktpm18a.repository.InspectionRequestRepository;
import iuh.fit.ktpm18a.service.FabricBatchService;
import iuh.fit.ktpm18a.service.PublicTraceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hyperledger.fabric.client.GatewayException;
import org.hyperledger.fabric.protos.gateway.ErrorDetail;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class PublicTraceServiceImpl implements PublicTraceService {

    private static final String STATUS_RECEIVED_AT_SLAUGHTER = "RECEIVED_AT_SLAUGHTER";
    private static final String STATUS_RECEIVED_BY_WHOLESALE = "RECEIVED_BY_WHOLESALE";
    private static final String STATUS_RECEIVED_BY_RETAIL = "RECEIVED_BY_RETAIL";

    private final FabricBatchService fabricBatchService;
    private final InspectionRequestRepository inspectionRequestRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${fabric.public-read-msp-id:FarmOrgMSP}")
    private String publicReadMspId;

    @Override
    public PublicTraceResponse traceBatch(String batchId) {
        try {
            JsonNode batch = objectMapper.readTree(fabricBatchService.getBatch(publicReadMspId, batchId));
            JsonNode historyNode = objectMapper.readTree(fabricBatchService.getBatchHistory(publicReadMspId, batchId));
            List<PublicTraceHistoryEntry> history = toPublicHistory(historyNode);
            JsonNode publicBatch = sanitizeBatch(batch);
            InspectionRequest inspectionRequest = inspectionRequestRepository
                    .findTopByBatchIdOrderByRequestedAtDesc(batchId)
                    .orElse(null);

            return PublicTraceResponse.builder()
                    .summary(toSummary(publicBatch, history, inspectionRequest))
                    .batch(publicBatch)
                    .history(history)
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

    private JsonNode sanitizeBatch(JsonNode batch) {
        ObjectNode publicBatch = batch.deepCopy();
        publicBatch.remove("currentOwnerMsp");
        return publicBatch;
    }

    private PublicTraceSummary toSummary(
            JsonNode batch,
            List<PublicTraceHistoryEntry> history,
            InspectionRequest inspectionRequest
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
