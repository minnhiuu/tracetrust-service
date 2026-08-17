package iuh.fit.ktpm18a.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import iuh.fit.ktpm18a.grpc.MeatBatchResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MeatBatchMapper {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public MeatBatchResponse toProtoResponse(String jsonString) {
        try {
            JsonNode node = objectMapper.readTree(jsonString);
            return MeatBatchResponse.newBuilder()
                    .setBatchId(getSafeString(node, "batchId"))
                    .setFarmId(getSafeString(node, "farmId"))
                    .setAnimalType(getSafeString(node, "animalType"))
                    .setQuantity(getSafeString(node, "quantity"))
                    .setCurrentOwner(getSafeString(node, "currentOwner"))
                    .setCurrentOwnerMsp(getSafeString(node, "currentOwnerMsp"))
                    .setStatus(getSafeString(node, "status"))
                    .setCreatedAt(getSafeString(node, "createdAt"))
                    .setUpdatedAt(getSafeString(node, "updatedAt"))
                    .setHealthRecord(getSafeString(node, "healthRecord"))
                    .setVeterinaryResult(getSafeString(node, "veterinaryResult"))
                    .setInspectionResult(getSafeString(node, "inspectionResult"))
                    .setTransportInfo(getSafeString(node, "transportInfo"))
                    .setSlaughterInfo(getSafeString(node, "slaughterInfo"))
                    .setPackageInfo(getSafeString(node, "packageInfo"))
                    .setRecallReason(getSafeString(node, "recallReason"))
                    .build();
        } catch (Exception e) {
            log.error("Failed to map JSON to gRPC MeatBatchResponse: {}", e.getMessage(), e);
            throw new RuntimeException("Mapping error: " + e.getMessage(), e);
        }
    }

    private String getSafeString(JsonNode node, String fieldName) {
        JsonNode field = node.get(fieldName);
        return (field != null && !field.isNull()) ? field.asText() : "";
    }
}
