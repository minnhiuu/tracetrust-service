package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.ExternalSaleRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExternalSaleRecordRepository extends MongoRepository<ExternalSaleRecord, String> {
    Optional<ExternalSaleRecord> findTopByBatchIdOrderByExitedAtDesc(String batchId);
    boolean existsByContractId(String contractId);
    boolean existsByBatchId(String batchId);
}
