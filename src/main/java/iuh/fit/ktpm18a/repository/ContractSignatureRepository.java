package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.ContractSignature;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContractSignatureRepository extends MongoRepository<ContractSignature, String> {
    List<ContractSignature> findByContractIdOrderBySignedAtAsc(String contractId);
    Optional<ContractSignature> findByContractIdAndSignerOrgId(String contractId, String signerOrgId);
    Optional<ContractSignature> findByContractIdAndSignerOrgCode(String contractId, String signerOrgCode);
}
