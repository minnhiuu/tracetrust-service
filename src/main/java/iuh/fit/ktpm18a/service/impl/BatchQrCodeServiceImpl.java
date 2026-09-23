package iuh.fit.ktpm18a.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import iuh.fit.ktpm18a.dto.response.BatchQrCodeResponse;
import iuh.fit.ktpm18a.entity.BatchQrCode;
import iuh.fit.ktpm18a.exception.AppException;
import iuh.fit.ktpm18a.exception.ErrorCode;
import iuh.fit.ktpm18a.repository.BatchQrCodeRepository;
import iuh.fit.ktpm18a.service.BatchQrCodeService;
import iuh.fit.ktpm18a.service.FabricBatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hyperledger.fabric.client.GatewayException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class BatchQrCodeServiceImpl implements BatchQrCodeService {

    private static final Set<String> QR_ALLOWED_STATUSES = Set.of(
            "PACKAGED",
            "WAITING_FOR_WHOLESALE",
            "RECEIVED_BY_WHOLESALE",
            "IN_TRANSPORT_TO_RETAIL",
            "DELIVERED_TO_RETAIL",
            "RECEIVED_BY_RETAIL",
            "ON_SHELF",
            "SOLD"
    );

    private final FabricBatchService fabricBatchService;
    private final BatchQrCodeRepository batchQrCodeRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${trace.web-base-url:http://localhost:5173}")
    private String traceWebBaseUrl;

    @Override
    public BatchQrCodeResponse generateForPackagedBatch(String fabricMspId, String batchId) throws GatewayException {
        String batchJson = fabricBatchService.getBatch(fabricMspId, batchId);
        String status = readStatus(batchId, batchJson);

        if (!QR_ALLOWED_STATUSES.contains(status)) {
            throw new AppException(ErrorCode.QR_CODE_STATUS_INVALID);
        }

        String traceUrl = buildTraceUrl(batchId);
        String qrCodeImageBase64 = generateQrPngBase64(traceUrl);
        String qrCodeDataUrl = "data:image/png;base64," + qrCodeImageBase64;
        Instant now = Instant.now();

        BatchQrCode qrCode = batchQrCodeRepository.findByBatchId(batchId)
                .orElseGet(BatchQrCode::new);
        qrCode.setBatchId(batchId);
        qrCode.setTraceUrl(traceUrl);
        qrCode.setQrCodeImageBase64(qrCodeImageBase64);
        qrCode.setQrCodeDataUrl(qrCodeDataUrl);
        qrCode.setStatusAtGeneration(status);
        qrCode.setGeneratedByMspId(fabricMspId);
        qrCode.setGeneratedAt(now);

        return toResponse(batchQrCodeRepository.save(qrCode));
    }

    @Override
    public BatchQrCodeResponse getByBatchId(String batchId) {
        return batchQrCodeRepository.findByBatchId(batchId)
                .map(this::toResponse)
                .orElseThrow(() -> new AppException(ErrorCode.QR_CODE_NOT_FOUND));
    }

    private String readStatus(String batchId, String batchJson) {
        try {
            JsonNode batch = objectMapper.readTree(batchJson);
            JsonNode status = batch.get("status");
            return status != null && !status.isNull() ? status.asText() : "";
        } catch (JsonProcessingException e) {
            log.warn("Unable to parse batch {} while generating QR: {}", batchId, e.getMessage());
            throw new AppException(ErrorCode.TRACE_DATA_UNAVAILABLE);
        }
    }

    private String buildTraceUrl(String batchId) {
        String baseUrl = traceWebBaseUrl == null || traceWebBaseUrl.isBlank()
                ? "http://localhost:5173"
                : traceWebBaseUrl.trim();

        while (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        return baseUrl + "/trace/" + UriUtils.encodePathSegment(batchId, StandardCharsets.UTF_8);
    }

    private String generateQrPngBase64(String content) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.MARGIN, 2);

            BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, 420, 420, hints);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (WriterException | IOException e) {
            log.warn("Unable to generate QR code: {}", e.getMessage());
            throw new AppException(ErrorCode.QR_CODE_GENERATION_FAILED);
        }
    }

    private BatchQrCodeResponse toResponse(BatchQrCode qrCode) {
        return BatchQrCodeResponse.builder()
                .id(qrCode.getId())
                .batchId(qrCode.getBatchId())
                .traceUrl(qrCode.getTraceUrl())
                .qrCodeImageBase64(qrCode.getQrCodeImageBase64())
                .qrCodeDataUrl(qrCode.getQrCodeDataUrl())
                .statusAtGeneration(qrCode.getStatusAtGeneration())
                .generatedByMspId(qrCode.getGeneratedByMspId())
                .generatedAt(qrCode.getGeneratedAt())
                .build();
    }
}
