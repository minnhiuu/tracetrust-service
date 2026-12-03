package iuh.fit.ktpm18a.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import iuh.fit.ktpm18a.fabric.BatchOperation;
import iuh.fit.ktpm18a.dto.request.RequestInspectionDto;
import iuh.fit.ktpm18a.dto.response.ApiResponse;
import iuh.fit.ktpm18a.dto.response.BatchDetailResponse;
import iuh.fit.ktpm18a.dto.response.BatchQrCodeResponse;
import iuh.fit.ktpm18a.dto.response.InspectionRequestResponse;
import iuh.fit.ktpm18a.dto.response.OrganizationOptionResponse;
import iuh.fit.ktpm18a.entity.BatchDetail;
import iuh.fit.ktpm18a.entity.BatchIndex;
import iuh.fit.ktpm18a.entity.ExternalSaleRecord;
import iuh.fit.ktpm18a.entity.InspectionRequest;
import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.entity.SignatureTransaction;
import iuh.fit.ktpm18a.entity.TransportOrder;
import iuh.fit.ktpm18a.exception.AppException;
import iuh.fit.ktpm18a.exception.ErrorCode;
import iuh.fit.ktpm18a.repository.BatchDetailRepository;
import iuh.fit.ktpm18a.repository.BatchIndexRepository;
import iuh.fit.ktpm18a.repository.ExternalSaleRecordRepository;
import iuh.fit.ktpm18a.repository.InspectionRequestRepository;
import iuh.fit.ktpm18a.repository.QualityAlertRepository;
import iuh.fit.ktpm18a.repository.SignatureTransactionRepository;
import iuh.fit.ktpm18a.repository.TransportOrderRepository;
import iuh.fit.ktpm18a.service.BatchQrCodeService;
import iuh.fit.ktpm18a.service.FabricAccessService;
import iuh.fit.ktpm18a.service.FabricBatchService;
import iuh.fit.ktpm18a.service.FabricOperationPolicy;
import iuh.fit.ktpm18a.service.InspectionRequestService;
import iuh.fit.ktpm18a.service.SignatureService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hyperledger.fabric.client.GatewayException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/batches")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", allowedHeaders = "*")
@Slf4j
public class BatchController {

    private static final String REGULATOR_MSP_ID = "RegulatorOrgMSP";
    private static final String SOLD_EXTERNAL_STATUS = "SOLD_EXTERNAL";

    private final FabricBatchService fabricBatchService;
    private final FabricAccessService fabricAccessService;
    private final FabricOperationPolicy fabricOperationPolicy;
    private final BatchQrCodeService batchQrCodeService;
    private final InspectionRequestService inspectionRequestService;
    private final SignatureService signatureService;
    private final BatchIndexRepository batchIndexRepository;
    private final BatchDetailRepository batchDetailRepository;
    private final SignatureTransactionRepository signatureTransactionRepository;
    private final TransportOrderRepository transportOrderRepository;
    private final InspectionRequestRepository inspectionRequestRepository;
    private final ExternalSaleRecordRepository externalSaleRecordRepository;
    private final QualityAlertRepository qualityAlertRepository;
    private final ObjectMapper objectMapper;
    private final Set<String> knownBatchIds = ConcurrentHashMap.newKeySet();

    {
        knownBatchIds.add("BATCH100");
    }

