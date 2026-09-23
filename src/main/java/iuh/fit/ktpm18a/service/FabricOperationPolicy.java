package iuh.fit.ktpm18a.service;

import iuh.fit.ktpm18a.fabric.BatchOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FabricOperationPolicy {

    private final FabricAccessService fabricAccessService;

    public String requireAllowed(BatchOperation operation) {
        return fabricAccessService.requireCurrentOrg(operation.getRequiredMspId());
    }
}
