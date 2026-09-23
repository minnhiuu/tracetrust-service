package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.BatchIndex;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BatchIndexRepository extends MongoRepository<BatchIndex, String> {
    Optional<BatchIndex> findByBatchId(String batchId);
    List<BatchIndex> findAllByOrderByLastSeenAtDesc();
}
