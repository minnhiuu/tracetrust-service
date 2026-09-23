package iuh.fit.ktpm18a.service;

import iuh.fit.ktpm18a.dto.request.ApproveOrganizationRegistrationRequest;
import iuh.fit.ktpm18a.dto.request.CreateOrganizationRegistrationRequest;
import iuh.fit.ktpm18a.dto.request.RejectOrganizationRegistrationRequest;
import iuh.fit.ktpm18a.dto.response.OrganizationRegistrationResponse;
import iuh.fit.ktpm18a.entity.OrganizationRegistrationStatus;

import java.util.List;

public interface OrganizationRegistrationService {
    OrganizationRegistrationResponse create(CreateOrganizationRegistrationRequest request);
    List<OrganizationRegistrationResponse> getRegistrations(OrganizationRegistrationStatus status);
    OrganizationRegistrationResponse getById(String id);
    OrganizationRegistrationResponse approve(String id, ApproveOrganizationRegistrationRequest request);
    OrganizationRegistrationResponse reject(String id, RejectOrganizationRegistrationRequest request);
}
