package iuh.fit.ktpm18a.service;

import org.hyperledger.fabric.client.GatewayException;

public interface FabricBatchService {
    // Queries
    default boolean batchExists(String batchId) throws GatewayException {
        return batchExists(null, batchId);
    }

    boolean batchExists(String fabricMspId, String batchId) throws GatewayException;

    default String getBatch(String batchId) throws GatewayException {
        return getBatch(null, batchId);
    }

    String getBatch(String fabricMspId, String batchId) throws GatewayException;

    default String getBatchHistory(String batchId) throws GatewayException {
        return getBatchHistory(null, batchId);
    }

    String getBatchHistory(String fabricMspId, String batchId) throws GatewayException;

    // Farm
    default String createBatch(String batchId, String farmId, String animalType, String quantity, String currentOwner, String createdAt) throws GatewayException {
        return createBatch(null, batchId, farmId, animalType, quantity, currentOwner, createdAt);
    }

    String createBatch(String fabricMspId, String batchId, String farmId, String animalType, String quantity, String currentOwner, String createdAt) throws GatewayException;

    default String updateHealthRecord(String batchId, String healthRecord) throws GatewayException {
        return updateHealthRecord(null, batchId, healthRecord);
    }

    String updateHealthRecord(String fabricMspId, String batchId, String healthRecord) throws GatewayException;

    default String requestTransport(String batchId) throws GatewayException {
        return requestTransport(null, batchId);
    }

    String requestTransport(String fabricMspId, String batchId) throws GatewayException;

    // Veterinary
    default String verifyHealth(String batchId, String result) throws GatewayException {
        return verifyHealth(null, batchId, result);
    }

    String verifyHealth(String fabricMspId, String batchId, String result) throws GatewayException;

    default String inspectMeat(String batchId, String result) throws GatewayException {
        return inspectMeat(null, batchId, result);
    }

    String inspectMeat(String fabricMspId, String batchId, String result) throws GatewayException;

    // Transport
    default String acceptTransport(String batchId, String transportInfo) throws GatewayException {
        return acceptTransport(null, batchId, transportInfo);
    }

    String acceptTransport(String fabricMspId, String batchId, String transportInfo) throws GatewayException;

    default String deliverToSlaughter(String batchId) throws GatewayException {
        return deliverToSlaughter(null, batchId);
    }

    String deliverToSlaughter(String fabricMspId, String batchId) throws GatewayException;

    default String transportToRetail(String batchId, String transportInfo) throws GatewayException {
        return transportToRetail(null, batchId, transportInfo);
    }

    String transportToRetail(String fabricMspId, String batchId, String transportInfo) throws GatewayException;

    default String deliverToRetail(String batchId) throws GatewayException {
        return deliverToRetail(null, batchId);
    }

    String deliverToRetail(String fabricMspId, String batchId) throws GatewayException;

    // Slaughter
    default String receiveAtSlaughter(String batchId, String slaughterId) throws GatewayException {
        return receiveAtSlaughter(null, batchId, slaughterId);
    }

    String receiveAtSlaughter(String fabricMspId, String batchId, String slaughterId) throws GatewayException;

    default String recordSlaughter(String batchId, String slaughterInfo) throws GatewayException {
        return recordSlaughter(null, batchId, slaughterInfo);
    }

    String recordSlaughter(String fabricMspId, String batchId, String slaughterInfo) throws GatewayException;

    default String packageMeat(String batchId, String packageInfo) throws GatewayException {
        return packageMeat(null, batchId, packageInfo);
    }

    String packageMeat(String fabricMspId, String batchId, String packageInfo) throws GatewayException;

    default String transferToWholesale(String batchId) throws GatewayException {
        return transferToWholesale(null, batchId);
    }

    String transferToWholesale(String fabricMspId, String batchId) throws GatewayException;

    // Wholesale
    default String receiveWholesale(String batchId, String wholesaleId) throws GatewayException {
        return receiveWholesale(null, batchId, wholesaleId);
    }

    String receiveWholesale(String fabricMspId, String batchId, String wholesaleId) throws GatewayException;

    // Retail
    default String receiveRetail(String batchId, String retailId) throws GatewayException {
        return receiveRetail(null, batchId, retailId);
    }

    String receiveRetail(String fabricMspId, String batchId, String retailId) throws GatewayException;

    default String putOnShelf(String batchId) throws GatewayException {
        return putOnShelf(null, batchId);
    }

    String putOnShelf(String fabricMspId, String batchId) throws GatewayException;

    default String sellProduct(String batchId) throws GatewayException {
        return sellProduct(null, batchId);
    }

    String sellProduct(String fabricMspId, String batchId) throws GatewayException;

    // Regulator
    default String suspendBatch(String batchId, String reason) throws GatewayException {
        return suspendBatch(null, batchId, reason);
    }

    String suspendBatch(String fabricMspId, String batchId, String reason) throws GatewayException;

    default String recallBatch(String batchId, String reason) throws GatewayException {
        return recallBatch(null, batchId, reason);
    }

    String recallBatch(String fabricMspId, String batchId, String reason) throws GatewayException;

    default String releaseBatch(String batchId, String targetStatus) throws GatewayException {
        return releaseBatch(null, batchId, targetStatus);
    }

    String releaseBatch(String fabricMspId, String batchId, String targetStatus) throws GatewayException;
}
