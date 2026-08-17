package iuh.fit.ktpm18a.service;

import org.hyperledger.fabric.client.GatewayException;

public interface FabricBatchService {
    // Queries
    boolean batchExists(String batchId) throws GatewayException;
    String getBatch(String batchId) throws GatewayException;
    String getBatchHistory(String batchId) throws GatewayException;

    // Farm
    String createBatch(String batchId, String farmId, String animalType, String quantity, String currentOwner, String createdAt) throws GatewayException;
    String updateHealthRecord(String batchId, String healthRecord) throws GatewayException;
    String requestTransport(String batchId) throws GatewayException;

    // Veterinary
    String verifyHealth(String batchId, String result) throws GatewayException;
    String inspectMeat(String batchId, String result) throws GatewayException;

    // Transport
    String acceptTransport(String batchId, String transportInfo) throws GatewayException;
    String deliverToSlaughter(String batchId) throws GatewayException;
    String transportToRetail(String batchId, String transportInfo) throws GatewayException;
    String deliverToRetail(String batchId) throws GatewayException;

    // Slaughter
    String receiveAtSlaughter(String batchId, String slaughterId) throws GatewayException;
    String recordSlaughter(String batchId, String slaughterInfo) throws GatewayException;
    String packageMeat(String batchId, String packageInfo) throws GatewayException;
    String transferToWholesale(String batchId) throws GatewayException;

    // Wholesale
    String receiveWholesale(String batchId, String wholesaleId) throws GatewayException;

    // Retail
    String receiveRetail(String batchId, String retailId) throws GatewayException;
    String putOnShelf(String batchId) throws GatewayException;
    String sellProduct(String batchId) throws GatewayException;

    // Regulator
    String suspendBatch(String batchId, String reason) throws GatewayException;
    String recallBatch(String batchId, String reason) throws GatewayException;
    String releaseBatch(String batchId, String targetStatus) throws GatewayException;
}
