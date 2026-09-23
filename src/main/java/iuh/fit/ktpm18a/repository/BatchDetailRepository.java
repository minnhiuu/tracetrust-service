package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.BatchDetail;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BatchDetailRepository extends MongoRepository<BatchDetail, String> {
    Optional<BatchDetail> findByBatchId(String batchId);
}
