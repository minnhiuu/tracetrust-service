package iuh.fit.ktpm18a.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import iuh.fit.ktpm18a.dto.request.SignatureSignRequest;
import iuh.fit.ktpm18a.dto.request.SignatureVerifyRequest;
import iuh.fit.ktpm18a.dto.response.SignatureEvidenceResponse;
import iuh.fit.ktpm18a.dto.response.SignatureSignResponse;
import iuh.fit.ktpm18a.dto.response.SignatureVerifyResponse;
import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.entity.SignatureTransaction;
import iuh.fit.ktpm18a.exception.AppException;
import iuh.fit.ktpm18a.exception.ErrorCode;
import iuh.fit.ktpm18a.repository.SignatureTransactionRepository;
import iuh.fit.ktpm18a.service.FabricAccessService;
import iuh.fit.ktpm18a.service.SignatureService;
import iuh.fit.ktpm18a.service.SmartCAService;
import iuh.fit.ktpm18a.util.CryptoUtil;
import iuh.fit.ktpm18a.util.FileStorageUtil;
import iuh.fit.ktpm18a.util.PdfGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SignatureServiceImpl implements SignatureService {

    private final SmartCAService smartCAService;
    private final SignatureTransactionRepository signatureTransactionRepository;
    private final PdfGenerator pdfGenerator;
    private final CryptoUtil cryptoUtil;
    private final FileStorageUtil fileStorageUtil;
    private final FabricAccessService fabricAccessService;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Override
    public SignatureSignResponse signDocument(SignatureSignRequest request) {
        log.info("Starting document signing process for signer: {}", request.getSignerName());
        
        try {
            // 1. Generate initial PDF from content
            byte[] initialPdf = pdfGenerator.generateInitialPdf(
                    request.getDocumentTitle(),
                    request.getContent(),
                    request.getSignerName()
            );

            // 2. Calculate SHA-256 of the PDF
            String docHash = cryptoUtil.calculateSHA256(initialPdf);
            log.info("Generated PDF hash: {}", docHash);

            // 3. Call SmartCA service (mocked VNPT SmartCA)
            SmartCAService.SmartCAResponse caResponse = smartCAService.requestSignature(docHash);

            // 4. Embed signature info into the PDF
            byte[] signedPdf = pdfGenerator.appendSignatureInfo(
                    initialPdf,
                    caResponse.getTransactionId(),
                    docHash,
                    caResponse.getSignature(),
                    caResponse.getCertificate(),
                    caResponse.getSignedTime()
            );

            // 5. Save the final signed PDF to local storage
            String filepath = fileStorageUtil.saveFile(signedPdf, "signed_document", ".pdf");

            // 6. Save the transaction to MongoDB
            SignatureTransaction transaction = SignatureTransaction.builder()
                    .transactionId(caResponse.getTransactionId())
                    .signerName(request.getSignerName())
                    .documentTitle(request.getDocumentTitle())
                    .hash(docHash)
                    .signature(caResponse.getSignature())
                    .signatureHash(hashText(caResponse.getSignature()))
                    .certificate(caResponse.getCertificate())
                    .provider("MOCK_SMARTCA")
                    .signaturePurpose("DOCUMENT")
                    .signatureStatus(caResponse.getStatus())
                    .pdfPath(filepath)
                    .signedTime(caResponse.getSignedTime())
                    .build();
            
            signatureTransactionRepository.save(transaction);
            log.info("Saved signature transaction to database. Transaction ID: {}", caResponse.getTransactionId());

            // 7. Formulate download URL
            String downloadUrl = "/api/v1/signatures/download/" + caResponse.getTransactionId();

            return SignatureSignResponse.builder()
                    .transactionId(caResponse.getTransactionId())
                    .hash(docHash)
                    .signature(caResponse.getSignature())
                    .certificate(caResponse.getCertificate())
                    .signedTime(caResponse.getSignedTime())
                    .downloadUrl(downloadUrl)
                    .build();

        } catch (Exception e) {
            log.error("Error occurred during document signing: {}", e.getMessage(), e);
            throw new AppException(ErrorCode.SIGNING_FAILED);
        }
    }

    @Override
    public SignatureEvidenceResponse signBusinessTransaction(String action, String batchId, Object businessPayload) {
        Account account = fabricAccessService.currentAccount();
        Organization organization = fabricAccessService.currentOrganization();

        try {
            String payloadJson = canonicalBusinessPayload(action, batchId, account, organization, businessPayload);
            String payloadHash = hashText(payloadJson);
            SmartCAService.SmartCAResponse caResponse = smartCAService.requestSignature(payloadHash);

            SignatureTransaction transaction = SignatureTransaction.builder()
                    .transactionId(caResponse.getTransactionId())
                    .signerName(resolveSignerName(account))
                    .documentTitle(action + " " + batchId)
                    .hash(payloadHash)
                    .signature(caResponse.getSignature())
                    .signatureHash(hashText(caResponse.getSignature()))
                    .certificate(caResponse.getCertificate())
                    .provider("MOCK_SMARTCA")
                    .signaturePurpose("BUSINESS_TRANSACTION")
                    .action(action)
                    .batchId(batchId)
                    .signerAccountId(account.getId())
                    .signerEmail(account.getEmail())
                    .organizationId(organization.getId())
                    .organizationCode(organization.getCode())
                    .organizationName(organization.getName())
                    .fabricMspId(organization.getFabricMspId())
                    .certificateSerial(resolveCertificateSerial(account, organization))
                    .certificateSubject(resolveCertificateSubject(account, organization))
                    .businessPayload(payloadJson)
                    .businessPayloadHash(payloadHash)
                    .signatureStatus(caResponse.getStatus())
                    .signedTime(caResponse.getSignedTime())
                    .build();

            return toEvidenceResponse(signatureTransactionRepository.save(transaction));
        } catch (Exception e) {
            log.error("Error occurred during business transaction signing: {}", e.getMessage(), e);
            throw new AppException(ErrorCode.SIGNING_FAILED);
        }
    }

    @Override
    public List<SignatureEvidenceResponse> getBatchEvidence(String batchId) {
        return signatureTransactionRepository.findByBatchIdOrderBySignedTimeDesc(batchId).stream()
                .map(this::toEvidenceResponse)
                .toList();
    }

    @Override
    public SignatureVerifyResponse verifySignature(SignatureVerifyRequest request) {
        log.info("Verifying signature transaction with ID: {}", request.getTransactionId());
        
        boolean exists = signatureTransactionRepository.existsByTransactionId(request.getTransactionId());
        String status = exists ? "VALID" : "INVALID";
        
        log.info("Verification result for transaction {}: {}", request.getTransactionId(), status);
        
        return SignatureVerifyResponse.builder()
                .status(status)
                .build();
    }

    @Override
    public byte[] downloadPdf(String transactionId) {
        log.info("Request to download PDF for transaction ID: {}", transactionId);
        
        SignatureTransaction transaction = signatureTransactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new AppException(ErrorCode.TRANSACTION_NOT_FOUND));

        File pdfFile = new File(transaction.getPdfPath());
        if (!pdfFile.exists()) {
            log.error("PDF file not found at path: {}", transaction.getPdfPath());
            throw new AppException(ErrorCode.FILE_NOT_FOUND);
        }

        return fileStorageUtil.loadFile(transaction.getPdfPath());
    }

    private String canonicalBusinessPayload(
            String action,
            String batchId,
            Account account,
            Organization organization,
            Object businessPayload
    ) throws Exception {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("action", action);
        payload.put("batchId", batchId);
        payload.put("signerAccountId", account.getId());
        payload.put("signerEmail", account.getEmail());
        payload.put("organizationId", organization.getId());
        payload.put("organizationCode", organization.getCode());
        payload.put("fabricMspId", organization.getFabricMspId());
        payload.put("businessPayload", businessPayload == null ? Map.of() : businessPayload);
        return objectMapper.copy()
                .configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, true)
                .writeValueAsString(payload);
    }

    private String hashText(String value) {
        return cryptoUtil.calculateSHA256(value.getBytes(StandardCharsets.UTF_8));
    }

    private String resolveSignerName(Account account) {
        if (account.getFullName() != null && !account.getFullName().isBlank()) {
            return account.getFullName();
        }
        return account.getEmail();
    }

    private String resolveCertificateSerial(Account account, Organization organization) {
        if (account.getSmartCaCertificateSerial() != null && !account.getSmartCaCertificateSerial().isBlank()) {
            return account.getSmartCaCertificateSerial();
        }
        if (organization.getSmartCaCertificateSerial() != null
                && !organization.getSmartCaCertificateSerial().isBlank()) {
            return organization.getSmartCaCertificateSerial();
        }
        return "DEMO-CERT-" + organization.getCode() + "-" + account.getId();
    }

    private String resolveCertificateSubject(Account account, Organization organization) {
        if (account.getSmartCaCertificateSubject() != null && !account.getSmartCaCertificateSubject().isBlank()) {
            return account.getSmartCaCertificateSubject();
        }
        if (organization.getSmartCaCertificateSubject() != null
                && !organization.getSmartCaCertificateSubject().isBlank()) {
            return organization.getSmartCaCertificateSubject();
        }
        return "CN=" + resolveSignerName(account) + ", O=" + organization.getName() + ", C=VN";
    }

    private SignatureEvidenceResponse toEvidenceResponse(SignatureTransaction transaction) {
        return SignatureEvidenceResponse.builder()
                .transactionId(transaction.getTransactionId())
                .provider(transaction.getProvider())
                .signaturePurpose(transaction.getSignaturePurpose())
                .action(transaction.getAction())
                .batchId(transaction.getBatchId())
                .signerAccountId(transaction.getSignerAccountId())
                .signerEmail(transaction.getSignerEmail())
                .signerName(transaction.getSignerName())
                .organizationId(transaction.getOrganizationId())
                .organizationCode(transaction.getOrganizationCode())
                .organizationName(transaction.getOrganizationName())
                .fabricMspId(transaction.getFabricMspId())
                .businessPayloadHash(transaction.getBusinessPayloadHash())
                .signatureHash(transaction.getSignatureHash())
                .certificateSerial(transaction.getCertificateSerial())
                .certificateSubject(transaction.getCertificateSubject())
                .signatureStatus(transaction.getSignatureStatus())
                .signedTime(transaction.getSignedTime())
                .build();
    }
}
