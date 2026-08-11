package iuh.fit.ktpm18a.service;

import org.hyperledger.fabric.client.GatewayException;

public interface FabricBatchService {
    String getBatch(String batchId) throws GatewayException;
}

