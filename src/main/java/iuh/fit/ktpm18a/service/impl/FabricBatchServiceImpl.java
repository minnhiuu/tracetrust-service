package iuh.fit.ktpm18a.service.impl;

import iuh.fit.ktpm18a.service.FabricBatchService;
import lombok.RequiredArgsConstructor;
import org.hyperledger.fabric.client.Contract;
import org.hyperledger.fabric.client.GatewayException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class FabricBatchServiceImpl implements FabricBatchService {

    private final Contract meatContract;

    private String evaluate(String transactionName, String... args) throws GatewayException {
        byte[] result = meatContract.evaluateTransaction("MeatContract:" + transactionName, args);
        return new String(result, StandardCharsets.UTF_8);
    }

    private String submit(String transactionName, String... args) throws GatewayException {
        try {
            byte[] result = meatContract.submitTransaction("MeatContract:" + transactionName, args);
            return new String(result, StandardCharsets.UTF_8);
        } catch (GatewayException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Fabric transaction failed: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean batchExists(String batchId) throws GatewayException {
        String result = evaluate("batchExists", batchId);
        return Boolean.parseBoolean(result);
    }

    @Override
    public String getBatch(String batchId) throws GatewayException {
        return evaluate("getBatch", batchId);
    }

    @Override
    public String getBatchHistory(String batchId) throws GatewayException {
        return evaluate("getBatchHistory", batchId);
    }

    @Override
    public String createBatch(String batchId, String farmId, String animalType, String quantity, String currentOwner, String createdAt) throws GatewayException {
        return submit("createBatch", batchId, farmId, animalType, quantity, currentOwner, createdAt);
    }

    @Override
    public String updateHealthRecord(String batchId, String healthRecord) throws GatewayException {
        return submit("updateHealthRecord", batchId, healthRecord);
    }

    @Override
    public String requestTransport(String batchId) throws GatewayException {
        return submit("requestTransport", batchId);
    }

    @Override
    public String verifyHealth(String batchId, String result) throws GatewayException {
        return submit("verifyHealth", batchId, result);
    }

    @Override
    public String inspectMeat(String batchId, String result) throws GatewayException {
        return submit("inspectMeat", batchId, result);
    }

    @Override
    public String acceptTransport(String batchId, String transportInfo) throws GatewayException {
        return submit("acceptTransport", batchId, transportInfo);
    }

    @Override
    public String deliverToSlaughter(String batchId) throws GatewayException {
        return submit("deliverToSlaughter", batchId);
    }

    @Override
    public String transportToRetail(String batchId, String transportInfo) throws GatewayException {
        return submit("transportToRetail", batchId, transportInfo);
    }

    @Override
    public String deliverToRetail(String batchId) throws GatewayException {
        return submit("deliverToRetail", batchId);
    }

    @Override
    public String receiveAtSlaughter(String batchId, String slaughterId) throws GatewayException {
        return submit("receiveAtSlaughter", batchId, slaughterId);
    }

    @Override
    public String recordSlaughter(String batchId, String slaughterInfo) throws GatewayException {
        return submit("recordSlaughter", batchId, slaughterInfo);
    }

    @Override
    public String packageMeat(String batchId, String packageInfo) throws GatewayException {
        return submit("packageMeat", batchId, packageInfo);
    }

    @Override
    public String transferToWholesale(String batchId) throws GatewayException {
        return submit("transferToWholesale", batchId);
    }

    @Override
    public String receiveWholesale(String batchId, String wholesaleId) throws GatewayException {
        return submit("receiveWholesale", batchId, wholesaleId);
    }

    @Override
    public String receiveRetail(String batchId, String retailId) throws GatewayException {
        return submit("receiveRetail", batchId, retailId);
    }

    @Override
    public String putOnShelf(String batchId) throws GatewayException {
        return submit("putOnShelf", batchId);
    }

    @Override
    public String sellProduct(String batchId) throws GatewayException {
        return submit("sellProduct", batchId);
    }

    @Override
    public String suspendBatch(String batchId, String reason) throws GatewayException {
        return submit("suspendBatch", batchId, reason);
    }

    @Override
    public String recallBatch(String batchId, String reason) throws GatewayException {
        return submit("recallBatch", batchId, reason);
    }

    @Override
    public String releaseBatch(String batchId, String targetStatus) throws GatewayException {
        return submit("releaseBatch", batchId, targetStatus);
    }
}
