package iuh.fit.ktpm18a.service.impl;

import iuh.fit.ktpm18a.fabric.FabricConnectionManager;
import iuh.fit.ktpm18a.service.FabricBatchService;
import lombok.RequiredArgsConstructor;
import org.hyperledger.fabric.client.Contract;
import org.hyperledger.fabric.client.GatewayException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class FabricBatchServiceImpl implements FabricBatchService {

    private final FabricConnectionManager fabricConnectionManager;

    private String evaluate(String fabricMspId, String transactionName, String... args) throws GatewayException {
        Contract meatContract = fabricConnectionManager.getContract(fabricMspId);
        byte[] result = meatContract.evaluateTransaction("MeatContract:" + transactionName, args);
        return new String(result, StandardCharsets.UTF_8);
    }

    private String submit(String fabricMspId, String transactionName, String... args) throws GatewayException {
        try {
            Contract meatContract = fabricConnectionManager.getContract(fabricMspId);
            byte[] result = meatContract.submitTransaction("MeatContract:" + transactionName, args);
            return new String(result, StandardCharsets.UTF_8);
        } catch (GatewayException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Fabric transaction failed: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean batchExists(String fabricMspId, String batchId) throws GatewayException {
        String result = evaluate(fabricMspId, "batchExists", batchId);
        return Boolean.parseBoolean(result);
    }

    @Override
    public String getBatch(String fabricMspId, String batchId) throws GatewayException {
        return evaluate(fabricMspId, "getBatch", batchId);
    }

    @Override
    public String getBatchHistory(String fabricMspId, String batchId) throws GatewayException {
        return evaluate(fabricMspId, "getBatchHistory", batchId);
    }

    @Override
    public String createBatch(String fabricMspId, String batchId, String farmId, String animalType, String quantity, String currentOwner, String createdAt) throws GatewayException {
        return submit(fabricMspId, "createBatch", batchId, farmId, animalType, quantity, currentOwner, createdAt);
    }

    @Override
    public String updateHealthRecord(String fabricMspId, String batchId, String healthRecord) throws GatewayException {
        return submit(fabricMspId, "updateHealthRecord", batchId, healthRecord);
    }

    @Override
    public String requestTransport(String fabricMspId, String batchId) throws GatewayException {
        return submit(fabricMspId, "requestTransport", batchId);
    }

    @Override
    public String verifyHealth(String fabricMspId, String batchId, String result) throws GatewayException {
        return submit(fabricMspId, "verifyHealth", batchId, result);
    }

    @Override
    public String inspectMeat(String fabricMspId, String batchId, String result) throws GatewayException {
        return submit(fabricMspId, "inspectMeat", batchId, result);
    }

    @Override
    public String acceptTransport(String fabricMspId, String batchId, String transportInfo) throws GatewayException {
        return submit(fabricMspId, "acceptTransport", batchId, transportInfo);
    }

    @Override
    public String deliverToSlaughter(String fabricMspId, String batchId) throws GatewayException {
        return submit(fabricMspId, "deliverToSlaughter", batchId);
    }

    @Override
    public String transportToRetail(String fabricMspId, String batchId, String transportInfo) throws GatewayException {
        return submit(fabricMspId, "transportToRetail", batchId, transportInfo);
    }

    @Override
    public String deliverToRetail(String fabricMspId, String batchId) throws GatewayException {
        return submit(fabricMspId, "deliverToRetail", batchId);
    }

    @Override
    public String receiveAtSlaughter(String fabricMspId, String batchId, String slaughterId) throws GatewayException {
        return submit(fabricMspId, "receiveAtSlaughter", batchId, slaughterId);
    }

    @Override
    public String recordSlaughter(String fabricMspId, String batchId, String slaughterInfo) throws GatewayException {
        return submit(fabricMspId, "recordSlaughter", batchId, slaughterInfo);
    }

    @Override
    public String packageMeat(String fabricMspId, String batchId, String packageInfo) throws GatewayException {
        return submit(fabricMspId, "packageMeat", batchId, packageInfo);
    }

    @Override
    public String transferToWholesale(String fabricMspId, String batchId) throws GatewayException {
        return submit(fabricMspId, "transferToWholesale", batchId);
    }

    @Override
    public String receiveWholesale(String fabricMspId, String batchId, String wholesaleId) throws GatewayException {
        return submit(fabricMspId, "receiveWholesale", batchId, wholesaleId);
    }

    @Override
    public String receiveRetail(String fabricMspId, String batchId, String retailId) throws GatewayException {
        return submit(fabricMspId, "receiveRetail", batchId, retailId);
    }

    @Override
    public String putOnShelf(String fabricMspId, String batchId) throws GatewayException {
        return submit(fabricMspId, "putOnShelf", batchId);
    }

    @Override
    public String sellProduct(String fabricMspId, String batchId) throws GatewayException {
        return submit(fabricMspId, "sellProduct", batchId);
    }

    @Override
    public String suspendBatch(String fabricMspId, String batchId, String reason) throws GatewayException {
        return submit(fabricMspId, "suspendBatch", batchId, reason);
    }

    @Override
    public String recallBatch(String fabricMspId, String batchId, String reason) throws GatewayException {
        return submit(fabricMspId, "recallBatch", batchId, reason);
    }

    @Override
    public String releaseBatch(String fabricMspId, String batchId, String targetStatus) throws GatewayException {
        return submit(fabricMspId, "releaseBatch", batchId, targetStatus);
    }
}