    @ExceptionHandler(GatewayException.class)
    public ResponseEntity<ApiResponse<Object>> handleGatewayException(GatewayException e) {
        log.warn("Fabric gateway error while handling batch request: {}", e.getMessage());
        ErrorCode errorCode = ErrorCode.FABRIC_TRANSACTION_FAILED;
        ApiResponse<Object> response = ApiResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage() + ": " + e.getMessage())
                .build();
        return ResponseEntity.status(errorCode.getStatusCode()).body(response);
    }

    @GetMapping
    public ResponseEntity<String> getAllBatches() {
        String fabricMspId = fabricAccessService.currentFabricMspId();
        Set<String> readableBatchIds = readableBatchIdsForCurrentOrganization(fabricMspId);
        List<String> jsonBatches = new ArrayList<>();

        for (String id : loadKnownBatchIds()) {
            if (!canReadAllBatches(fabricMspId) && !readableBatchIds.contains(id)) {
                continue;
            }
            try {
                String batchJson = fabricBatchService.getBatch(fabricMspId, id);
                if (batchJson != null && !batchJson.isBlank()) {
                    jsonBatches.add(applyExternalSaleOverlay(batchJson, id));
                    rememberBatchId(id, fabricMspId);
                }
            } catch (Exception e) {
                // Ignore missing or inaccessible demo batch IDs.
            }
        }

        return ResponseEntity.ok("[" + String.join(",", jsonBatches) + "]");
    }

    @GetMapping("/veterinary-organizations")
    public ApiResponse<List<OrganizationOptionResponse>> getVeterinaryOrganizations() {
        return ApiResponse.success(inspectionRequestService.getVeterinaryOrganizations());
    }

    @GetMapping("/inspection-requests")
    public ApiResponse<List<InspectionRequestResponse>> getVisibleInspectionRequests() {
        return ApiResponse.success(inspectionRequestService.getVisibleRequests());
    }

    @GetMapping("/{batchId}")
    public ResponseEntity<String> getBatch(@PathVariable String batchId) throws GatewayException {
        knownBatchIds.add(batchId);
        String fabricMspId = fabricAccessService.currentFabricMspId();
        if (!canReadBatch(fabricMspId, batchId)) {
            throw new AccessDeniedException("Current organization has not participated in this batch");
        }
        String result = fabricBatchService.getBatch(fabricMspId, batchId);
        rememberBatchId(batchId, fabricMspId);
        return ResponseEntity.ok(applyExternalSaleOverlay(result, batchId));
    }

    @GetMapping("/{batchId}/details")
    public ApiResponse<BatchDetailResponse> getBatchDetails(@PathVariable String batchId) {
        String fabricMspId = fabricAccessService.currentFabricMspId();
        if (!canReadBatch(fabricMspId, batchId)) {
            throw new AccessDeniedException("Current organization has not participated in this batch");
        }
        return ApiResponse.success(batchDetailRepository.findByBatchId(batchId)
                .map(this::toBatchDetailResponse)
                .orElse(null));
    }

    @GetMapping("/{batchId}/history")
    public ResponseEntity<String> getBatchHistory(@PathVariable String batchId) throws GatewayException {
        String fabricMspId = fabricAccessService.currentFabricMspId();
        if (!canReadBatch(fabricMspId, batchId)) {
            throw new AccessDeniedException("Current organization has not participated in this batch");
        }
        return ResponseEntity.ok(fabricBatchService.getBatchHistory(fabricMspId, batchId));
    }

    @GetMapping("/{batchId}/inspection-request")
    public ApiResponse<InspectionRequestResponse> getInspectionRequest(@PathVariable String batchId) {
        String fabricMspId = fabricAccessService.currentFabricMspId();
        if (!canReadBatch(fabricMspId, batchId)) {
            throw new AccessDeniedException("Current organization has not participated in this batch");
        }
        return ApiResponse.success(inspectionRequestService.getLatestByBatchId(batchId).orElse(null));
    }

    @PostMapping("/{batchId}/inspection-request")
    public ApiResponse<InspectionRequestResponse> requestInspection(
            @PathVariable String batchId,
            @RequestBody RequestInspectionDto dto
    ) throws GatewayException {
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        signatureService.signBusinessTransaction("REQUEST_INSPECTION", batchId, dto);
        return ApiResponse.success(inspectionRequestService.requestInspection(
                batchId,
                dto.getVeterinaryOrganizationId(),
                dto.getVeterinaryMspId(),
                dto.getType(),
                dto.getTargetOrgId(),
                dto.getNote()
        ));
    }

    @PostMapping
    public ResponseEntity<String> createBatch(@RequestBody CreateBatchDto dto) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.CREATE_BATCH);
        signatureService.signBusinessTransaction(BatchOperation.CREATE_BATCH.name(), dto.getBatchId(), dto);
        String result = fabricBatchService.createBatch(
                fabricMspId,
                dto.getBatchId(),
                dto.getFarmId(),
                dto.getAnimalType(),
                dto.getQuantity(),
                dto.getCurrentOwner(),
                dto.getCreatedAt()
        );
        saveBatchDetails(dto);
        rememberBatchId(dto.getBatchId(), fabricMspId);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{batchId}/health-record")
    public ResponseEntity<String> updateHealthRecord(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.UPDATE_HEALTH_RECORD);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        String healthRecord = body.getOrDefault("healthRecord", "");
        signatureService.signBusinessTransaction(BatchOperation.UPDATE_HEALTH_RECORD.name(), batchId, body);
        return ResponseEntity.ok(fabricBatchService.updateHealthRecord(fabricMspId, batchId, healthRecord));
    }

    @PostMapping("/{batchId}/request-transport")
    public ResponseEntity<String> requestTransport(@PathVariable String batchId) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.REQUEST_TRANSPORT);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        signatureService.signBusinessTransaction(BatchOperation.REQUEST_TRANSPORT.name(), batchId, Map.of());
        return ResponseEntity.ok(fabricBatchService.requestTransport(fabricMspId, batchId));
    }

    @PostMapping("/{batchId}/verify-health")
    public ResponseEntity<String> verifyHealth(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.VERIFY_HEALTH);
        inspectionRequestService.requireAssignedVeterinary(batchId);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        String result = body.getOrDefault("result", "PASS");
        signatureService.signBusinessTransaction(BatchOperation.VERIFY_HEALTH.name(), batchId, body);
        String response = fabricBatchService.verifyHealth(fabricMspId, batchId, result);
        inspectionRequestService.recordHealthDecision(batchId, result);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{batchId}/inspect-meat")
    public ResponseEntity<String> inspectMeat(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.INSPECT_MEAT);
        inspectionRequestService.requireAssignedVeterinary(batchId);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        String result = body.getOrDefault("result", "PASS");
        signatureService.signBusinessTransaction(BatchOperation.INSPECT_MEAT.name(), batchId, body);
        String response = fabricBatchService.inspectMeat(fabricMspId, batchId, result);
        inspectionRequestService.recordMeatInspectionDecision(batchId, result);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{batchId}/accept-transport")
    public ResponseEntity<String> acceptTransport(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.ACCEPT_TRANSPORT);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        String transportInfo = body.getOrDefault("transportInfo", "");
        signatureService.signBusinessTransaction(BatchOperation.ACCEPT_TRANSPORT.name(), batchId, body);
        return ResponseEntity.ok(fabricBatchService.acceptTransport(fabricMspId, batchId, transportInfo));
    }

    @PostMapping("/{batchId}/deliver-slaughter")
    public ResponseEntity<String> deliverToSlaughter(@PathVariable String batchId) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.DELIVER_TO_SLAUGHTER);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        signatureService.signBusinessTransaction(BatchOperation.DELIVER_TO_SLAUGHTER.name(), batchId, Map.of());
        return ResponseEntity.ok(fabricBatchService.deliverToSlaughter(fabricMspId, batchId));
    }

    @PostMapping("/{batchId}/receive-slaughter")
    public ResponseEntity<String> receiveAtSlaughter(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.RECEIVE_AT_SLAUGHTER);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        String slaughterId = body.getOrDefault("slaughterId", "");
        signatureService.signBusinessTransaction(BatchOperation.RECEIVE_AT_SLAUGHTER.name(), batchId, body);
        return ResponseEntity.ok(fabricBatchService.receiveAtSlaughter(fabricMspId, batchId, slaughterId));
    }

    @PostMapping("/{batchId}/record-slaughter")
    public ResponseEntity<String> recordSlaughter(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.RECORD_SLAUGHTER);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        String slaughterInfo = body.getOrDefault("slaughterInfo", "");
        signatureService.signBusinessTransaction(BatchOperation.RECORD_SLAUGHTER.name(), batchId, body);
        return ResponseEntity.ok(fabricBatchService.recordSlaughter(fabricMspId, batchId, slaughterInfo));
    }

    @PostMapping("/{batchId}/package-meat")
    public ResponseEntity<String> packageMeat(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.PACKAGE_MEAT);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        String packageInfo = body.getOrDefault("packageInfo", "");
        signatureService.signBusinessTransaction(BatchOperation.PACKAGE_MEAT.name(), batchId, body);
        String result = fabricBatchService.packageMeat(fabricMspId, batchId, packageInfo);
        try {
            batchQrCodeService.generateForPackagedBatch(fabricMspId, batchId);
        } catch (Exception e) {
            log.warn("Batch {} was packaged but QR generation did not complete: {}", batchId, e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{batchId}/qr-code")
    public ApiResponse<BatchQrCodeResponse> generateQrCode(@PathVariable String batchId) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.GENERATE_QR_CODE);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        signatureService.signBusinessTransaction(BatchOperation.GENERATE_QR_CODE.name(), batchId, Map.of());
        return ApiResponse.success(batchQrCodeService.generateForPackagedBatch(fabricMspId, batchId));
    }

    @PostMapping("/{batchId}/transfer-wholesale")
    public ResponseEntity<String> transferToWholesale(@PathVariable String batchId) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.TRANSFER_TO_WHOLESALE);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        signatureService.signBusinessTransaction(BatchOperation.TRANSFER_TO_WHOLESALE.name(), batchId, Map.of());
        return ResponseEntity.ok(fabricBatchService.transferToWholesale(fabricMspId, batchId));
    }

    @PostMapping("/{batchId}/receive-wholesale")
    public ResponseEntity<String> receiveWholesale(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.RECEIVE_WHOLESALE);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        String wholesaleId = body.getOrDefault("wholesaleId", "");
        signatureService.signBusinessTransaction(BatchOperation.RECEIVE_WHOLESALE.name(), batchId, body);
        return ResponseEntity.ok(fabricBatchService.receiveWholesale(fabricMspId, batchId, wholesaleId));
    }

    @PostMapping("/{batchId}/transport-retail")
    public ResponseEntity<String> transportToRetail(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.TRANSPORT_TO_RETAIL);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        String transportInfo = body.getOrDefault("transportInfo", "");
        signatureService.signBusinessTransaction(BatchOperation.TRANSPORT_TO_RETAIL.name(), batchId, body);
        return ResponseEntity.ok(fabricBatchService.transportToRetail(fabricMspId, batchId, transportInfo));
    }

    @PostMapping("/{batchId}/deliver-retail")
    public ResponseEntity<String> deliverToRetail(@PathVariable String batchId) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.DELIVER_TO_RETAIL);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        signatureService.signBusinessTransaction(BatchOperation.DELIVER_TO_RETAIL.name(), batchId, Map.of());
        return ResponseEntity.ok(fabricBatchService.deliverToRetail(fabricMspId, batchId));
    }

    @PostMapping("/{batchId}/receive-retail")
    public ResponseEntity<String> receiveRetail(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.RECEIVE_RETAIL);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        String retailId = body.getOrDefault("retailId", "");
        signatureService.signBusinessTransaction(BatchOperation.RECEIVE_RETAIL.name(), batchId, body);
        return ResponseEntity.ok(fabricBatchService.receiveRetail(fabricMspId, batchId, retailId));
    }

    @PostMapping("/{batchId}/put-on-shelf")
    public ResponseEntity<String> putOnShelf(@PathVariable String batchId) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.PUT_ON_SHELF);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        signatureService.signBusinessTransaction(BatchOperation.PUT_ON_SHELF.name(), batchId, Map.of());
        return ResponseEntity.ok(fabricBatchService.putOnShelf(fabricMspId, batchId));
    }

    @PostMapping("/{batchId}/sell-product")
    public ResponseEntity<String> sellProduct(@PathVariable String batchId) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.SELL_PRODUCT);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        signatureService.signBusinessTransaction(BatchOperation.SELL_PRODUCT.name(), batchId, Map.of());
        return ResponseEntity.ok(fabricBatchService.sellProduct(fabricMspId, batchId));
    }

    @PostMapping("/{batchId}/suspend")
    public ResponseEntity<String> suspendBatch(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.SUSPEND_BATCH);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        String reason = body.getOrDefault("reason", "");
        signatureService.signBusinessTransaction(BatchOperation.SUSPEND_BATCH.name(), batchId, body);
        return ResponseEntity.ok(fabricBatchService.suspendBatch(fabricMspId, batchId, reason));
    }

    @PostMapping("/{batchId}/recall")
    public ResponseEntity<String> recallBatch(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.RECALL_BATCH);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        String reason = body.getOrDefault("reason", "");
        signatureService.signBusinessTransaction(BatchOperation.RECALL_BATCH.name(), batchId, body);
        return ResponseEntity.ok(fabricBatchService.recallBatch(fabricMspId, batchId, reason));
    }

    @PostMapping("/{batchId}/release")
    public ResponseEntity<String> releaseBatch(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.RELEASE_BATCH);
        knownBatchIds.add(batchId);
        requireBatchNotExited(batchId);
        String targetStatus = body.getOrDefault("targetStatus", "RAISING");
        signatureService.signBusinessTransaction(BatchOperation.RELEASE_BATCH.name(), batchId, body);
        return ResponseEntity.ok(fabricBatchService.releaseBatch(fabricMspId, batchId, targetStatus));
    }

    @Data
    public static class CreateBatchDto {
        private String batchId;
        private String farmId;
        private String animalType;
        private String quantity;
        private String currentOwner;
        private String createdAt;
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

    private void saveBatchDetails(CreateBatchDto dto) {
        Organization organization = fabricAccessService.currentOrganization();
        BatchDetail detail = batchDetailRepository.findByBatchId(dto.getBatchId())
                .orElseGet(BatchDetail::new);
        detail.setBatchId(dto.getBatchId());
        detail.setFarmOrgId(organization.getId());
        detail.setFarmOrgCode(organization.getCode());
        detail.setFarmOrgName(organization.getName());
        detail.setSpecies(firstNonBlank(dto.getSpecies(), dto.getAnimalType()));
        detail.setBreed(trimToNull(dto.getBreed()));
        detail.setHeadCount(firstNonBlank(dto.getHeadCount(), dto.getQuantity()));
        detail.setProductionArea(trimToNull(dto.getProductionArea()));
        detail.setPenCode(trimToNull(dto.getPenCode()));
        detail.setFeedProgram(trimToNull(dto.getFeedProgram()));
        detail.setCertificate(trimToNull(dto.getCertificate()));
        detail.setExpectedShippingDate(trimToNull(dto.getExpectedShippingDate()));
        detail.setInitialHealthNote(trimToNull(dto.getInitialHealthNote()));
        batchDetailRepository.save(detail);
    }

    private BatchDetailResponse toBatchDetailResponse(BatchDetail detail) {
        return BatchDetailResponse.builder()
                .batchId(detail.getBatchId())
                .farmOrgId(detail.getFarmOrgId())
                .farmOrgCode(detail.getFarmOrgCode())
                .farmOrgName(detail.getFarmOrgName())
                .species(detail.getSpecies())
                .breed(detail.getBreed())
                .headCount(detail.getHeadCount())
                .productionArea(detail.getProductionArea())
                .penCode(detail.getPenCode())
                .feedProgram(detail.getFeedProgram())
                .certificate(detail.getCertificate())
                .expectedShippingDate(detail.getExpectedShippingDate())
                .initialHealthNote(detail.getInitialHealthNote())
                .build();
    }

    private String applyExternalSaleOverlay(String batchJson, String batchId) {
        return externalSaleRecordRepository.findTopByBatchIdOrderByExitedAtDesc(batchId)
                .map(externalSaleRecord -> overlayExternalSale(batchJson, externalSaleRecord))
                .orElse(batchJson);
    }

    private void requireBatchNotExited(String batchId) {
        if (externalSaleRecordRepository.existsByBatchId(batchId)) {
            throw new AppException(ErrorCode.BATCH_ALREADY_EXITED_CHAIN);
        }
    }

    private String overlayExternalSale(String batchJson, ExternalSaleRecord externalSaleRecord) {
        try {
            JsonNode node = objectMapper.readTree(batchJson);
            if (!(node instanceof ObjectNode batch)) {
                return batchJson;
            }
            batch.put("statusBeforeExternalSale", externalSaleRecord.getStatusBeforeExit());
            batch.put("status", SOLD_EXTERNAL_STATUS);
            batch.put("currentOwner", externalSaleRecord.getExternalBuyerName());
            batch.put("externalBuyerName", externalSaleRecord.getExternalBuyerName());
            batch.put("externalBuyerTaxCode", externalSaleRecord.getExternalBuyerTaxCode());
            batch.put("chainExitReason", externalSaleRecord.getExitReason());
            if (externalSaleRecord.getExitedAt() != null) {
                batch.put("externalSaleAt", externalSaleRecord.getExitedAt().toString());
                batch.put("updatedAt", externalSaleRecord.getExitedAt().toString());
            }
            return objectMapper.writeValueAsString(batch);
        } catch (JsonProcessingException e) {
            return batchJson;
        }
    }

    private String firstNonBlank(String primary, String fallback) {
        String normalized = trimToNull(primary);
        return normalized != null ? normalized : trimToNull(fallback);
    }

    private Set<String> loadKnownBatchIds() {
        Set<String> batchIds = new LinkedHashSet<>();
        batchIndexRepository.findAllByOrderByLastSeenAtDesc().stream()
                .map(BatchIndex::getBatchId)
                .filter(this::hasText)
                .forEach(batchIds::add);
        signatureTransactionRepository.findAll().stream()
                .map(SignatureTransaction::getBatchId)
                .filter(this::hasText)
                .forEach(batchIds::add);
        externalSaleRecordRepository.findAll().stream()
                .map(ExternalSaleRecord::getBatchId)
                .filter(this::hasText)
                .forEach(batchIds::add);
        qualityAlertRepository.findAll().stream()
                .map(alert -> alert.getBatchId())
                .filter(this::hasText)
                .forEach(batchIds::add);
        knownBatchIds.stream()
                .filter(this::hasText)
                .forEach(batchIds::add);
        return batchIds;
    }

    private boolean canReadAllBatches(String fabricMspId) {
        return REGULATOR_MSP_ID.equals(fabricMspId);
    }

    private boolean canReadBatch(String fabricMspId, String batchId) {
        return canReadAllBatches(fabricMspId)
                || readableBatchIdsForCurrentOrganization(fabricMspId).contains(batchId);
    }

    private Set<String> readableBatchIdsForCurrentOrganization(String fabricMspId) {
        if (canReadAllBatches(fabricMspId)) {
            return loadKnownBatchIds();
        }

        Organization organization = fabricAccessService.currentOrganization();
        String organizationId = organization.getId();
        String organizationCode = organization.getCode();
        Set<String> batchIds = new LinkedHashSet<>();

        signatureTransactionRepository.findAll().stream()
                .filter(transaction -> equalsText(organizationId, transaction.getOrganizationId())
                        || equalsText(organizationCode, transaction.getOrganizationCode()))
                .map(SignatureTransaction::getBatchId)
                .filter(this::hasText)
                .forEach(batchIds::add);

        transportOrderRepository.findByRequestedByOrgIdOrderByRequestedAtDesc(organizationId).stream()
                .map(TransportOrder::getBatchId)
                .filter(this::hasText)
                .forEach(batchIds::add);
        transportOrderRepository.findByAssignedTransportOrgIdOrderByRequestedAtDesc(organizationId).stream()
                .map(TransportOrder::getBatchId)
                .filter(this::hasText)
                .forEach(batchIds::add);
        transportOrderRepository.findByDestinationOrgIdOrderByRequestedAtDesc(organizationId).stream()
                .map(TransportOrder::getBatchId)
                .filter(this::hasText)
                .forEach(batchIds::add);

        inspectionRequestRepository.findByRequesterOrgIdOrderByRequestedAtDesc(organizationId).stream()
                .map(InspectionRequest::getBatchId)
                .filter(this::hasText)
                .forEach(batchIds::add);
        inspectionRequestRepository.findByTargetOrgIdOrderByRequestedAtDesc(organizationId).stream()
                .map(InspectionRequest::getBatchId)
                .filter(this::hasText)
                .forEach(batchIds::add);
        inspectionRequestRepository.findByFarmOrgIdOrderByRequestedAtDesc(organizationId).stream()
                .map(InspectionRequest::getBatchId)
                .filter(this::hasText)
                .forEach(batchIds::add);
        inspectionRequestRepository.findByVeterinaryOrganizationIdOrderByRequestedAtDesc(organizationId).stream()
                .map(InspectionRequest::getBatchId)
                .filter(this::hasText)
                .forEach(batchIds::add);

        return batchIds;
    }

    private void rememberBatchId(String batchId, String fabricMspId) {
        if (!hasText(batchId)) {
            return;
        }

        knownBatchIds.add(batchId);
        Instant now = Instant.now();
        BatchIndex index = batchIndexRepository.findByBatchId(batchId)
                .orElseGet(() -> BatchIndex.builder()
                        .batchId(batchId)
                        .firstSeenByMspId(fabricMspId)
                        .firstSeenAt(now)
                        .build());
        index.setLastSeenByMspId(fabricMspId);
        index.setLastSeenAt(now);
        batchIndexRepository.save(index);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }

    private boolean equalsText(String left, String right) {
        return hasText(left) && hasText(right) && left.equalsIgnoreCase(right);
    }
}
