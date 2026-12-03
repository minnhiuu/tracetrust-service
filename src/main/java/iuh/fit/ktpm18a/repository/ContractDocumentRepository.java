package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.ContractDocument;
import iuh.fit.ktpm18a.entity.ContractDocumentType;
import iuh.fit.ktpm18a.entity.ContractDocumentVerificationStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContractDocumentRepository extends MongoRepository<ContractDocument, String> {
    List<ContractDocument> findByContractIdOrderByUploadedAtDesc(String contractId);
    boolean existsByContractIdAndDocumentTypeAndVerificationStatus(
            String contractId,
            ContractDocumentType documentType,
            ContractDocumentVerificationStatus verificationStatus
    );
}
