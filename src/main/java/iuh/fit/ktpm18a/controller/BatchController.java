package iuh.fit.ktpm18a.controller;

import iuh.fit.ktpm18a.service.FabricBatchService;
import lombok.RequiredArgsConstructor;
import org.hyperledger.fabric.client.GatewayException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/batches")
@RequiredArgsConstructor
public class BatchController {

    private final FabricBatchService fabricBatchService;

    @GetMapping("/{batchId}")
    public ResponseEntity<String> getBatch(
            @PathVariable String batchId
    ) throws GatewayException {

        return ResponseEntity.ok(
                fabricBatchService.getBatch(batchId)
        );
    }
}