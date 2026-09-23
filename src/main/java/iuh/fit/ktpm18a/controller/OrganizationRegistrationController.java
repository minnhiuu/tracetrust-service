package iuh.fit.ktpm18a.controller;

import iuh.fit.ktpm18a.dto.request.ApproveOrganizationRegistrationRequest;
import iuh.fit.ktpm18a.dto.request.CreateOrganizationRegistrationRequest;
import iuh.fit.ktpm18a.dto.request.RejectOrganizationRegistrationRequest;
import iuh.fit.ktpm18a.dto.response.ApiResponse;
import iuh.fit.ktpm18a.dto.response.OrganizationRegistrationResponse;
import iuh.fit.ktpm18a.entity.OrganizationRegistrationStatus;
import iuh.fit.ktpm18a.service.OrganizationRegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/organization-registrations")
@RequiredArgsConstructor
public class OrganizationRegistrationController {

    private final OrganizationRegistrationService organizationRegistrationService;

    @PostMapping
    public ApiResponse<OrganizationRegistrationResponse> create(
            @RequestBody @Valid CreateOrganizationRegistrationRequest request
    ) {
        return ApiResponse.success("Organization registration submitted", organizationRegistrationService.create(request));
    }

    @GetMapping
    public ApiResponse<List<OrganizationRegistrationResponse>> getRegistrations(
            @RequestParam(required = false) OrganizationRegistrationStatus status
    ) {
        return ApiResponse.success(organizationRegistrationService.getRegistrations(status));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrganizationRegistrationResponse> getById(@PathVariable String id) {
        return ApiResponse.success(organizationRegistrationService.getById(id));
    }

    @PostMapping("/{id}/approve")
    public ApiResponse<OrganizationRegistrationResponse> approve(
            @PathVariable String id,
            @RequestBody(required = false) ApproveOrganizationRegistrationRequest request
    ) {
        return ApiResponse.success("Organization registration approved", organizationRegistrationService.approve(id, request));
    }

    @PostMapping("/{id}/reject")
    public ApiResponse<OrganizationRegistrationResponse> reject(
            @PathVariable String id,
            @RequestBody(required = false) RejectOrganizationRegistrationRequest request
    ) {
        return ApiResponse.success("Organization registration rejected", organizationRegistrationService.reject(id, request));
    }
}
