package iuh.fit.ktpm18a.controller;

import iuh.fit.ktpm18a.dto.request.CreateQualityAlertRequest;
import iuh.fit.ktpm18a.dto.request.RecallQualityAlertRequest;
import iuh.fit.ktpm18a.dto.request.ReviewQualityAlertRequest;
import iuh.fit.ktpm18a.dto.response.ApiResponse;
import iuh.fit.ktpm18a.dto.response.QualityAlertResponse;
import iuh.fit.ktpm18a.entity.QualityAlertStatus;
import iuh.fit.ktpm18a.service.QualityAlertService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hyperledger.fabric.client.GatewayException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class QualityAlertController {

    private final QualityAlertService qualityAlertService;

    @PostMapping("/public/quality-alerts")
    public ApiResponse<QualityAlertResponse> report(@RequestBody @Valid CreateQualityAlertRequest request) {
        return ApiResponse.success("Quality alert submitted", qualityAlertService.report(request));
    }

    @GetMapping("/quality-alerts")
    public ApiResponse<List<QualityAlertResponse>> getAlerts(
            @RequestParam(required = false) QualityAlertStatus status
    ) {
        return ApiResponse.success(qualityAlertService.getVisibleAlerts(status));
    }

    @PostMapping("/quality-alerts/{alertId}/review")
    public ApiResponse<QualityAlertResponse> review(
            @PathVariable String alertId,
            @RequestBody(required = false) ReviewQualityAlertRequest request
    ) {
        return ApiResponse.success(qualityAlertService.review(alertId, request));
    }

    @PostMapping("/quality-alerts/{alertId}/recall")
    public ApiResponse<QualityAlertResponse> recall(
            @PathVariable String alertId,
            @RequestBody(required = false) RecallQualityAlertRequest request
    ) throws GatewayException {
        return ApiResponse.success(qualityAlertService.recallBatch(alertId, request));
    }
}
