package iuh.fit.ktpm18a.service.impl;

import iuh.fit.ktpm18a.dto.request.SignatureSignRequest;
import iuh.fit.ktpm18a.dto.request.SignatureVerifyRequest;
import iuh.fit.ktpm18a.dto.response.SignatureSignResponse;
import iuh.fit.ktpm18a.dto.response.SignatureVerifyResponse;
import iuh.fit.ktpm18a.entity.SignatureTransaction;
import iuh.fit.ktpm18a.exception.AppException;
import iuh.fit.ktpm18a.exception.ErrorCode;
import iuh.fit.ktpm18a.repository.SignatureTransactionRepository;
import iuh.fit.ktpm18a.service.SignatureService;
import iuh.fit.ktpm18a.service.SmartCAService;
import iuh.fit.ktpm18a.util.CryptoUtil;
import iuh.fit.ktpm18a.util.FileStorageUtil;
import iuh.fit.ktpm18a.util.PdfGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class SignatureServiceImpl implements SignatureService {

    private final SmartCAService smartCAService;
    private final SignatureTransactionRepository signatureTransactionRepository;
    private final PdfGenerator pdfGenerator;
    private final CryptoUtil cryptoUtil;
    private final FileStorageUtil fileStorageUtil;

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
                    .certificate(caResponse.getCertificate())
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
}
