package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.QualityAlert;
import iuh.fit.ktpm18a.entity.QualityAlertStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QualityAlertRepository extends MongoRepository<QualityAlert, String> {
    List<QualityAlert> findAllByOrderByReportedAtDesc();
    List<QualityAlert> findByBatchIdOrderByReportedAtDesc(String batchId);
    List<QualityAlert> findByAlertStatusOrderByReportedAtDesc(QualityAlertStatus alertStatus);
}
