package iuh.fit.ktpm18a.service;

import iuh.fit.ktpm18a.dto.request.SignatureSignRequest;
import iuh.fit.ktpm18a.dto.request.SignatureVerifyRequest;
import iuh.fit.ktpm18a.dto.response.SignatureSignResponse;
import iuh.fit.ktpm18a.dto.response.SignatureVerifyResponse;
import iuh.fit.ktpm18a.dto.response.SignatureEvidenceResponse;

import java.util.List;

public interface SignatureService {
    SignatureSignResponse signDocument(SignatureSignRequest request);
    SignatureEvidenceResponse signBusinessTransaction(String action, String batchId, Object businessPayload);
    List<SignatureEvidenceResponse> getBatchEvidence(String batchId);
    SignatureVerifyResponse verifySignature(SignatureVerifyRequest request);
    byte[] downloadPdf(String transactionId);
}
