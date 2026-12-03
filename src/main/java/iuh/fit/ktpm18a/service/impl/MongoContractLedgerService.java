package iuh.fit.ktpm18a.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.entity.ContractDocument;
import iuh.fit.ktpm18a.entity.ContractLedgerEvent;
import iuh.fit.ktpm18a.entity.ContractLedgerEventType;
import iuh.fit.ktpm18a.entity.ContractLedgerSyncStatus;
import iuh.fit.ktpm18a.entity.ContractSignature;
import iuh.fit.ktpm18a.entity.ExternalSaleRecord;
import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.entity.SupplyContract;
import iuh.fit.ktpm18a.repository.ContractLedgerEventRepository;
import iuh.fit.ktpm18a.service.ContractLedgerService;
import iuh.fit.ktpm18a.service.FabricAccessService;
import iuh.fit.ktpm18a.util.CryptoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MongoContractLedgerService implements ContractLedgerService {

    private final ContractLedgerEventRepository contractLedgerEventRepository;
    private final FabricAccessService fabricAccessService;
    private final CryptoUtil cryptoUtil;
    private final ObjectMapper objectMapper;

    @Override
    public void recordContractCreated(SupplyContract contract, String signatureTransactionId) {
        record(contract, ContractLedgerEventType.CREATE_CONTRACT, contractPayload(contract), signatureTransactionId);
    }

    @Override
    public void recordDocumentAttached(SupplyContract contract, ContractDocument document, String signatureTransactionId) {
        record(contract, ContractLedgerEventType.UPLOAD_CONTRACT_DOCUMENT, documentPayload(document), signatureTransactionId);
    }

    @Override
    public void recordDocumentVerified(SupplyContract contract, ContractDocument document, String signatureTransactionId) {
        record(contract, ContractLedgerEventType.VERIFY_CONTRACT_DOCUMENT, documentPayload(document), signatureTransactionId);
    }

    @Override
    public void recordDocumentRejected(SupplyContract contract, ContractDocument document, String signatureTransactionId) {
        record(contract, ContractLedgerEventType.REJECT_CONTRACT_DOCUMENT, documentPayload(document), signatureTransactionId);
    }

    @Override
    public void recordContractSigned(SupplyContract contract, ContractSignature signature, String signatureTransactionId) {
        record(contract, ContractLedgerEventType.SIGN_CONTRACT, signaturePayload(signature), signatureTransactionId);
    }

    @Override
    public void recordContractStatusChanged(
            SupplyContract contract,
            ContractLedgerEventType eventType,
            String signatureTransactionId
    ) {
        record(contract, eventType, contractPayload(contract), signatureTransactionId);
    }

    @Override
    public void recordExternalSale(
            SupplyContract contract,
            ExternalSaleRecord externalSaleRecord,
            String signatureTransactionId
    ) {
        record(contract, ContractLedgerEventType.EXIT_CHAIN_EXTERNAL, externalSalePayload(externalSaleRecord), signatureTransactionId);
    }

    private void record(
            SupplyContract contract,
            ContractLedgerEventType eventType,
            Map<String, Object> payload,
            String signatureTransactionId
    ) {
        Account account = fabricAccessService.currentAccount();
        Organization organization = fabricAccessService.currentOrganization();
        String payloadJson = toJson(payload);
        ContractLedgerEvent event = ContractLedgerEvent.builder()
                .contractId(contract.getId())
                .batchId(contract.getBatchId())
                .eventType(eventType)
                .eventPayloadJson(payloadJson)
                .payloadHash(cryptoUtil.calculateSHA256(payloadJson.getBytes(StandardCharsets.UTF_8)))
                .actorAccountId(account.getId())
                .actorEmail(account.getEmail())
                .actorOrgId(organization.getId())
                .actorOrgCode(organization.getCode())
                .actorMspId(organization.getFabricMspId())
                .signatureTransactionId(signatureTransactionId)
                .fabricTxId(null)
                .syncStatus(ContractLedgerSyncStatus.SKIPPED)
                .occurredAt(Instant.now())
                .build();
        contractLedgerEventRepository.save(event);
    }

    private Map<String, Object> contractPayload(SupplyContract contract) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("contractId", contract.getId());
        payload.put("contractCode", contract.getContractCode());
        payload.put("batchId", contract.getBatchId());
        payload.put("contractType", contract.getContractType());
        payload.put("fromMspId", contract.getFromMspId());
        payload.put("toMspId", contract.getToMspId());
        payload.put("transportMspId", contract.getTransportMspId());
        payload.put("externalCounterparty", contract.isExternalCounterparty());
        payload.put("externalCounterpartyName", contract.getExternalCounterpartyName());
        payload.put("externalCounterpartyTaxCode", contract.getExternalCounterpartyTaxCode());
        payload.put("contractStatus", contract.getContractStatus());
        payload.put("contractHash", contract.getContractHash());
        payload.put("requiresPaperDocument", contract.isRequiresPaperDocument());
        return payload;
    }

    private Map<String, Object> documentPayload(ContractDocument document) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("documentId", document.getId());
        payload.put("contractId", document.getContractId());
        payload.put("batchId", document.getBatchId());
        payload.put("documentType", document.getDocumentType());
        payload.put("fileHash", document.getFileHash());
        payload.put("verificationStatus", document.getVerificationStatus());
        payload.put("uploadedByMspId", document.getUploadedByMspId());
        payload.put("verifiedByMspId", document.getVerifiedByMspId());
        return payload;
    }

    private Map<String, Object> signaturePayload(ContractSignature signature) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("signatureId", signature.getId());
        payload.put("contractId", signature.getContractId());
        payload.put("batchId", signature.getBatchId());
        payload.put("signerMspId", signature.getSignerMspId());
        payload.put("signatureTransactionId", signature.getSignatureTransactionId());
        payload.put("signedPayloadHash", signature.getSignedPayloadHash());
        return payload;
    }

    private Map<String, Object> externalSalePayload(ExternalSaleRecord externalSaleRecord) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("externalSaleId", externalSaleRecord.getId());
        payload.put("contractId", externalSaleRecord.getContractId());
        payload.put("batchId", externalSaleRecord.getBatchId());
        payload.put("contractType", externalSaleRecord.getContractType());
        payload.put("statusBeforeExit", externalSaleRecord.getStatusBeforeExit());
        payload.put("exitStatus", externalSaleRecord.getExitStatus());
        payload.put("externalBuyerName", externalSaleRecord.getExternalBuyerName());
        payload.put("externalBuyerTaxCode", externalSaleRecord.getExternalBuyerTaxCode());
        payload.put("sellerOrgCode", externalSaleRecord.getSellerOrgCode());
        payload.put("sellerMspId", externalSaleRecord.getSellerMspId());
        payload.put("exitedAt", externalSaleRecord.getExitedAt());
        return payload;
    }

    private String toJson(Map<String, Object> payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize contract ledger payload", e);
        }
    }
}
