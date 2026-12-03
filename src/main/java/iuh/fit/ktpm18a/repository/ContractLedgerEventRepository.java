package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.ContractLedgerEvent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContractLedgerEventRepository extends MongoRepository<ContractLedgerEvent, String> {
    List<ContractLedgerEvent> findByContractIdOrderByOccurredAtAsc(String contractId);
}
