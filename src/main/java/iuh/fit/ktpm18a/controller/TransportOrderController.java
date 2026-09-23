package iuh.fit.ktpm18a.controller;

import iuh.fit.ktpm18a.dto.request.CreateTransportOrderRequest;
import iuh.fit.ktpm18a.dto.response.ApiResponse;
import iuh.fit.ktpm18a.dto.response.TransportOrderResponse;
import iuh.fit.ktpm18a.exception.ErrorCode;
import iuh.fit.ktpm18a.service.TransportOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hyperledger.fabric.client.GatewayException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/transport-orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", allowedHeaders = "*")
@Slf4j
public class TransportOrderController {

    private final TransportOrderService transportOrderService;

    @ExceptionHandler(GatewayException.class)
    public ResponseEntity<ApiResponse<Object>> handleGatewayException(GatewayException e) {
        log.warn("Fabric gateway error while handling transport order request: {}", e.getMessage());
        ErrorCode errorCode = ErrorCode.FABRIC_TRANSACTION_FAILED;
        ApiResponse<Object> response = ApiResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage() + ": " + e.getMessage())
                .build();
        return ResponseEntity.status(errorCode.getStatusCode()).body(response);
    }

    @GetMapping("/my")
    public ApiResponse<List<TransportOrderResponse>> getVisibleOrders() {
        return ApiResponse.success(transportOrderService.getVisibleOrders());
    }

    @PostMapping
    public ApiResponse<TransportOrderResponse> create(@RequestBody CreateTransportOrderRequest request)
            throws GatewayException {
        return ApiResponse.success(transportOrderService.create(request));
    }

    @PostMapping("/{orderId}/accept")
    public ApiResponse<TransportOrderResponse> accept(
            @PathVariable String orderId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        return ApiResponse.success(transportOrderService.accept(orderId, body.getOrDefault("transportInfo", "")));
    }

    @PostMapping("/{orderId}/deliver-slaughter")
    public ApiResponse<TransportOrderResponse> deliverToSlaughter(@PathVariable String orderId)
            throws GatewayException {
        return ApiResponse.success(transportOrderService.deliverToSlaughter(orderId));
    }

    @PostMapping("/{orderId}/deliver-wholesale")
    public ApiResponse<TransportOrderResponse> deliverToWholesale(@PathVariable String orderId) {
        return ApiResponse.success(transportOrderService.deliverToWholesale(orderId));
    }

    @PostMapping("/{orderId}/transport-retail")
    public ApiResponse<TransportOrderResponse> transportToRetail(
            @PathVariable String orderId,
            @RequestBody Map<String, String> body
    ) throws GatewayException {
        return ApiResponse.success(transportOrderService.transportToRetail(
                orderId,
                body.getOrDefault("transportInfo", "")
        ));
    }

    @PostMapping("/{orderId}/deliver-retail")
    public ApiResponse<TransportOrderResponse> deliverToRetail(@PathVariable String orderId)
            throws GatewayException {
        return ApiResponse.success(transportOrderService.deliverToRetail(orderId));
    }
}
