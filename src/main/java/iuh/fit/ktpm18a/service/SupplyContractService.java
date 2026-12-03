package iuh.fit.ktpm18a.service;

import iuh.fit.ktpm18a.dto.request.CancelSupplyContractRequest;
import iuh.fit.ktpm18a.dto.request.CreateSupplyContractRequest;
import iuh.fit.ktpm18a.dto.request.SellExternalContractRequest;
import iuh.fit.ktpm18a.dto.response.ContractDocumentResponse;
import iuh.fit.ktpm18a.dto.response.SupplyContractResponse;
import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.entity.TransportDestinationType;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface SupplyContractService {
    SupplyContractResponse create(CreateSupplyContractRequest request);
    List<SupplyContractResponse> getVisibleContracts();
    List<SupplyContractResponse> getByBatchId(String batchId);
    SupplyContractResponse getById(String contractId);
    ContractDocumentResponse uploadDocument(String contractId, String documentType, MultipartFile file);
    byte[] downloadDocument(String documentId);
    ContractDocumentResponse getDocument(String documentId);
    ContractDocumentResponse verifyDocument(String documentId);
    ContractDocumentResponse rejectDocument(String documentId, String reason);
    SupplyContractResponse sign(String contractId);
    SupplyContractResponse activate(String contractId);
    SupplyContractResponse sellExternal(String contractId, SellExternalContractRequest request);
    SupplyContractResponse complete(String contractId);
    SupplyContractResponse cancel(String contractId, CancelSupplyContractRequest request);
    String requireActiveContractForTransfer(
            String batchId,
            TransportDestinationType destinationType,
            String contractId,
            Organization requesterOrganization,
            Organization destinationOrganization,
            Organization transportOrganization
    );
}
