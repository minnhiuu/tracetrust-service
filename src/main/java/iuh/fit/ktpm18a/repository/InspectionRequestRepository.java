package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.InspectionRequest;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InspectionRequestRepository extends MongoRepository<InspectionRequest, String> {
    Optional<InspectionRequest> findTopByBatchIdOrderByRequestedAtDesc(String batchId);
    List<InspectionRequest> findByVeterinaryMspIdOrderByRequestedAtDesc(String veterinaryMspId);
    List<InspectionRequest> findByFarmMspIdOrderByRequestedAtDesc(String farmMspId);
    List<InspectionRequest> findByVeterinaryOrganizationIdOrderByRequestedAtDesc(String veterinaryOrganizationId);
    List<InspectionRequest> findByRequesterOrgIdOrderByRequestedAtDesc(String requesterOrgId);
    List<InspectionRequest> findByTargetOrgIdOrderByRequestedAtDesc(String targetOrgId);
    List<InspectionRequest> findByFarmOrgIdOrderByRequestedAtDesc(String farmOrgId);
}
