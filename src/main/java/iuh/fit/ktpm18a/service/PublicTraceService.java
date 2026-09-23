package iuh.fit.ktpm18a.service;

import iuh.fit.ktpm18a.dto.response.PublicTraceResponse;

public interface PublicTraceService {
    PublicTraceResponse traceBatch(String batchId);
}
