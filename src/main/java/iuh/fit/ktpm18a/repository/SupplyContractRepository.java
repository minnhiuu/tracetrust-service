package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.ContractStatus;
import iuh.fit.ktpm18a.entity.ContractType;
import iuh.fit.ktpm18a.entity.SupplyContract;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplyContractRepository extends MongoRepository<SupplyContract, String> {
    Optional<SupplyContract> findByContractCode(String contractCode);
    List<SupplyContract> findAllByOrderByIssuedAtDesc();
    List<SupplyContract> findByBatchIdOrderByIssuedAtDesc(String batchId);
    List<SupplyContract> findByFromOrgIdOrderByIssuedAtDesc(String fromOrgId);
    List<SupplyContract> findByToOrgIdOrderByIssuedAtDesc(String toOrgId);
    List<SupplyContract> findByFromOrgCodeOrderByIssuedAtDesc(String fromOrgCode);
    List<SupplyContract> findByToOrgCodeOrderByIssuedAtDesc(String toOrgCode);
    List<SupplyContract> findByTransportOrgIdOrderByIssuedAtDesc(String transportOrgId);
    List<SupplyContract> findByTransportOrgCodeOrderByIssuedAtDesc(String transportOrgCode);
    List<SupplyContract> findByExternalCounterpartyTrueOrderByIssuedAtDesc();
    Optional<SupplyContract> findFirstByBatchIdAndContractTypeAndContractStatus(
            String batchId,
            ContractType contractType,
            ContractStatus contractStatus
    );
    List<SupplyContract> findByBatchIdAndContractTypeAndContractStatus(
            String batchId,
            ContractType contractType,
            ContractStatus contractStatus
    );
    boolean existsByContractCode(String contractCode);
}
