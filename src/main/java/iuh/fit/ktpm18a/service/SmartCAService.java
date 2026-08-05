package iuh.fit.ktpm18a.service;

import java.time.LocalDateTime;

public interface SmartCAService {
    
    SmartCAResponse requestSignature(String documentHash);

    interface SmartCAResponse {
        String getTransactionId();
        String getSignature();
        String getCertificate();
        String getStatus();
        LocalDateTime getSignedTime();
    }
}
