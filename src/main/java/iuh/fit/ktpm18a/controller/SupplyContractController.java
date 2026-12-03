package iuh.fit.ktpm18a.controller;

import iuh.fit.ktpm18a.dto.request.CancelSupplyContractRequest;
import iuh.fit.ktpm18a.dto.request.CreateSupplyContractRequest;
import iuh.fit.ktpm18a.dto.request.SellExternalContractRequest;
import iuh.fit.ktpm18a.dto.request.VerifyContractDocumentRequest;
import iuh.fit.ktpm18a.dto.response.ApiResponse;
import iuh.fit.ktpm18a.dto.response.ContractDocumentResponse;
import iuh.fit.ktpm18a.dto.response.SupplyContractResponse;
import iuh.fit.ktpm18a.service.SupplyContractService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/supply-contracts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class SupplyContractController {

    private final SupplyContractService supplyContractService;

    @GetMapping("/my")
    public ApiResponse<List<SupplyContractResponse>> getVisibleContracts() {
        return ApiResponse.success(supplyContractService.getVisibleContracts());
    }

    @GetMapping("/batches/{batchId}")
    public ApiResponse<List<SupplyContractResponse>> getByBatchId(@PathVariable String batchId) {
        return ApiResponse.success(supplyContractService.getByBatchId(batchId));
    }

    @GetMapping("/{contractId}")
    public ApiResponse<SupplyContractResponse> getById(@PathVariable String contractId) {
        return ApiResponse.success(supplyContractService.getById(contractId));
    }

    @PostMapping
    public ApiResponse<SupplyContractResponse> create(@RequestBody CreateSupplyContractRequest request) {
        return ApiResponse.success(supplyContractService.create(request));
    }

    @PostMapping("/{contractId}/documents")
    public ApiResponse<ContractDocumentResponse> uploadDocument(
            @PathVariable String contractId,
            @RequestParam(defaultValue = "PAPER_CONTRACT") String documentType,
            @RequestParam("file") MultipartFile file
    ) {
        return ApiResponse.success(supplyContractService.uploadDocument(contractId, documentType, file));
    }

    @GetMapping("/documents/{documentId}/download")
    public ResponseEntity<byte[]> downloadDocument(@PathVariable String documentId) {
        ContractDocumentResponse document = supplyContractService.getDocument(documentId);
        byte[] content = supplyContractService.downloadDocument(documentId);
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if (document.getContentType() != null && !document.getContentType().isBlank()) {
            mediaType = MediaType.parseMediaType(document.getContentType());
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(document.getOriginalFileName())
                        .build()
                        .toString())
                .body(content);
    }

    @PostMapping("/documents/{documentId}/verify")
    public ApiResponse<ContractDocumentResponse> verifyDocument(@PathVariable String documentId) {
        return ApiResponse.success(supplyContractService.verifyDocument(documentId));
    }

    @PostMapping("/documents/{documentId}/reject")
    public ApiResponse<ContractDocumentResponse> rejectDocument(
            @PathVariable String documentId,
            @RequestBody(required = false) VerifyContractDocumentRequest request
    ) {
        return ApiResponse.success(supplyContractService.rejectDocument(
                documentId,
                request == null ? null : request.getRejectionReason()
        ));
    }

    @PostMapping("/{contractId}/sign")
    public ApiResponse<SupplyContractResponse> sign(@PathVariable String contractId) {
        return ApiResponse.success(supplyContractService.sign(contractId));
    }

    @PostMapping("/{contractId}/activate")
    public ApiResponse<SupplyContractResponse> activate(@PathVariable String contractId) {
        return ApiResponse.success(supplyContractService.activate(contractId));
    }

    @PostMapping("/{contractId}/sell-external")
    public ApiResponse<SupplyContractResponse> sellExternal(
            @PathVariable String contractId,
            @RequestBody(required = false) SellExternalContractRequest request
    ) {
        return ApiResponse.success(supplyContractService.sellExternal(contractId, request));
    }

    @PostMapping("/{contractId}/complete")
    public ApiResponse<SupplyContractResponse> complete(@PathVariable String contractId) {
        return ApiResponse.success(supplyContractService.complete(contractId));
    }

    @PostMapping("/{contractId}/cancel")
    public ApiResponse<SupplyContractResponse> cancel(
            @PathVariable String contractId,
            @RequestBody(required = false) CancelSupplyContractRequest request
    ) {
        return ApiResponse.success(supplyContractService.cancel(contractId, request));
    }
}
