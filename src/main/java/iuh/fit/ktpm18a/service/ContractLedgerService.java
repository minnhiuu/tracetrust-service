package iuh.fit.ktpm18a.service;

import iuh.fit.ktpm18a.entity.ContractDocument;
import iuh.fit.ktpm18a.entity.ContractLedgerEventType;
import iuh.fit.ktpm18a.entity.ContractSignature;
import iuh.fit.ktpm18a.entity.ExternalSaleRecord;
import iuh.fit.ktpm18a.entity.SupplyContract;

public interface ContractLedgerService {
    void recordContractCreated(SupplyContract contract, String signatureTransactionId);
    void recordDocumentAttached(SupplyContract contract, ContractDocument document, String signatureTransactionId);
    void recordDocumentVerified(SupplyContract contract, ContractDocument document, String signatureTransactionId);
    void recordDocumentRejected(SupplyContract contract, ContractDocument document, String signatureTransactionId);
    void recordContractSigned(SupplyContract contract, ContractSignature signature, String signatureTransactionId);
    void recordContractStatusChanged(
            SupplyContract contract,
            ContractLedgerEventType eventType,
            String signatureTransactionId
    );
    void recordExternalSale(SupplyContract contract, ExternalSaleRecord externalSaleRecord, String signatureTransactionId);
}
