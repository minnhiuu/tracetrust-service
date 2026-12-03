package iuh.fit.ktpm18a.service;

import iuh.fit.ktpm18a.dto.request.CreateQualityAlertRequest;
import iuh.fit.ktpm18a.dto.request.RecallQualityAlertRequest;
import iuh.fit.ktpm18a.dto.request.ReviewQualityAlertRequest;
import iuh.fit.ktpm18a.dto.response.QualityAlertResponse;
import iuh.fit.ktpm18a.entity.QualityAlertStatus;
import org.hyperledger.fabric.client.GatewayException;

import java.util.List;

public interface QualityAlertService {
    QualityAlertResponse report(CreateQualityAlertRequest request);
    List<QualityAlertResponse> getVisibleAlerts(QualityAlertStatus status);
    QualityAlertResponse review(String alertId, ReviewQualityAlertRequest request);
    QualityAlertResponse recallBatch(String alertId, RecallQualityAlertRequest request) throws GatewayException;
}
