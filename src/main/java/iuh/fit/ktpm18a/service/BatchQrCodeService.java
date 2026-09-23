package iuh.fit.ktpm18a.service;

import iuh.fit.ktpm18a.dto.response.BatchQrCodeResponse;
import org.hyperledger.fabric.client.GatewayException;

public interface BatchQrCodeService {
    BatchQrCodeResponse generateForPackagedBatch(String fabricMspId, String batchId) throws GatewayException;

    BatchQrCodeResponse getByBatchId(String batchId);
}
