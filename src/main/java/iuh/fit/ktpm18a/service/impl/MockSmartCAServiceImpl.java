package iuh.fit.ktpm18a.service.impl;

import iuh.fit.ktpm18a.service.SmartCAService;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

@Service
@Slf4j
public class MockSmartCAServiceImpl implements SmartCAService {

    @Override
    public SmartCAResponse requestSignature(String documentHash) {
        log.info("Received request to mock-sign document with hash: {}", documentHash);
        
        String transactionId = UUID.randomUUID().toString();
        String signature = Base64.getEncoder().encodeToString(documentHash.getBytes(StandardCharsets.UTF_8));
        String certificate = "MIIEwTCCAqmgAwIBAgIUdHJhY2V0cnVzdF9mYWtlX2NlcnRfZm9yX2tuX2xvZ2lzdGljczANBgkqhkiG9w0BAQsFADBLMQswCQYDVQQGEwJWTjEUMBIGA1UECgwLVk5QVC1TTUFSVENBMRYwFAYDVQQLDA1DQS1ERU1PLU1PQ0sxFDASBgNVBAMMC1ZOUFQtU01BUlRDQTAeFw0yNjA4MDUwOTAwMDBaFw0zNjA4MDUwOTAwMDBaMEUxCzAJBgNVBAYTAlZOMQswCQYDVQQIDAJITjESMBAGA1UECgwKVHJhY2VUcnVzdDEVMBMGA1UEAwwMQWRtaW4gU2lnbmVyMIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA0B6Fz82=";
        String status = "SIGNED";
        LocalDateTime signedTime = LocalDateTime.now();
        
        log.info("Successfully generated mock signature. Transaction ID: {}, Status: {}", transactionId, status);
        
        return MockSmartCAResponse.builder()
                .transactionId(transactionId)
                .signature(signature)
                .certificate(certificate)
                .status(status)
                .signedTime(signedTime)
                .build();
    }

    @Builder
    @Getter
    private static class MockSmartCAResponse implements SmartCAResponse {
        private final String transactionId;
        private final String signature;
        private final String certificate;
        private final String status;
        private final LocalDateTime signedTime;
    }
}
