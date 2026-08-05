package iuh.fit.ktpm18a.service;

import iuh.fit.ktpm18a.dto.request.SignatureSignRequest;
import iuh.fit.ktpm18a.dto.request.SignatureVerifyRequest;
import iuh.fit.ktpm18a.dto.response.SignatureSignResponse;
import iuh.fit.ktpm18a.dto.response.SignatureVerifyResponse;

public interface SignatureService {
    SignatureSignResponse signDocument(SignatureSignRequest request);
    SignatureVerifyResponse verifySignature(SignatureVerifyRequest request);
    byte[] downloadPdf(String transactionId);
}
