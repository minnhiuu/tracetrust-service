package iuh.fit.ktpm18a.service;

import iuh.fit.ktpm18a.dto.request.CreateTransportOrderRequest;
import iuh.fit.ktpm18a.dto.response.TransportOrderResponse;
import org.hyperledger.fabric.client.GatewayException;

import java.util.List;

public interface TransportOrderService {
    TransportOrderResponse create(CreateTransportOrderRequest request) throws GatewayException;
    List<TransportOrderResponse> getVisibleOrders();
    TransportOrderResponse accept(String orderId, String transportInfo) throws GatewayException;
    TransportOrderResponse deliverToSlaughter(String orderId) throws GatewayException;
    TransportOrderResponse deliverToWholesale(String orderId);
    TransportOrderResponse transportToRetail(String orderId, String transportInfo) throws GatewayException;
    TransportOrderResponse deliverToRetail(String orderId) throws GatewayException;
}
