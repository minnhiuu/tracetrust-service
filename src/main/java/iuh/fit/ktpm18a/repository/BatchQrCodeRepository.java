package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.BatchQrCode;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BatchQrCodeRepository extends MongoRepository<BatchQrCode, String> {
    Optional<BatchQrCode> findByBatchId(String batchId);
}
