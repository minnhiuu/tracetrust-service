package iuh.fit.ktpm18a.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import iuh.fit.ktpm18a.dto.request.CancelSupplyContractRequest;
import iuh.fit.ktpm18a.dto.request.CreateSupplyContractRequest;
import iuh.fit.ktpm18a.dto.request.SellExternalContractRequest;
import iuh.fit.ktpm18a.dto.response.ContractDocumentResponse;
import iuh.fit.ktpm18a.dto.response.ContractLedgerEventResponse;
import iuh.fit.ktpm18a.dto.response.ContractSignatureResponse;
import iuh.fit.ktpm18a.dto.response.SignatureEvidenceResponse;
import iuh.fit.ktpm18a.dto.response.SupplyContractResponse;
import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.entity.ContractDocument;
import iuh.fit.ktpm18a.entity.ContractDocumentType;
import iuh.fit.ktpm18a.entity.ContractDocumentVerificationStatus;
import iuh.fit.ktpm18a.entity.ContractLedgerEvent;
import iuh.fit.ktpm18a.entity.ContractLedgerEventType;
import iuh.fit.ktpm18a.entity.ContractSignature;
import iuh.fit.ktpm18a.entity.ContractStatus;
import iuh.fit.ktpm18a.entity.ContractType;
import iuh.fit.ktpm18a.entity.ExternalSaleRecord;
import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.entity.OrganizationType;
import iuh.fit.ktpm18a.entity.SupplyContract;
import iuh.fit.ktpm18a.entity.TransportDestinationType;
import iuh.fit.ktpm18a.exception.AppException;
import iuh.fit.ktpm18a.exception.ErrorCode;
import iuh.fit.ktpm18a.repository.ContractDocumentRepository;
import iuh.fit.ktpm18a.repository.ContractLedgerEventRepository;
import iuh.fit.ktpm18a.repository.ContractSignatureRepository;
import iuh.fit.ktpm18a.repository.ExternalSaleRecordRepository;
import iuh.fit.ktpm18a.repository.OrganizationRepository;
import iuh.fit.ktpm18a.repository.SupplyContractRepository;
import iuh.fit.ktpm18a.service.ContractLedgerService;
import iuh.fit.ktpm18a.service.FabricAccessService;
import iuh.fit.ktpm18a.service.FabricBatchService;
import iuh.fit.ktpm18a.service.SignatureService;
import iuh.fit.ktpm18a.service.SupplyContractService;
import iuh.fit.ktpm18a.util.CryptoUtil;
import lombok.RequiredArgsConstructor;
import org.hyperledger.fabric.client.GatewayException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupplyContractServiceImpl implements SupplyContractService {

    private static final Path CONTRACT_STORAGE_DIRECTORY = Paths.get("uploads", "contracts");
    private static final String SOLD_EXTERNAL_STATUS = "SOLD_EXTERNAL";

    private final SupplyContractRepository supplyContractRepository;
    private final ContractDocumentRepository contractDocumentRepository;
    private final ContractSignatureRepository contractSignatureRepository;
    private final ContractLedgerEventRepository contractLedgerEventRepository;
    private final ExternalSaleRecordRepository externalSaleRecordRepository;
    private final OrganizationRepository organizationRepository;
    private final FabricAccessService fabricAccessService;
    private final FabricBatchService fabricBatchService;
    private final SignatureService signatureService;
    private final ContractLedgerService contractLedgerService;
    private final CryptoUtil cryptoUtil;
    private final ObjectMapper objectMapper;

    @Override
    public SupplyContractResponse create(CreateSupplyContractRequest request) {
        Organization fromOrganization = fabricAccessService.currentOrganization();
        Account account = fabricAccessService.currentAccount();
        ContractType contractType = requireContractType(request.getContractType());
        requireExpectedFromOrganization(fromOrganization, contractType);
        boolean externalCounterparty = isExternalContractType(contractType);
        Organization toOrganization = externalCounterparty
                ? null
                : requireOrganization(request.getToOrgId(), expectedToType(contractType));
        Organization transportOrganization = null;
        if (!externalCounterparty && StringUtils.hasText(request.getTransportOrgId())) {
            transportOrganization = requireOrganization(request.getTransportOrgId(), OrganizationType.TRANSPORT);
        }
        if (externalCounterparty) {
            requireExternalCounterparty(request);
        }
        String batchId = requireText(request.getBatchId());
        requireBatchNotExited(batchId);
        requireBatchOwnedBy(currentBatch(batchId), fromOrganization);

        String contractCode = StringUtils.hasText(request.getContractCode())
                ? request.getContractCode().trim()
                : buildContractCode(fromOrganization, contractType);
        if (supplyContractRepository.existsByContractCode(contractCode)) {
            throw new AppException(ErrorCode.CONTRACT_ORGANIZATION_INVALID);
        }

        SupplyContract contract = SupplyContract.builder()
                .contractCode(contractCode)
                .batchId(batchId)
                .contractType(contractType)
                .fromOrgId(fromOrganization.getId())
                .fromOrgCode(fromOrganization.getCode())
                .fromOrgName(fromOrganization.getName())
                .fromMspId(fromOrganization.getFabricMspId())
                .toOrgId(toOrganization != null ? toOrganization.getId() : null)
                .toOrgCode(toOrganization != null ? toOrganization.getCode() : null)
                .toOrgName(toOrganization != null ? toOrganization.getName() : null)
                .toMspId(toOrganization != null ? toOrganization.getFabricMspId() : null)
                .transportOrgId(transportOrganization != null ? transportOrganization.getId() : null)
                .transportOrgCode(transportOrganization != null ? transportOrganization.getCode() : null)
                .transportOrgName(transportOrganization != null ? transportOrganization.getName() : null)
                .transportMspId(transportOrganization != null ? transportOrganization.getFabricMspId() : null)
                .externalCounterparty(externalCounterparty)
                .externalCounterpartyName(trimToNull(request.getExternalCounterpartyName()))
                .externalCounterpartyTaxCode(trimToNull(request.getExternalCounterpartyTaxCode()))
                .externalCounterpartyAddress(trimToNull(request.getExternalCounterpartyAddress()))
                .externalCounterpartyRepresentative(trimToNull(request.getExternalCounterpartyRepresentative()))
                .externalCounterpartyPhone(trimToNull(request.getExternalCounterpartyPhone()))
                .externalCounterpartyEmail(trimToNull(request.getExternalCounterpartyEmail()))
                .contractStatus(ContractStatus.DRAFT)
                .terms(request.getTerms() == null ? Map.of() : request.getTerms())
                .requiresPaperDocument(request.isRequiresPaperDocument())
                .createdByAccountId(account.getId())
                .createdByEmail(account.getEmail())
                .issuedAt(Instant.now())
                .build();
        contract.setContractHash(hashContract(contract));
        contract = supplyContractRepository.save(contract);

        SignatureEvidenceResponse evidence = signatureService.signBusinessTransaction(
                "CREATE_SUPPLY_CONTRACT",
                contract.getBatchId(),
                contract
        );
        contractLedgerService.recordContractCreated(contract, evidence.getTransactionId());
        return toResponse(contract);
    }

    @Override
    public List<SupplyContractResponse> getVisibleContracts() {
        Organization currentOrganization = fabricAccessService.currentOrganization();

        Map<String, SupplyContract> merged = new LinkedHashMap<>();
        addVisibleContracts(merged, supplyContractRepository.findByFromOrgIdOrderByIssuedAtDesc(currentOrganization.getId()));
        addVisibleContracts(merged, supplyContractRepository.findByToOrgIdOrderByIssuedAtDesc(currentOrganization.getId()));
        addVisibleContracts(merged, supplyContractRepository.findByTransportOrgIdOrderByIssuedAtDesc(currentOrganization.getId()));
        if (StringUtils.hasText(currentOrganization.getCode())) {
            addVisibleContracts(merged, supplyContractRepository.findByFromOrgCodeOrderByIssuedAtDesc(currentOrganization.getCode()));
            addVisibleContracts(merged, supplyContractRepository.findByToOrgCodeOrderByIssuedAtDesc(currentOrganization.getCode()));
            addVisibleContracts(merged, supplyContractRepository.findByTransportOrgCodeOrderByIssuedAtDesc(currentOrganization.getCode()));
        }
        if (currentOrganization.getType() == OrganizationType.REGULATOR) {
            addVisibleContracts(merged, supplyContractRepository.findByExternalCounterpartyTrueOrderByIssuedAtDesc());
        }
        return merged.values().stream()
                .sorted((left, right) -> right.getIssuedAt().compareTo(left.getIssuedAt()))
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<SupplyContractResponse> getByBatchId(String batchId) {
        return supplyContractRepository.findByBatchIdOrderByIssuedAtDesc(batchId).stream()
                .filter(this::isCurrentOrgAllowedToView)
                .map(this::toResponse)
                .toList();
    }

    @Override
    public SupplyContractResponse getById(String contractId) {
        return toResponse(requireVisibleContract(contractId));
    }

    @Override
    public ContractDocumentResponse uploadDocument(String contractId, String documentType, MultipartFile file) {
        SupplyContract contract = requireVisibleContract(contractId);
        requireMutable(contract);
        Organization organization = fabricAccessService.currentOrganization();
        Account account = fabricAccessService.currentAccount();
        if (file == null || file.isEmpty()) {
            throw new AppException(ErrorCode.CONTRACT_DOCUMENT_INVALID);
        }

        byte[] content;
        try {
            content = file.getBytes();
            Files.createDirectories(CONTRACT_STORAGE_DIRECTORY);
        } catch (IOException e) {
            throw new AppException(ErrorCode.CONTRACT_DOCUMENT_INVALID);
        }

        String originalFilename = StringUtils.hasText(file.getOriginalFilename())
                ? file.getOriginalFilename()
                : "contract-document";
        String extension = extensionOf(originalFilename);
        String storedFileName = contract.getId() + "_" + UUID.randomUUID() + extension;
        Path targetPath = CONTRACT_STORAGE_DIRECTORY.resolve(storedFileName);
        try {
            Files.write(targetPath, content, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new AppException(ErrorCode.CONTRACT_DOCUMENT_INVALID);
        }

        ContractDocument document = ContractDocument.builder()
                .contractId(contract.getId())
                .batchId(contract.getBatchId())
                .documentType(parseDocumentType(documentType))
                .originalFileName(originalFilename)
                .storedFileName(storedFileName)
                .filePath(targetPath.toAbsolutePath().toString())
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .fileHash(cryptoUtil.calculateSHA256(content))
                .uploadedByAccountId(account.getId())
                .uploadedByEmail(account.getEmail())
                .uploadedByOrgId(organization.getId())
                .uploadedByOrgCode(organization.getCode())
                .uploadedByMspId(organization.getFabricMspId())
                .verificationStatus(ContractDocumentVerificationStatus.PENDING)
                .uploadedAt(Instant.now())
                .build();
        document = contractDocumentRepository.save(document);

        SignatureEvidenceResponse evidence = signatureService.signBusinessTransaction(
                "UPLOAD_CONTRACT_DOCUMENT",
                contract.getBatchId(),
                document
        );
        contractLedgerService.recordDocumentAttached(contract, document, evidence.getTransactionId());
        return toDocumentResponse(document);
    }

    @Override
    public byte[] downloadDocument(String documentId) {
        ContractDocument document = requireVisibleDocument(documentId);
        try {
            return Files.readAllBytes(Paths.get(document.getFilePath()));
        } catch (IOException e) {
            throw new AppException(ErrorCode.FILE_NOT_FOUND);
        }
    }

    @Override
    public ContractDocumentResponse getDocument(String documentId) {
        return toDocumentResponse(requireVisibleDocument(documentId));
    }

    @Override
    public ContractDocumentResponse verifyDocument(String documentId) {
        ContractDocument document = requireVisibleDocument(documentId);
        SupplyContract contract = requireVisibleContract(document.getContractId());
        requireDocumentReviewer(contract, document);
        Account account = fabricAccessService.currentAccount();
        Organization organization = fabricAccessService.currentOrganization();
        document.setVerificationStatus(ContractDocumentVerificationStatus.VERIFIED);
        document.setVerifiedByAccountId(account.getId());
        document.setVerifiedByEmail(account.getEmail());
        document.setVerifiedByOrgId(organization.getId());
        document.setVerifiedByMspId(organization.getFabricMspId());
        document.setVerifiedAt(Instant.now());
        document.setRejectionReason(null);
        document = contractDocumentRepository.save(document);

        SignatureEvidenceResponse evidence = signatureService.signBusinessTransaction(
                "VERIFY_CONTRACT_DOCUMENT",
                contract.getBatchId(),
                document
        );
        contractLedgerService.recordDocumentVerified(contract, document, evidence.getTransactionId());
        return toDocumentResponse(document);
    }

    @Override
    public ContractDocumentResponse rejectDocument(String documentId, String reason) {
        ContractDocument document = requireVisibleDocument(documentId);
        SupplyContract contract = requireVisibleContract(document.getContractId());
        requireDocumentReviewer(contract, document);
        Account account = fabricAccessService.currentAccount();
        Organization organization = fabricAccessService.currentOrganization();
        document.setVerificationStatus(ContractDocumentVerificationStatus.REJECTED);
        document.setVerifiedByAccountId(account.getId());
        document.setVerifiedByEmail(account.getEmail());
        document.setVerifiedByOrgId(organization.getId());
        document.setVerifiedByMspId(organization.getFabricMspId());
        document.setVerifiedAt(Instant.now());
        document.setRejectionReason(reason);
        document = contractDocumentRepository.save(document);

        SignatureEvidenceResponse evidence = signatureService.signBusinessTransaction(
                "REJECT_CONTRACT_DOCUMENT",
                contract.getBatchId(),
                document
        );
        contractLedgerService.recordDocumentRejected(contract, document, evidence.getTransactionId());
        return toDocumentResponse(document);
    }

    @Override
    public SupplyContractResponse sign(String contractId) {
        SupplyContract contract = requireVisibleContract(contractId);
        if (contract.isExternalCounterparty()) {
            throw new AppException(ErrorCode.CONTRACT_STATUS_INVALID);
        }
        if (contract.getContractStatus() == ContractStatus.ACTIVE
                || contract.getContractStatus() == ContractStatus.COMPLETED
                || contract.getContractStatus() == ContractStatus.CANCELLED) {
            throw new AppException(ErrorCode.CONTRACT_STATUS_INVALID);
        }
        Organization organization = fabricAccessService.currentOrganization();
        Account account = fabricAccessService.currentAccount();
        requireParty(contract, organization);
        String currentContractId = contract.getId();
        contractSignatureRepository.findByContractIdAndSignerOrgId(currentContractId, organization.getId())
                .or(() -> contractSignatureRepository.findByContractIdAndSignerOrgCode(
                        currentContractId,
                        organization.getCode()
                ))
                .ifPresent(signature -> {
                    throw new AppException(ErrorCode.CONTRACT_STATUS_INVALID);
                });

        SignatureEvidenceResponse evidence = signatureService.signBusinessTransaction(
                "SIGN_SUPPLY_CONTRACT",
                contract.getBatchId(),
                contract
        );
        ContractSignature signature = ContractSignature.builder()
                .contractId(contract.getId())
                .batchId(contract.getBatchId())
                .signerAccountId(account.getId())
                .signerEmail(account.getEmail())
                .signerOrgId(organization.getId())
                .signerOrgCode(organization.getCode())
                .signerOrgName(organization.getName())
                .signerMspId(organization.getFabricMspId())
                .signatureTransactionId(evidence.getTransactionId())
                .signedPayloadHash(evidence.getBusinessPayloadHash())
                .signedAt(Instant.now())
                .build();
        signature = contractSignatureRepository.save(signature);

        contract.setContractStatus(hasAllMandatorySignatures(contract)
                ? ContractStatus.SIGNED
                : ContractStatus.PARTIALLY_SIGNED);
        contract = supplyContractRepository.save(contract);
        contractLedgerService.recordContractSigned(contract, signature, evidence.getTransactionId());
        return toResponse(contract);
    }

    @Override
    public SupplyContractResponse activate(String contractId) {
        SupplyContract contract = requireVisibleContract(contractId);
        Organization organization = fabricAccessService.currentOrganization();
        requireActivator(contract, organization);
        if (!contract.isExternalCounterparty() && !hasAllMandatorySignatures(contract)) {
            throw new AppException(ErrorCode.CONTRACT_SIGNATURE_REQUIRED);
        }
        if (contract.isRequiresPaperDocument() && !hasVerifiedPaperContract(contract.getId())) {
            throw new AppException(ErrorCode.CONTRACT_DOCUMENT_REQUIRED);
        }
        if (contract.getContractStatus() != ContractStatus.SIGNED
                && contract.getContractStatus() != ContractStatus.PARTIALLY_SIGNED
                && contract.getContractStatus() != ContractStatus.DRAFT) {
            throw new AppException(ErrorCode.CONTRACT_STATUS_INVALID);
        }

        contract.setContractStatus(ContractStatus.ACTIVE);
        contract.setActivatedAt(Instant.now());
        contract = supplyContractRepository.save(contract);
        SignatureEvidenceResponse evidence = signatureService.signBusinessTransaction(
                "ACTIVATE_SUPPLY_CONTRACT",
                contract.getBatchId(),
                contract
        );
        contractLedgerService.recordContractStatusChanged(
                contract,
                ContractLedgerEventType.ACTIVATE_CONTRACT,
                evidence.getTransactionId()
        );
        return toResponse(contract);
    }

    @Override
    public SupplyContractResponse sellExternal(String contractId, SellExternalContractRequest request) {
        SupplyContract contract = requireVisibleContract(contractId);
        if (!contract.isExternalCounterparty() || !isExternalContractType(contract.getContractType())) {
            throw new AppException(ErrorCode.CONTRACT_STATUS_INVALID);
        }
        requireBatchNotExited(contract.getBatchId());
        Organization organization = fabricAccessService.currentOrganization();
        requireActivator(contract, organization);
        if (contract.getContractStatus() != ContractStatus.ACTIVE) {
            throw new AppException(ErrorCode.CONTRACT_STATUS_INVALID);
        }
        if (externalSaleRecordRepository.existsByContractId(contract.getId())) {
            throw new AppException(ErrorCode.CONTRACT_STATUS_INVALID);
        }

        String statusBeforeExit = currentBatchStatus(contract.getBatchId());
        requireExternalSaleStatus(contract.getContractType(), statusBeforeExit);
        Account account = fabricAccessService.currentAccount();
        ExternalSaleRecord externalSaleRecord = ExternalSaleRecord.builder()
                .contractId(contract.getId())
                .batchId(contract.getBatchId())
                .contractType(contract.getContractType())
                .statusBeforeExit(statusBeforeExit)
                .exitStatus(SOLD_EXTERNAL_STATUS)
                .exitReason(resolveExternalSaleReason(contract.getContractType(), request))
                .externalBuyerName(contract.getExternalCounterpartyName())
                .externalBuyerTaxCode(contract.getExternalCounterpartyTaxCode())
                .externalBuyerAddress(contract.getExternalCounterpartyAddress())
                .externalBuyerRepresentative(contract.getExternalCounterpartyRepresentative())
                .externalBuyerPhone(contract.getExternalCounterpartyPhone())
                .externalBuyerEmail(contract.getExternalCounterpartyEmail())
                .sellerOrgId(contract.getFromOrgId())
                .sellerOrgCode(contract.getFromOrgCode())
                .sellerOrgName(contract.getFromOrgName())
                .sellerMspId(contract.getFromMspId())
                .soldByAccountId(account.getId())
                .soldByEmail(account.getEmail())
                .exitedAt(Instant.now())
                .build();

        SignatureEvidenceResponse evidence = signatureService.signBusinessTransaction(
                "EXIT_CHAIN_EXTERNAL",
                contract.getBatchId(),
                externalSaleRecord
        );
        externalSaleRecord.setSignatureTransactionId(evidence.getTransactionId());
        externalSaleRecord = externalSaleRecordRepository.save(externalSaleRecord);

        contract.setContractStatus(ContractStatus.COMPLETED);
        contract.setCompletedAt(Instant.now());
        contract = supplyContractRepository.save(contract);
        contractLedgerService.recordExternalSale(contract, externalSaleRecord, evidence.getTransactionId());
        return toResponse(contract);
    }

    @Override
    public SupplyContractResponse complete(String contractId) {
        SupplyContract contract = requireVisibleContract(contractId);
        requireParty(contract, fabricAccessService.currentOrganization());
        if (contract.getContractStatus() != ContractStatus.ACTIVE) {
            throw new AppException(ErrorCode.CONTRACT_STATUS_INVALID);
        }
        contract.setContractStatus(ContractStatus.COMPLETED);
        contract.setCompletedAt(Instant.now());
        contract = supplyContractRepository.save(contract);
        SignatureEvidenceResponse evidence = signatureService.signBusinessTransaction(
                "COMPLETE_SUPPLY_CONTRACT",
                contract.getBatchId(),
                contract
        );
        contractLedgerService.recordContractStatusChanged(
                contract,
                ContractLedgerEventType.COMPLETE_CONTRACT,
                evidence.getTransactionId()
        );
        return toResponse(contract);
    }

    @Override
    public SupplyContractResponse cancel(String contractId, CancelSupplyContractRequest request) {
        SupplyContract contract = requireVisibleContract(contractId);
        requireParty(contract, fabricAccessService.currentOrganization());
        if (contract.getContractStatus() == ContractStatus.COMPLETED
                || contract.getContractStatus() == ContractStatus.CANCELLED) {
            throw new AppException(ErrorCode.CONTRACT_STATUS_INVALID);
        }
        contract.setContractStatus(ContractStatus.CANCELLED);
        contract.setCancelledAt(Instant.now());
        contract.setCancellationReason(request == null ? null : request.getReason());
        contract = supplyContractRepository.save(contract);
        SignatureEvidenceResponse evidence = signatureService.signBusinessTransaction(
                "CANCEL_SUPPLY_CONTRACT",
                contract.getBatchId(),
                contract
        );
        contractLedgerService.recordContractStatusChanged(
                contract,
                ContractLedgerEventType.CANCEL_CONTRACT,
                evidence.getTransactionId()
        );
        return toResponse(contract);
    }

    @Override
    public String requireActiveContractForTransfer(
            String batchId,
            TransportDestinationType destinationType,
            String contractId,
            Organization requesterOrganization,
            Organization destinationOrganization,
            Organization transportOrganization
    ) {
        requireBatchNotExited(batchId);
        ContractType contractType = contractTypeForDestination(destinationType);
        SupplyContract contract;
        if (StringUtils.hasText(contractId)) {
            contract = supplyContractRepository.findById(contractId)
                    .orElseThrow(() -> new AppException(ErrorCode.CONTRACT_NOT_FOUND));
            if (!batchId.equals(contract.getBatchId())
                    || contract.getContractType() != contractType
                    || contract.getContractStatus() != ContractStatus.ACTIVE) {
                throw new AppException(ErrorCode.CONTRACT_ACTIVE_REQUIRED);
            }
        } else {
            contract = supplyContractRepository
                    .findByBatchIdAndContractTypeAndContractStatus(
                            batchId,
                            contractType,
                            ContractStatus.ACTIVE
                    ).stream()
                    .filter(candidate -> contractMatchesTransfer(
                            candidate,
                            requesterOrganization,
                            destinationOrganization,
                            transportOrganization
                    ))
                    .findFirst()
                    .orElseThrow(() -> new AppException(ErrorCode.CONTRACT_ACTIVE_REQUIRED));
        }
        requireContractMatchesTransfer(contract, requesterOrganization, destinationOrganization, transportOrganization);
        return contract.getId();
    }

    private SupplyContract requireVisibleContract(String contractId) {
        SupplyContract contract = supplyContractRepository.findById(contractId)
                .orElseThrow(() -> new AppException(ErrorCode.CONTRACT_NOT_FOUND));
        if (!isCurrentOrgAllowedToView(contract)) {
            throw new AppException(ErrorCode.CONTRACT_PARTY_REQUIRED);
        }
        return contract;
    }

    private ContractDocument requireVisibleDocument(String documentId) {
        ContractDocument document = contractDocumentRepository.findById(documentId)
                .orElseThrow(() -> new AppException(ErrorCode.CONTRACT_DOCUMENT_NOT_FOUND));
        requireVisibleContract(document.getContractId());
        return document;
    }

    private boolean isCurrentOrgAllowedToView(SupplyContract contract) {
        Organization organization = fabricAccessService.currentOrganization();
        return isCurrentOrganization(contract.getFromOrgId(), contract.getFromOrgCode(), organization)
                || isCurrentOrganization(contract.getToOrgId(), contract.getToOrgCode(), organization)
                || isCurrentOrganization(contract.getTransportOrgId(), contract.getTransportOrgCode(), organization)
                || (contract.isExternalCounterparty() && organization.getType() == OrganizationType.REGULATOR);
    }

    private void requireParty(SupplyContract contract, Organization organization) {
        if (!isContractParty(contract, organization)) {
            throw new AppException(ErrorCode.CONTRACT_PARTY_REQUIRED);
        }
    }

    private void requireDocumentReviewer(SupplyContract contract, ContractDocument document) {
        Organization organization = fabricAccessService.currentOrganization();
        if (contract.isExternalCounterparty()
                && (isContractParty(contract, organization) || organization.getType() == OrganizationType.REGULATOR)) {
            return;
        }
        if (!isContractParty(contract, organization)) {
            throw new AppException(ErrorCode.CONTRACT_PARTY_REQUIRED);
        }
        if (isCurrentOrganization(document.getUploadedByOrgId(), document.getUploadedByOrgCode(), organization)) {
            throw new AppException(ErrorCode.CONTRACT_PARTY_REQUIRED);
        }
    }

    private void requireActivator(SupplyContract contract, Organization organization) {
        if (contract.isExternalCounterparty() && organization.getType() == OrganizationType.REGULATOR) {
            return;
        }
        requireParty(contract, organization);
    }

    private void requireMutable(SupplyContract contract) {
        if (contract.getContractStatus() == ContractStatus.COMPLETED
                || contract.getContractStatus() == ContractStatus.CANCELLED) {
            throw new AppException(ErrorCode.CONTRACT_STATUS_INVALID);
        }
    }

    private boolean hasAllMandatorySignatures(SupplyContract contract) {
        List<ContractSignature> signatures = contractSignatureRepository.findByContractIdOrderBySignedAtAsc(contract.getId());
        return hasPartySignature(contract.getFromOrgId(), contract.getFromOrgCode(), signatures)
                && hasPartySignature(contract.getToOrgId(), contract.getToOrgCode(), signatures);
    }

    private void addVisibleContracts(Map<String, SupplyContract> merged, List<SupplyContract> contracts) {
        contracts.forEach(contract -> merged.putIfAbsent(contract.getId(), contract));
    }

    private boolean isContractParty(SupplyContract contract, Organization organization) {
        return isCurrentOrganization(contract.getFromOrgId(), contract.getFromOrgCode(), organization)
                || isCurrentOrganization(contract.getToOrgId(), contract.getToOrgCode(), organization);
    }

    private boolean isCurrentOrganization(String orgId, String orgCode, Organization organization) {
        return organization.getId().equals(orgId)
                || (StringUtils.hasText(orgCode) && orgCode.equals(organization.getCode()));
    }

    private boolean hasPartySignature(String orgId, String orgCode, List<ContractSignature> signatures) {
        return signatures.stream().anyMatch(signature ->
                orgId.equals(signature.getSignerOrgId())
                        || (StringUtils.hasText(orgCode) && orgCode.equals(signature.getSignerOrgCode()))
        );
    }

    private boolean hasVerifiedPaperContract(String contractId) {
        return contractDocumentRepository.existsByContractIdAndDocumentTypeAndVerificationStatus(
                contractId,
                ContractDocumentType.PAPER_CONTRACT,
                ContractDocumentVerificationStatus.VERIFIED
        );
    }

    private Organization requireOrganization(String organizationId, OrganizationType expectedType) {
        if (!StringUtils.hasText(organizationId)) {
            throw new AppException(ErrorCode.CONTRACT_ORGANIZATION_INVALID);
        }
        return organizationRepository.findById(organizationId)
                .filter(organization -> organization.getType() == expectedType)
                .orElseThrow(() -> new AppException(ErrorCode.CONTRACT_ORGANIZATION_INVALID));
    }

    private ContractType requireContractType(ContractType contractType) {
        if (contractType == null) {
            throw new AppException(ErrorCode.CONTRACT_ORGANIZATION_INVALID);
        }
        return contractType;
    }

    private void requireExpectedFromOrganization(Organization organization, ContractType contractType) {
        if (organization.getType() != expectedFromType(contractType)) {
            throw new AppException(ErrorCode.CONTRACT_ORGANIZATION_INVALID);
        }
    }

    private OrganizationType expectedFromType(ContractType contractType) {
        return switch (contractType) {
            case FARM_TO_SLAUGHTER -> OrganizationType.FARM;
            case SLAUGHTER_TO_WHOLESALE -> OrganizationType.SLAUGHTER;
            case WHOLESALE_TO_RETAIL -> OrganizationType.WHOLESALE;
            case FARM_TO_EXTERNAL_BUYER -> OrganizationType.FARM;
            case SLAUGHTER_TO_EXTERNAL_BUYER -> OrganizationType.SLAUGHTER;
            case WHOLESALE_TO_EXTERNAL_BUYER -> OrganizationType.WHOLESALE;
        };
    }

    private OrganizationType expectedToType(ContractType contractType) {
        return switch (contractType) {
            case FARM_TO_SLAUGHTER -> OrganizationType.SLAUGHTER;
            case SLAUGHTER_TO_WHOLESALE -> OrganizationType.WHOLESALE;
            case WHOLESALE_TO_RETAIL -> OrganizationType.RETAIL;
            case FARM_TO_EXTERNAL_BUYER, SLAUGHTER_TO_EXTERNAL_BUYER, WHOLESALE_TO_EXTERNAL_BUYER -> null;
        };
    }

    private ContractType contractTypeForDestination(TransportDestinationType destinationType) {
        return switch (destinationType) {
            case SLAUGHTER -> ContractType.FARM_TO_SLAUGHTER;
            case WHOLESALE -> ContractType.SLAUGHTER_TO_WHOLESALE;
            case RETAIL -> ContractType.WHOLESALE_TO_RETAIL;
        };
    }

    private String buildContractCode(Organization organization, ContractType contractType) {
        return organization.getCode() + "-" + contractType.name() + "-" + Instant.now().toEpochMilli();
    }

    private boolean isExternalContractType(ContractType contractType) {
        return contractType == ContractType.FARM_TO_EXTERNAL_BUYER
                || contractType == ContractType.SLAUGHTER_TO_EXTERNAL_BUYER
                || contractType == ContractType.WHOLESALE_TO_EXTERNAL_BUYER;
    }

    private void requireExternalCounterparty(CreateSupplyContractRequest request) {
        if (!StringUtils.hasText(request.getExternalCounterpartyName())
                || !StringUtils.hasText(request.getExternalCounterpartyTaxCode())
                || !StringUtils.hasText(request.getExternalCounterpartyAddress())
                || !StringUtils.hasText(request.getExternalCounterpartyRepresentative())
                || !StringUtils.hasText(request.getExternalCounterpartyPhone())
                || !StringUtils.hasText(request.getExternalCounterpartyEmail())) {
            throw new AppException(ErrorCode.CONTRACT_ORGANIZATION_INVALID);
        }
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String currentBatchStatus(String batchId) {
        String status = currentBatch(batchId).path("status").asText(null);
        if (!StringUtils.hasText(status)) {
            throw new AppException(ErrorCode.TRACE_DATA_UNAVAILABLE);
        }
        return status;
    }

    private JsonNode currentBatch(String batchId) {
        try {
            return objectMapper.readTree(fabricBatchService.getBatch(fabricAccessService.currentFabricMspId(), batchId));
        } catch (GatewayException e) {
            throw new AppException(ErrorCode.TRACE_DATA_UNAVAILABLE);
        } catch (JsonProcessingException e) {
            throw new AppException(ErrorCode.TRACE_DATA_UNAVAILABLE);
        }
    }

    private void requireBatchNotExited(String batchId) {
        if (externalSaleRecordRepository.existsByBatchId(batchId)) {
            throw new AppException(ErrorCode.BATCH_ALREADY_EXITED_CHAIN);
        }
    }

    private void requireBatchOwnedBy(JsonNode batch, Organization organization) {
        if (matchesOrganization(text(batch, "currentOwner"), organization)
                || matchesOrganization(text(batch, "farmId"), organization)
                || equalsText(text(batch, "currentOwnerMsp"), organization.getFabricMspId())) {
            return;
        }
        throw new AppException(ErrorCode.CONTRACT_ORGANIZATION_INVALID);
    }

    private void requireContractMatchesTransfer(
            SupplyContract contract,
            Organization requesterOrganization,
            Organization destinationOrganization,
            Organization transportOrganization
    ) {
        if (!contractMatchesTransfer(contract, requesterOrganization, destinationOrganization, transportOrganization)) {
            throw new AppException(ErrorCode.CONTRACT_ACTIVE_REQUIRED);
        }
    }

    private boolean contractMatchesTransfer(
            SupplyContract contract,
            Organization requesterOrganization,
            Organization destinationOrganization,
            Organization transportOrganization
    ) {
        if (contract.isExternalCounterparty()
                || !isCurrentOrganization(contract.getFromOrgId(), contract.getFromOrgCode(), requesterOrganization)
                || !isCurrentOrganization(contract.getToOrgId(), contract.getToOrgCode(), destinationOrganization)) {
            return false;
        }
        if (StringUtils.hasText(contract.getTransportOrgId()) || StringUtils.hasText(contract.getTransportOrgCode())) {
            return isCurrentOrganization(contract.getTransportOrgId(), contract.getTransportOrgCode(), transportOrganization);
        }
        return true;
    }

    private boolean matchesOrganization(String value, Organization organization) {
        return equalsText(value, organization.getId())
                || equalsText(value, organization.getCode())
                || equalsText(value, organization.getName())
                || equalsText(value, organization.getFabricMspId());
    }

    private void requireExternalSaleStatus(ContractType contractType, String status) {
        boolean valid = switch (contractType) {
            case FARM_TO_EXTERNAL_BUYER -> Set.of("CREATED", "RAISING", "VETERINARY_APPROVED").contains(status);
            case SLAUGHTER_TO_EXTERNAL_BUYER -> "PACKAGED".equals(status);
            case WHOLESALE_TO_EXTERNAL_BUYER -> "RECEIVED_BY_WHOLESALE".equals(status);
            default -> false;
        };
        if (!valid) {
            throw new AppException(ErrorCode.CONTRACT_STATUS_INVALID);
        }
    }

    private String resolveExternalSaleReason(ContractType contractType, SellExternalContractRequest request) {
        if (request != null && StringUtils.hasText(request.getNote())) {
            return request.getNote().trim();
        }
        return contractType == ContractType.FARM_TO_EXTERNAL_BUYER
                ? "Lô rời chuỗi TraceTrust trước khâu mổ/đóng gói."
                : "Lô rời chuỗi TraceTrust sau khi đã đóng gói hoặc nhập bán sỉ.";
    }

    private String requireText(String value) {
        if (!StringUtils.hasText(value)) {
            throw new AppException(ErrorCode.CONTRACT_ORGANIZATION_INVALID);
        }
        return value.trim();
    }

    private String text(JsonNode node, String fieldName) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return null;
        }
        JsonNode field = node.get(fieldName);
        return field != null && !field.isNull() ? field.asText() : null;
    }

    private boolean equalsText(String left, String right) {
        return StringUtils.hasText(left) && StringUtils.hasText(right) && left.equalsIgnoreCase(right);
    }

    private String hashContract(SupplyContract contract) {
        return cryptoUtil.calculateSHA256(canonicalContractJson(contract).getBytes(StandardCharsets.UTF_8));
    }

    private String canonicalContractJson(SupplyContract contract) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("contractCode", contract.getContractCode());
        payload.put("batchId", contract.getBatchId());
        payload.put("contractType", contract.getContractType());
        payload.put("fromMspId", contract.getFromMspId());
        payload.put("toMspId", contract.getToMspId());
        payload.put("transportMspId", contract.getTransportMspId());
        payload.put("externalCounterparty", contract.isExternalCounterparty());
        payload.put("externalCounterpartyName", contract.getExternalCounterpartyName());
        payload.put("externalCounterpartyTaxCode", contract.getExternalCounterpartyTaxCode());
        payload.put("externalCounterpartyAddress", contract.getExternalCounterpartyAddress());
        payload.put("externalCounterpartyRepresentative", contract.getExternalCounterpartyRepresentative());
        payload.put("externalCounterpartyPhone", contract.getExternalCounterpartyPhone());
        payload.put("externalCounterpartyEmail", contract.getExternalCounterpartyEmail());
        payload.put("terms", contract.getTerms());
        payload.put("requiresPaperDocument", contract.isRequiresPaperDocument());
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize contract payload", e);
        }
    }

    private ContractDocumentType parseDocumentType(String value) {
        if (!StringUtils.hasText(value)) {
            return ContractDocumentType.PAPER_CONTRACT;
        }
        try {
            return ContractDocumentType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new AppException(ErrorCode.CONTRACT_DOCUMENT_INVALID);
        }
    }

    private String extensionOf(String filename) {
        String cleanName = StringUtils.cleanPath(filename);
        int dotIndex = cleanName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == cleanName.length() - 1) {
            return "";
        }
        return cleanName.substring(dotIndex);
    }

    private SupplyContractResponse toResponse(SupplyContract contract) {
        return SupplyContractResponse.builder()
                .id(contract.getId())
                .contractCode(contract.getContractCode())
                .batchId(contract.getBatchId())
                .contractType(contract.getContractType())
                .fromOrgId(contract.getFromOrgId())
                .fromOrgCode(contract.getFromOrgCode())
                .fromOrgName(contract.getFromOrgName())
                .fromMspId(contract.getFromMspId())
                .toOrgId(contract.getToOrgId())
                .toOrgCode(contract.getToOrgCode())
                .toOrgName(contract.getToOrgName())
                .toMspId(contract.getToMspId())
                .transportOrgId(contract.getTransportOrgId())
                .transportOrgCode(contract.getTransportOrgCode())
                .transportOrgName(contract.getTransportOrgName())
                .transportMspId(contract.getTransportMspId())
                .externalCounterparty(contract.isExternalCounterparty())
                .externalCounterpartyName(contract.getExternalCounterpartyName())
                .externalCounterpartyTaxCode(contract.getExternalCounterpartyTaxCode())
                .externalCounterpartyAddress(contract.getExternalCounterpartyAddress())
                .externalCounterpartyRepresentative(contract.getExternalCounterpartyRepresentative())
                .externalCounterpartyPhone(contract.getExternalCounterpartyPhone())
                .externalCounterpartyEmail(contract.getExternalCounterpartyEmail())
                .contractStatus(contract.getContractStatus())
                .terms(contract.getTerms())
                .contractHash(contract.getContractHash())
                .requiresPaperDocument(contract.isRequiresPaperDocument())
                .createdByEmail(contract.getCreatedByEmail())
                .issuedAt(contract.getIssuedAt())
                .activatedAt(contract.getActivatedAt())
                .completedAt(contract.getCompletedAt())
                .cancelledAt(contract.getCancelledAt())
                .cancellationReason(contract.getCancellationReason())
                .documents(contractDocumentRepository.findByContractIdOrderByUploadedAtDesc(contract.getId()).stream()
                        .map(this::toDocumentResponse)
                        .toList())
                .signatures(contractSignatureRepository.findByContractIdOrderBySignedAtAsc(contract.getId()).stream()
                        .map(this::toSignatureResponse)
                        .toList())
                .ledgerEvents(contractLedgerEventRepository.findByContractIdOrderByOccurredAtAsc(contract.getId()).stream()
                        .map(this::toLedgerEventResponse)
                        .toList())
                .build();
    }

    private ContractDocumentResponse toDocumentResponse(ContractDocument document) {
        return ContractDocumentResponse.builder()
                .id(document.getId())
                .contractId(document.getContractId())
                .batchId(document.getBatchId())
                .documentType(document.getDocumentType())
                .originalFileName(document.getOriginalFileName())
                .contentType(document.getContentType())
                .fileSize(document.getFileSize())
                .fileHash(document.getFileHash())
                .uploadedByEmail(document.getUploadedByEmail())
                .uploadedByOrgCode(document.getUploadedByOrgCode())
                .uploadedByMspId(document.getUploadedByMspId())
                .verificationStatus(document.getVerificationStatus())
                .verifiedByEmail(document.getVerifiedByEmail())
                .verifiedByMspId(document.getVerifiedByMspId())
                .uploadedAt(document.getUploadedAt())
                .verifiedAt(document.getVerifiedAt())
                .rejectionReason(document.getRejectionReason())
                .build();
    }

    private ContractSignatureResponse toSignatureResponse(ContractSignature signature) {
        return ContractSignatureResponse.builder()
                .id(signature.getId())
                .contractId(signature.getContractId())
                .batchId(signature.getBatchId())
                .signerEmail(signature.getSignerEmail())
                .signerOrgCode(signature.getSignerOrgCode())
                .signerOrgName(signature.getSignerOrgName())
                .signerMspId(signature.getSignerMspId())
                .signatureTransactionId(signature.getSignatureTransactionId())
                .signedPayloadHash(signature.getSignedPayloadHash())
                .signedAt(signature.getSignedAt())
                .build();
    }

    private ContractLedgerEventResponse toLedgerEventResponse(ContractLedgerEvent event) {
        return ContractLedgerEventResponse.builder()
                .id(event.getId())
                .contractId(event.getContractId())
                .batchId(event.getBatchId())
                .eventType(event.getEventType())
                .payloadHash(event.getPayloadHash())
                .actorEmail(event.getActorEmail())
                .actorOrgCode(event.getActorOrgCode())
                .actorMspId(event.getActorMspId())
                .signatureTransactionId(event.getSignatureTransactionId())
                .fabricTxId(event.getFabricTxId())
                .syncStatus(event.getSyncStatus())
                .occurredAt(event.getOccurredAt())
                .build();
    }
}
