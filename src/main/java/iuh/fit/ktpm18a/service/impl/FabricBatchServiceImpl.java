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

    @Override
    public String getBatch(String batchId)
            throws GatewayException {

        byte[] result = meatContract.evaluateTransaction(
                "MeatContract:getBatch",
                batchId
        );

        return new String(
                result,
                StandardCharsets.UTF_8
        );
    }
}
