package iuh.fit.ktpm18a.controller;

import iuh.fit.ktpm18a.service.FabricBatchService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.hyperledger.fabric.client.GatewayException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/batches")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class BatchController {

    private final FabricBatchService fabricBatchService;
    private final Set<String> knownBatchIds = ConcurrentHashMap.newKeySet();

    {
        // Add default test batch IDs created on network
        knownBatchIds.add("BATCH100");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleException(Exception e) {
        return ResponseEntity.status(500).body(Map.of("error", e.getMessage() != null ? e.getMessage() : e.toString()));
    }

    @GetMapping
    public ResponseEntity<String> getAllBatches() {
        List<String> jsonBatches = new ArrayList<>();
        for (String id : knownBatchIds) {
            try {
                String batchJson = fabricBatchService.getBatch(id);
                if (batchJson != null && !batchJson.isBlank()) {
                    jsonBatches.add(batchJson);
                }
            } catch (Exception e) {
                // Ignore missing or error batch
            }
        }
        return ResponseEntity.ok("[" + String.join(",", jsonBatches) + "]");
    }

    @GetMapping("/{batchId}")
    public ResponseEntity<String> getBatch(@PathVariable String batchId) throws GatewayException {
        knownBatchIds.add(batchId);
        return ResponseEntity.ok(fabricBatchService.getBatch(batchId));
    }

    @GetMapping("/{batchId}/history")
    public ResponseEntity<String> getBatchHistory(@PathVariable String batchId) throws GatewayException {
        return ResponseEntity.ok(fabricBatchService.getBatchHistory(batchId));
    }

    @PostMapping
    public ResponseEntity<String> createBatch(@RequestBody CreateBatchDto dto) throws GatewayException {
        String result = fabricBatchService.createBatch(
                dto.getBatchId(),
                dto.getFarmId(),
                dto.getAnimalType(),
                dto.getQuantity(),
                dto.getCurrentOwner(),
                dto.getCreatedAt()
        );
        knownBatchIds.add(dto.getBatchId());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{batchId}/health-record")
    public ResponseEntity<String> updateHealthRecord(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        knownBatchIds.add(batchId);
        String healthRecord = body.getOrDefault("healthRecord", "");
        return ResponseEntity.ok(fabricBatchService.updateHealthRecord(batchId, healthRecord));
    }

    @PostMapping("/{batchId}/request-transport")
    public ResponseEntity<String> requestTransport(@PathVariable String batchId) throws GatewayException {
        knownBatchIds.add(batchId);
        return ResponseEntity.ok(fabricBatchService.requestTransport(batchId));
    }

    @PostMapping("/{batchId}/verify-health")
    public ResponseEntity<String> verifyHealth(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        knownBatchIds.add(batchId);
        String result = body.getOrDefault("result", "PASS");
        return ResponseEntity.ok(fabricBatchService.verifyHealth(batchId, result));
    }

    @PostMapping("/{batchId}/inspect-meat")
    public ResponseEntity<String> inspectMeat(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        knownBatchIds.add(batchId);
        String result = body.getOrDefault("result", "PASS");
        return ResponseEntity.ok(fabricBatchService.inspectMeat(batchId, result));
    }

    @PostMapping("/{batchId}/accept-transport")
    public ResponseEntity<String> acceptTransport(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        knownBatchIds.add(batchId);
        String transportInfo = body.getOrDefault("transportInfo", "");
        return ResponseEntity.ok(fabricBatchService.acceptTransport(batchId, transportInfo));
    }

    @PostMapping("/{batchId}/deliver-slaughter")
    public ResponseEntity<String> deliverToSlaughter(@PathVariable String batchId) throws GatewayException {
        knownBatchIds.add(batchId);
        return ResponseEntity.ok(fabricBatchService.deliverToSlaughter(batchId));
    }

    @PostMapping("/{batchId}/receive-slaughter")
    public ResponseEntity<String> receiveAtSlaughter(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        knownBatchIds.add(batchId);
        String slaughterId = body.getOrDefault("slaughterId", "");
        return ResponseEntity.ok(fabricBatchService.receiveAtSlaughter(batchId, slaughterId));
    }

    @PostMapping("/{batchId}/record-slaughter")
    public ResponseEntity<String> recordSlaughter(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        knownBatchIds.add(batchId);
        String slaughterInfo = body.getOrDefault("slaughterInfo", "");
        return ResponseEntity.ok(fabricBatchService.recordSlaughter(batchId, slaughterInfo));
    }

    @PostMapping("/{batchId}/package-meat")
    public ResponseEntity<String> packageMeat(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        knownBatchIds.add(batchId);
        String packageInfo = body.getOrDefault("packageInfo", "");
        return ResponseEntity.ok(fabricBatchService.packageMeat(batchId, packageInfo));
    }

    @PostMapping("/{batchId}/transfer-wholesale")
    public ResponseEntity<String> transferToWholesale(@PathVariable String batchId) throws GatewayException {
        knownBatchIds.add(batchId);
        return ResponseEntity.ok(fabricBatchService.transferToWholesale(batchId));
    }

    @PostMapping("/{batchId}/receive-wholesale")
    public ResponseEntity<String> receiveWholesale(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        knownBatchIds.add(batchId);
        String wholesaleId = body.getOrDefault("wholesaleId", "");
        return ResponseEntity.ok(fabricBatchService.receiveWholesale(batchId, wholesaleId));
    }

    @PostMapping("/{batchId}/transport-retail")
    public ResponseEntity<String> transportToRetail(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        knownBatchIds.add(batchId);
        String transportInfo = body.getOrDefault("transportInfo", "");
        return ResponseEntity.ok(fabricBatchService.transportToRetail(batchId, transportInfo));
    }

    @PostMapping("/{batchId}/deliver-retail")
    public ResponseEntity<String> deliverToRetail(@PathVariable String batchId) throws GatewayException {
        knownBatchIds.add(batchId);
        return ResponseEntity.ok(fabricBatchService.deliverToRetail(batchId));
    }

    @PostMapping("/{batchId}/receive-retail")
    public ResponseEntity<String> receiveRetail(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        knownBatchIds.add(batchId);
        String retailId = body.getOrDefault("retailId", "");
        return ResponseEntity.ok(fabricBatchService.receiveRetail(batchId, retailId));
    }

    @PostMapping("/{batchId}/put-on-shelf")
    public ResponseEntity<String> putOnShelf(@PathVariable String batchId) throws GatewayException {
        knownBatchIds.add(batchId);
        return ResponseEntity.ok(fabricBatchService.putOnShelf(batchId));
    }

    @PostMapping("/{batchId}/sell-product")
    public ResponseEntity<String> sellProduct(@PathVariable String batchId) throws GatewayException {
        knownBatchIds.add(batchId);
        return ResponseEntity.ok(fabricBatchService.sellProduct(batchId));
    }

    @PostMapping("/{batchId}/suspend")
    public ResponseEntity<String> suspendBatch(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        knownBatchIds.add(batchId);
        String reason = body.getOrDefault("reason", "");
        return ResponseEntity.ok(fabricBatchService.suspendBatch(batchId, reason));
    }

    @PostMapping("/{batchId}/recall")
    public ResponseEntity<String> recallBatch(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        knownBatchIds.add(batchId);
        String reason = body.getOrDefault("reason", "");
        return ResponseEntity.ok(fabricBatchService.recallBatch(batchId, reason));
    }

    @PostMapping("/{batchId}/release")
    public ResponseEntity<String> releaseBatch(
            @PathVariable String batchId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        knownBatchIds.add(batchId);
        String targetStatus = body.getOrDefault("targetStatus", "RAISING");
        return ResponseEntity.ok(fabricBatchService.releaseBatch(batchId, targetStatus));
    }

    @Data
    public static class CreateBatchDto {
        private String batchId;
        private String farmId;
        private String animalType;
        private String quantity;
        private String currentOwner;
        private String createdAt;
    }
}