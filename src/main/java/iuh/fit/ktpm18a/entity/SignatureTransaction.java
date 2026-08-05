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
    private String certificate;
    private String signatureStatus; // e.g., SIGNED, FAILED
    private String pdfPath;
    private LocalDateTime signedTime;
}
