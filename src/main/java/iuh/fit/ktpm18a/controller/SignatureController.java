package iuh.fit.ktpm18a.controller;

import iuh.fit.ktpm18a.dto.request.SignatureSignRequest;
import iuh.fit.ktpm18a.dto.request.SignatureVerifyRequest;
import iuh.fit.ktpm18a.dto.response.ApiResponse;
import iuh.fit.ktpm18a.dto.response.SignatureEvidenceResponse;
import iuh.fit.ktpm18a.dto.response.SignatureSignResponse;
import iuh.fit.ktpm18a.dto.response.SignatureVerifyResponse;
import iuh.fit.ktpm18a.service.SignatureService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/signatures")
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class SignatureController {

    SignatureService signatureService;

    @PostMapping("/sign")
    public ApiResponse<SignatureSignResponse> signDocument(@RequestBody @Valid SignatureSignRequest request) {
        SignatureSignResponse response = signatureService.signDocument(request);
        return ApiResponse.success("Document signed successfully", response);
    }

    @PostMapping("/verify")
    public ApiResponse<SignatureVerifyResponse> verifySignature(@RequestBody @Valid SignatureVerifyRequest request) {
        SignatureVerifyResponse response = signatureService.verifySignature(request);
        return ApiResponse.success("Signature verification completed", response);
    }

    @GetMapping("/batches/{batchId}")
    public ApiResponse<List<SignatureEvidenceResponse>> getBatchEvidence(@PathVariable String batchId) {
        return ApiResponse.success(signatureService.getBatchEvidence(batchId));
    }

    @GetMapping("/download/{transactionId}")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable String transactionId) {
        byte[] pdfBytes = signatureService.downloadPdf(transactionId);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("signed_" + transactionId + ".pdf")
                .build());
        
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }
}
