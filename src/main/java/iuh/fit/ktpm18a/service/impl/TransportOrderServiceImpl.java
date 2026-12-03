package iuh.fit.ktpm18a.service.impl;

import iuh.fit.ktpm18a.dto.request.CreateTransportOrderRequest;
import iuh.fit.ktpm18a.dto.response.TransportOrderResponse;
import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.entity.OrganizationType;
import iuh.fit.ktpm18a.entity.TransportDestinationType;
import iuh.fit.ktpm18a.entity.TransportOrder;
import iuh.fit.ktpm18a.entity.TransportOrderStatus;
import iuh.fit.ktpm18a.exception.AppException;
import iuh.fit.ktpm18a.exception.ErrorCode;
import iuh.fit.ktpm18a.repository.OrganizationRepository;
import iuh.fit.ktpm18a.repository.TransportOrderRepository;
import iuh.fit.ktpm18a.service.FabricAccessService;
import iuh.fit.ktpm18a.service.FabricBatchService;
import iuh.fit.ktpm18a.service.SignatureService;
import iuh.fit.ktpm18a.service.SupplyContractService;
import iuh.fit.ktpm18a.service.TransportOrderService;
import lombok.RequiredArgsConstructor;
import org.hyperledger.fabric.client.GatewayException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TransportOrderServiceImpl implements TransportOrderService {

    private static final String FARM_MSP_ID = "FarmOrgMSP";
    private static final String SLAUGHTER_MSP_ID = "SlaughterOrgMSP";
    private static final String TRANSPORT_MSP_ID = "TransportOrgMSP";
    private static final String WHOLESALE_MSP_ID = "WholesaleOrgMSP";
    private static final String RETAIL_MSP_ID = "RetailOrgMSP";
    private static final String REGULATOR_MSP_ID = "RegulatorOrgMSP";

    private final TransportOrderRepository transportOrderRepository;
    private final OrganizationRepository organizationRepository;
    private final FabricAccessService fabricAccessService;
    private final FabricBatchService fabricBatchService;
    private final SignatureService signatureService;
    private final SupplyContractService supplyContractService;

    @Override
    public TransportOrderResponse create(CreateTransportOrderRequest request) throws GatewayException {
        String requesterMspId = fabricAccessService.requireCurrentOrg(FARM_MSP_ID, SLAUGHTER_MSP_ID, WHOLESALE_MSP_ID);
        Account account = fabricAccessService.currentAccount();
        Organization requesterOrganization = fabricAccessService.currentOrganization();
        Organization transportOrganization = requireOrganizationOfType(
                request.getAssignedTransportOrgId(),
                OrganizationType.TRANSPORT
        );
        TransportDestinationType destinationType = request.getDestinationType() == null
                ? TransportDestinationType.SLAUGHTER
                : request.getDestinationType();
        Organization destinationOrganization = requireDestinationOrganization(
                request.getDestinationOrgId(),
                destinationType
        );
        requireAllowedDestination(requesterMspId, destinationType);
        String contractId = supplyContractService.requireActiveContractForTransfer(
                request.getBatchId(),
                destinationType,
                request.getContractId(),
                requesterOrganization,
                destinationOrganization,
                transportOrganization
        );

        fabricBatchService.getBatch(requesterMspId, request.getBatchId());
        if (destinationType == TransportDestinationType.SLAUGHTER) {
            signatureService.signBusinessTransaction("CREATE_TRANSPORT_ORDER", request.getBatchId(), request);
            fabricBatchService.requestTransport(requesterMspId, request.getBatchId());
        } else if (destinationType == TransportDestinationType.WHOLESALE) {
            signatureService.signBusinessTransaction("CREATE_WHOLESALE_TRANSPORT_ORDER", request.getBatchId(), request);
            fabricBatchService.transferToWholesale(requesterMspId, request.getBatchId());
        } else {
            signatureService.signBusinessTransaction("CREATE_RETAIL_TRANSPORT_ORDER", request.getBatchId(), request);
        }

        TransportOrder order = TransportOrder.builder()
                .batchId(request.getBatchId())
                .contractId(contractId)
                .requestedByOrgId(requesterOrganization.getId())
                .requestedByOrgCode(requesterOrganization.getCode())
                .requestedByOrgName(requesterOrganization.getName())
                .requestedByMspId(requesterMspId)
                .requestedByEmail(account.getEmail())
                .requestedAt(Instant.now())
                .assignedTransportOrgId(transportOrganization.getId())
                .assignedTransportOrgCode(transportOrganization.getCode())
                .assignedTransportOrgName(transportOrganization.getName())
                .assignedTransportMspId(transportOrganization.getFabricMspId())
                .destinationOrgId(destinationOrganization.getId())
                .destinationOrgCode(destinationOrganization.getCode())
                .destinationOrgName(destinationOrganization.getName())
                .destinationMspId(destinationOrganization.getFabricMspId())
                .destinationType(destinationType)
                .orderStatus(TransportOrderStatus.REQUESTED)
                .transportInfo(request.getTransportInfo())
                .build();

        return toResponse(transportOrderRepository.save(order));
    }

    @Override
    public List<TransportOrderResponse> getVisibleOrders() {
        String currentMspId = fabricAccessService.currentFabricMspId();
        if (REGULATOR_MSP_ID.equals(currentMspId)) {
            return transportOrderRepository.findAllByOrderByRequestedAtDesc().stream()
                    .map(this::toResponse)
                    .toList();
        }

        Organization currentOrganization = fabricAccessService.currentOrganization();
        List<TransportOrder> orders;
        if (TRANSPORT_MSP_ID.equals(currentMspId)) {
            orders = transportOrderRepository
                    .findByAssignedTransportOrgIdOrderByRequestedAtDesc(currentOrganization.getId());
        } else if (FARM_MSP_ID.equals(currentMspId)) {
            orders = transportOrderRepository.findByRequestedByOrgIdOrderByRequestedAtDesc(currentOrganization.getId());
        } else if (SLAUGHTER_MSP_ID.equals(currentMspId)) {
            orders = mergeOrders(
                    transportOrderRepository.findByRequestedByOrgIdOrderByRequestedAtDesc(currentOrganization.getId()),
                    transportOrderRepository.findByDestinationOrgIdOrderByRequestedAtDesc(currentOrganization.getId())
            );
        } else if (WHOLESALE_MSP_ID.equals(currentMspId)) {
            orders = mergeOrders(
                    transportOrderRepository.findByRequestedByOrgIdOrderByRequestedAtDesc(currentOrganization.getId()),
                    transportOrderRepository.findByDestinationOrgIdOrderByRequestedAtDesc(currentOrganization.getId())
            );
        } else if (RETAIL_MSP_ID.equals(currentMspId)) {
            orders = transportOrderRepository.findByDestinationOrgIdOrderByRequestedAtDesc(currentOrganization.getId());
        } else {
            orders = transportOrderRepository.findByDestinationOrgIdOrderByRequestedAtDesc(currentOrganization.getId());
        }

        return orders.stream().map(this::toResponse).toList();
    }

    private List<TransportOrder> mergeOrders(List<TransportOrder> primary, List<TransportOrder> secondary) {
        Map<String, TransportOrder> merged = new LinkedHashMap<>();
        primary.forEach(order -> merged.put(order.getId(), order));
        secondary.forEach(order -> merged.putIfAbsent(order.getId(), order));
        return merged.values().stream()
                .sorted((left, right) -> right.getRequestedAt().compareTo(left.getRequestedAt()))
                .toList();
    }

    @Override
    public TransportOrderResponse accept(String orderId, String transportInfo) throws GatewayException {
        fabricAccessService.requireCurrentOrg(TRANSPORT_MSP_ID);
        Account account = fabricAccessService.currentAccount();
        Organization currentOrganization = fabricAccessService.currentOrganization();
        TransportOrder order = requireAssignedTransportOrder(orderId, currentOrganization);

        if (order.getOrderStatus() != TransportOrderStatus.REQUESTED) {
            throw new AppException(ErrorCode.TRANSPORT_ORDER_STATUS_INVALID);
        }

        String details = transportInfo == null || transportInfo.isBlank()
                ? defaultString(order.getTransportInfo())
                : transportInfo;
        signatureService.signBusinessTransaction("ACCEPT_TRANSPORT_ORDER", order.getBatchId(), order);
        if (order.getDestinationType() == TransportDestinationType.SLAUGHTER) {
            fabricBatchService.acceptTransport(currentOrganization.getFabricMspId(), order.getBatchId(), details);
        }
        order.setTransportInfo(details);
        order.setAcceptedByEmail(account.getEmail());
        order.setAcceptedAt(Instant.now());
        order.setOrderStatus(TransportOrderStatus.ACCEPTED);
        return toResponse(transportOrderRepository.save(order));
    }

    @Override
    public TransportOrderResponse deliverToSlaughter(String orderId) throws GatewayException {
        fabricAccessService.requireCurrentOrg(TRANSPORT_MSP_ID);
        Account account = fabricAccessService.currentAccount();
        Organization currentOrganization = fabricAccessService.currentOrganization();
        TransportOrder order = requireAssignedTransportOrder(orderId, currentOrganization);

        if (order.getDestinationType() != TransportDestinationType.SLAUGHTER
                || order.getOrderStatus() != TransportOrderStatus.ACCEPTED) {
            throw new AppException(ErrorCode.TRANSPORT_ORDER_STATUS_INVALID);
        }

        signatureService.signBusinessTransaction("DELIVER_TRANSPORT_ORDER_TO_SLAUGHTER", order.getBatchId(), order);
        fabricBatchService.deliverToSlaughter(currentOrganization.getFabricMspId(), order.getBatchId());
        markDelivered(order, account);
        return toResponse(transportOrderRepository.save(order));
    }

    @Override
    public TransportOrderResponse deliverToWholesale(String orderId) {
        fabricAccessService.requireCurrentOrg(TRANSPORT_MSP_ID);
        Account account = fabricAccessService.currentAccount();
        Organization currentOrganization = fabricAccessService.currentOrganization();
        TransportOrder order = requireAssignedTransportOrder(orderId, currentOrganization);

        if (order.getDestinationType() != TransportDestinationType.WHOLESALE
                || order.getOrderStatus() != TransportOrderStatus.ACCEPTED) {
            throw new AppException(ErrorCode.TRANSPORT_ORDER_STATUS_INVALID);
        }

        signatureService.signBusinessTransaction("DELIVER_TRANSPORT_ORDER_TO_WHOLESALE", order.getBatchId(), order);
        markDelivered(order, account);
        return toResponse(transportOrderRepository.save(order));
    }

    @Override
    public TransportOrderResponse transportToRetail(String orderId, String transportInfo) throws GatewayException {
        fabricAccessService.requireCurrentOrg(TRANSPORT_MSP_ID);
        Account account = fabricAccessService.currentAccount();
        Organization currentOrganization = fabricAccessService.currentOrganization();
        TransportOrder order = requireAssignedTransportOrder(orderId, currentOrganization);

        if (order.getDestinationType() != TransportDestinationType.RETAIL
                || order.getOrderStatus() != TransportOrderStatus.REQUESTED) {
            throw new AppException(ErrorCode.TRANSPORT_ORDER_STATUS_INVALID);
        }

        String details = transportInfo == null || transportInfo.isBlank()
                ? defaultString(order.getTransportInfo())
                : transportInfo;
        signatureService.signBusinessTransaction("START_RETAIL_TRANSPORT_ORDER", order.getBatchId(), order);
        fabricBatchService.transportToRetail(currentOrganization.getFabricMspId(), order.getBatchId(), details);
        order.setTransportInfo(details);
        order.setAcceptedByEmail(account.getEmail());
        order.setAcceptedAt(Instant.now());
        order.setOrderStatus(TransportOrderStatus.IN_TRANSIT);
        return toResponse(transportOrderRepository.save(order));
    }

    @Override
    public TransportOrderResponse deliverToRetail(String orderId) throws GatewayException {
        fabricAccessService.requireCurrentOrg(TRANSPORT_MSP_ID);
        Account account = fabricAccessService.currentAccount();
        Organization currentOrganization = fabricAccessService.currentOrganization();
        TransportOrder order = requireAssignedTransportOrder(orderId, currentOrganization);

        if (order.getDestinationType() != TransportDestinationType.RETAIL
                || order.getOrderStatus() != TransportOrderStatus.IN_TRANSIT) {
            throw new AppException(ErrorCode.TRANSPORT_ORDER_STATUS_INVALID);
        }

        signatureService.signBusinessTransaction("DELIVER_TRANSPORT_ORDER_TO_RETAIL", order.getBatchId(), order);
        fabricBatchService.deliverToRetail(currentOrganization.getFabricMspId(), order.getBatchId());
        markDelivered(order, account);
        return toResponse(transportOrderRepository.save(order));
    }

    private TransportOrder requireAssignedTransportOrder(String orderId, Organization currentOrganization) {
        TransportOrder order = transportOrderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.TRANSPORT_ORDER_NOT_FOUND));
        if (!currentOrganization.getId().equals(order.getAssignedTransportOrgId())) {
            throw new AppException(ErrorCode.TRANSPORT_ORDER_NOT_ASSIGNED);
        }
        return order;
    }

    private Organization requireOrganizationOfType(String organizationId, OrganizationType type) {
        if (organizationId == null || organizationId.isBlank()) {
            throw new AppException(ErrorCode.TRANSPORT_ORDER_ORGANIZATION_INVALID);
        }
        return organizationRepository.findById(organizationId)
                .filter(organization -> organization.getType() == type)
                .orElseThrow(() -> new AppException(ErrorCode.TRANSPORT_ORDER_ORGANIZATION_INVALID));
    }

    private Organization requireDestinationOrganization(String organizationId, TransportDestinationType destinationType) {
        OrganizationType expectedType = switch (destinationType) {
            case RETAIL -> OrganizationType.RETAIL;
            case WHOLESALE -> OrganizationType.WHOLESALE;
            case SLAUGHTER -> OrganizationType.SLAUGHTER;
        };
        return requireOrganizationOfType(organizationId, expectedType);
    }

    private void requireAllowedDestination(String requesterMspId, TransportDestinationType destinationType) {
        boolean allowed = (FARM_MSP_ID.equals(requesterMspId) && destinationType == TransportDestinationType.SLAUGHTER)
                || (SLAUGHTER_MSP_ID.equals(requesterMspId) && destinationType == TransportDestinationType.WHOLESALE)
                || (WHOLESALE_MSP_ID.equals(requesterMspId) && destinationType == TransportDestinationType.RETAIL);
        if (!allowed) {
            throw new AppException(ErrorCode.TRANSPORT_ORDER_ORGANIZATION_INVALID);
        }
    }

    private void markDelivered(TransportOrder order, Account account) {
        order.setDeliveredByEmail(account.getEmail());
        order.setDeliveredAt(Instant.now());
        order.setOrderStatus(TransportOrderStatus.DELIVERED);
    }

    private String defaultString(String value) {
        return value == null ? "" : value;
    }

    private TransportOrderResponse toResponse(TransportOrder order) {
        return TransportOrderResponse.builder()
                .id(order.getId())
                .batchId(order.getBatchId())
                .contractId(order.getContractId())
                .requestedByOrgId(order.getRequestedByOrgId())
                .requestedByOrgCode(order.getRequestedByOrgCode())
                .requestedByOrgName(order.getRequestedByOrgName())
                .requestedByMspId(order.getRequestedByMspId())
                .requestedByEmail(order.getRequestedByEmail())
                .requestedAt(order.getRequestedAt())
                .assignedTransportOrgId(order.getAssignedTransportOrgId())
                .assignedTransportOrgCode(order.getAssignedTransportOrgCode())
                .assignedTransportOrgName(order.getAssignedTransportOrgName())
                .assignedTransportMspId(order.getAssignedTransportMspId())
                .destinationOrgId(order.getDestinationOrgId())
                .destinationOrgCode(order.getDestinationOrgCode())
                .destinationOrgName(order.getDestinationOrgName())
                .destinationMspId(order.getDestinationMspId())
                .destinationType(order.getDestinationType())
                .status(order.getOrderStatus())
                .transportInfo(order.getTransportInfo())
                .acceptedByEmail(order.getAcceptedByEmail())
                .acceptedAt(order.getAcceptedAt())
                .deliveredByEmail(order.getDeliveredByEmail())
                .deliveredAt(order.getDeliveredAt())
                .build();
    }
}
