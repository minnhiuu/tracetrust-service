package iuh.fit.ktpm18a.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Document(collection = "signature_transactions")
public class SignatureTransaction extends BaseEntity {
    
    @Indexed(unique = true)
    private String transactionId;
    
    private String signerName;
    private String documentTitle;
    private String hash;
    private String signature;
    private String signatureHash;
    private String certificate;
    private String provider;
    private String signaturePurpose;
    private String action;
    @Indexed
    private String batchId;
    private String signerAccountId;
    private String signerEmail;
    private String organizationId;
    private String organizationCode;
    private String organizationName;
    private String fabricMspId;
    private String certificateSerial;
    private String certificateSubject;
    private String businessPayload;
    private String businessPayloadHash;
    private String signatureStatus; // e.g., SIGNED, FAILED
    private String pdfPath;
    private LocalDateTime signedTime;
}
