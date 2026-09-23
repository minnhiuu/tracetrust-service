package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.SignatureTransaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SignatureTransactionRepository extends MongoRepository<SignatureTransaction, String> {
    Optional<SignatureTransaction> findByTransactionId(String transactionId);
    boolean existsByTransactionId(String transactionId);
    List<SignatureTransaction> findByBatchIdOrderBySignedTimeDesc(String batchId);
}
