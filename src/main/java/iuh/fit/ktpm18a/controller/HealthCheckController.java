package iuh.fit.ktpm18a.controller;

import iuh.fit.ktpm18a.dto.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthCheckController {

    @GetMapping("/health")
    public ApiResponse<String> healthCheck() {
        return ApiResponse.success("System is up and running");
    }
}
