package iuh.fit.ktpm18a.service;

import iuh.fit.ktpm18a.dto.response.OrganizationResponse;
import iuh.fit.ktpm18a.dto.request.UpdateOrganizationProfileRequest;
import iuh.fit.ktpm18a.entity.OrganizationType;

import java.util.List;

public interface OrganizationDirectoryService {
    List<OrganizationResponse> getOrganizations(OrganizationType type);
    OrganizationResponse getCurrentOrganization();
    OrganizationResponse updateCurrentOrganization(UpdateOrganizationProfileRequest request);
}
