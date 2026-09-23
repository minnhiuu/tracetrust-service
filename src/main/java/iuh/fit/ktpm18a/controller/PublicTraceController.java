package iuh.fit.ktpm18a.controller;

import iuh.fit.ktpm18a.dto.response.ApiResponse;
import iuh.fit.ktpm18a.dto.response.BatchQrCodeResponse;
import iuh.fit.ktpm18a.dto.response.PublicTraceResponse;
import iuh.fit.ktpm18a.service.BatchQrCodeService;
import iuh.fit.ktpm18a.service.PublicTraceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/public/trace")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class PublicTraceController {

    private final PublicTraceService publicTraceService;
    private final BatchQrCodeService batchQrCodeService;

    @GetMapping("/{batchId}")
    public ApiResponse<PublicTraceResponse> traceBatch(@PathVariable String batchId) {
        return ApiResponse.success(publicTraceService.traceBatch(batchId));
    }

    @GetMapping("/{batchId}/qr-code")
    public ApiResponse<BatchQrCodeResponse> traceQrCode(@PathVariable String batchId) {
        return ApiResponse.success(batchQrCodeService.getByBatchId(batchId));
    }
}
