package iuh.fit.ktpm18a.service.impl;

import iuh.fit.ktpm18a.dto.request.CreateQualityAlertRequest;
import iuh.fit.ktpm18a.dto.request.RecallQualityAlertRequest;
import iuh.fit.ktpm18a.dto.request.ReviewQualityAlertRequest;
import iuh.fit.ktpm18a.dto.response.PublicTraceResponse;
import iuh.fit.ktpm18a.dto.response.PublicTraceSummary;
import iuh.fit.ktpm18a.dto.response.QualityAlertResponse;
import iuh.fit.ktpm18a.dto.response.SignatureEvidenceResponse;
import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.entity.QualityAlert;
import iuh.fit.ktpm18a.entity.QualityAlertStatus;
import iuh.fit.ktpm18a.exception.AppException;
import iuh.fit.ktpm18a.exception.ErrorCode;
import iuh.fit.ktpm18a.fabric.BatchOperation;
import iuh.fit.ktpm18a.repository.ExternalSaleRecordRepository;
import iuh.fit.ktpm18a.repository.QualityAlertRepository;
import iuh.fit.ktpm18a.service.FabricBatchService;
import iuh.fit.ktpm18a.service.FabricOperationPolicy;
import iuh.fit.ktpm18a.service.FabricAccessService;
import iuh.fit.ktpm18a.service.PublicTraceService;
import iuh.fit.ktpm18a.service.QualityAlertService;
import iuh.fit.ktpm18a.service.SignatureService;
import lombok.RequiredArgsConstructor;
import org.hyperledger.fabric.client.GatewayException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QualityAlertServiceImpl implements QualityAlertService {

    private static final String REGULATOR_MSP_ID = "RegulatorOrgMSP";

    private final QualityAlertRepository qualityAlertRepository;
    private final ExternalSaleRecordRepository externalSaleRecordRepository;
    private final PublicTraceService publicTraceService;
    private final FabricAccessService fabricAccessService;
    private final FabricOperationPolicy fabricOperationPolicy;
    private final FabricBatchService fabricBatchService;
    private final SignatureService signatureService;

    @Override
    public QualityAlertResponse report(CreateQualityAlertRequest request) {
        PublicTraceResponse trace = publicTraceService.traceBatch(requireText(request.getBatchId()));
        PublicTraceSummary summary = trace.getSummary();

        QualityAlert alert = QualityAlert.builder()
                .batchId(summary != null ? summary.getBatchId() : request.getBatchId().trim())
                .batchStatusAtReport(summary != null ? summary.getStatus() : null)
                .currentOwnerAtReport(summary != null ? summary.getCurrentOwner() : null)
                .reporterName(trimToNull(request.getReporterName()))
                .reporterContact(trimToNull(request.getReporterContact()))
                .purchaseLocation(trimToNull(request.getPurchaseLocation()))
                .issueCategory(firstText(request.getIssueCategory(), "QUALITY_CONCERN"))
                .description(requireText(request.getDescription()))
                .alertStatus(QualityAlertStatus.OPEN)
                .reportedAt(Instant.now())
                .build();
        return toResponse(qualityAlertRepository.save(alert));
    }

    @Override
    public List<QualityAlertResponse> getVisibleAlerts(QualityAlertStatus status) {
        fabricAccessService.requireCurrentOrg(REGULATOR_MSP_ID);
        List<QualityAlert> alerts = status == null
                ? qualityAlertRepository.findAllByOrderByReportedAtDesc()
                : qualityAlertRepository.findByAlertStatusOrderByReportedAtDesc(status);
        return alerts.stream().map(this::toResponse).toList();
    }

    @Override
    public QualityAlertResponse review(String alertId, ReviewQualityAlertRequest request) {
        fabricAccessService.requireCurrentOrg(REGULATOR_MSP_ID);
        QualityAlert alert = requireAlert(alertId);
        QualityAlertStatus nextStatus = request != null && request.getAlertStatus() != null
                ? request.getAlertStatus()
                : QualityAlertStatus.UNDER_REVIEW;
        if (nextStatus == QualityAlertStatus.RECALLED) {
            throw new AppException(ErrorCode.QUALITY_ALERT_STATUS_INVALID);
        }
        stampReview(alert, request != null ? request.getRegulatorNote() : null);
        alert.setAlertStatus(nextStatus);
        return toResponse(qualityAlertRepository.save(alert));
    }

    @Override
    public QualityAlertResponse recallBatch(String alertId, RecallQualityAlertRequest request) throws GatewayException {
        String fabricMspId = fabricOperationPolicy.requireAllowed(BatchOperation.RECALL_BATCH);
        QualityAlert alert = requireAlert(alertId);
        if (externalSaleRecordRepository.existsByBatchId(alert.getBatchId())) {
            throw new AppException(ErrorCode.BATCH_ALREADY_EXITED_CHAIN);
        }
        String reason = firstText(
                request != null ? request.getReason() : null,
                alert.getDescription(),
                "Thu hồi theo cảnh báo chất lượng từ người tiêu dùng."
        );

        SignatureEvidenceResponse evidence = signatureService.signBusinessTransaction(
                BatchOperation.RECALL_BATCH.name(),
                alert.getBatchId(),
                new QualityAlertRecallPayload(alert.getId(), alert.getBatchId(), reason)
        );
        fabricBatchService.recallBatch(fabricMspId, alert.getBatchId(), reason);

        stampReview(alert, reason);
        alert.setAlertStatus(QualityAlertStatus.RECALLED);
        alert.setRecallReason(reason);
        alert.setRecallTransactionId(evidence.getTransactionId());
        return toResponse(qualityAlertRepository.save(alert));
    }

    private QualityAlert requireAlert(String alertId) {
        return qualityAlertRepository.findById(alertId)
                .orElseThrow(() -> new AppException(ErrorCode.QUALITY_ALERT_NOT_FOUND));
    }

    private void stampReview(QualityAlert alert, String note) {
        Account account = fabricAccessService.currentAccount();
        Organization organization = fabricAccessService.currentOrganization();
        alert.setReviewedByAccountId(account.getId());
        alert.setReviewedByEmail(account.getEmail());
        alert.setReviewedByOrgCode(organization.getCode());
        alert.setReviewedAt(Instant.now());
        alert.setRegulatorNote(trimToNull(note));
    }

    private QualityAlertResponse toResponse(QualityAlert alert) {
        return QualityAlertResponse.builder()
                .id(alert.getId())
                .batchId(alert.getBatchId())
                .batchStatusAtReport(alert.getBatchStatusAtReport())
                .currentOwnerAtReport(alert.getCurrentOwnerAtReport())
                .reporterName(alert.getReporterName())
                .reporterContact(alert.getReporterContact())
                .purchaseLocation(alert.getPurchaseLocation())
                .issueCategory(alert.getIssueCategory())
                .description(alert.getDescription())
                .alertStatus(alert.getAlertStatus())
                .reportedAt(alert.getReportedAt())
                .reviewedByEmail(alert.getReviewedByEmail())
                .reviewedByOrgCode(alert.getReviewedByOrgCode())
                .reviewedAt(alert.getReviewedAt())
                .regulatorNote(alert.getRegulatorNote())
                .recallReason(alert.getRecallReason())
                .recallTransactionId(alert.getRecallTransactionId())
                .build();
    }

    private String requireText(String value) {
        if (!StringUtils.hasText(value)) {
            throw new AppException(ErrorCode.QUALITY_ALERT_INVALID);
        }
        return value.trim();
    }

    private String firstText(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private record QualityAlertRecallPayload(String alertId, String batchId, String reason) {
    }
}
