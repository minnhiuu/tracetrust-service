package iuh.fit.ktpm18a.controller;

import iuh.fit.ktpm18a.dto.request.UpdateOrganizationProfileRequest;
import iuh.fit.ktpm18a.dto.response.ApiResponse;
import iuh.fit.ktpm18a.dto.response.OrganizationResponse;
import iuh.fit.ktpm18a.entity.OrganizationType;
import iuh.fit.ktpm18a.service.OrganizationDirectoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/organizations")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationDirectoryService organizationDirectoryService;

    @GetMapping
    public ApiResponse<List<OrganizationResponse>> getOrganizations(
            @RequestParam(required = false) OrganizationType type
    ) {
        return ApiResponse.success(organizationDirectoryService.getOrganizations(type));
    }

    @GetMapping("/me")
    public ApiResponse<OrganizationResponse> getCurrentOrganization() {
        return ApiResponse.success(organizationDirectoryService.getCurrentOrganization());
    }

    @PutMapping("/me")
    public ApiResponse<OrganizationResponse> updateCurrentOrganization(
            @RequestBody UpdateOrganizationProfileRequest request
    ) {
        return ApiResponse.success(organizationDirectoryService.updateCurrentOrganization(request));
    }
}
