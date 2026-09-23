package iuh.fit.ktpm18a.service.impl;

import iuh.fit.ktpm18a.constant.EntityStatus;
import iuh.fit.ktpm18a.dto.request.UpdateOrganizationProfileRequest;
import iuh.fit.ktpm18a.dto.response.OrganizationResponse;
import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.entity.OrganizationType;
import iuh.fit.ktpm18a.repository.OrganizationRepository;
import iuh.fit.ktpm18a.service.FabricAccessService;
import iuh.fit.ktpm18a.service.OrganizationDirectoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganizationDirectoryServiceImpl implements OrganizationDirectoryService {

    private final OrganizationRepository organizationRepository;
    private final FabricAccessService fabricAccessService;

    @Override
    public List<OrganizationResponse> getOrganizations(OrganizationType type) {
        List<Organization> organizations = type == null
                ? organizationRepository.findAllByOrderByNameAsc()
                : organizationRepository.findByTypeOrderByNameAsc(type);

        return organizations.stream()
                .filter(organization -> organization.getStatus() == EntityStatus.ACTIVE)
                .map(this::toResponse)
                .toList();
    }

    @Override
    public OrganizationResponse getCurrentOrganization() {
        return toResponse(fabricAccessService.currentOrganization());
    }

    @Override
    public OrganizationResponse updateCurrentOrganization(UpdateOrganizationProfileRequest request) {
        Organization organization = fabricAccessService.currentOrganization();
        if (request != null) {
            organization.setName(trimToNull(request.getName()));
            organization.setTaxCode(trimToNull(request.getTaxCode()));
            organization.setAddress(trimToNull(request.getAddress()));
            organization.setRepresentativeName(trimToNull(request.getRepresentativeName()));
            organization.setRepresentativeEmail(trimToNull(request.getRepresentativeEmail()));
            organization.setRepresentativePhone(trimToNull(request.getRepresentativePhone()));
            organization.setBusinessLicenseUrl(trimToNull(request.getBusinessLicenseUrl()));
        }
        return toResponse(organizationRepository.save(organization));
    }

    private OrganizationResponse toResponse(Organization organization) {
        return OrganizationResponse.builder()
                .id(organization.getId())
                .code(organization.getCode())
                .name(organization.getName())
                .type(organization.getType())
                .taxCode(organization.getTaxCode())
                .address(organization.getAddress())
                .representativeName(organization.getRepresentativeName())
                .representativeEmail(organization.getRepresentativeEmail())
                .representativePhone(organization.getRepresentativePhone())
                .businessLicenseUrl(organization.getBusinessLicenseUrl())
                .fabricMspId(organization.getFabricMspId())
                .smartCaUserId(organization.getSmartCaUserId())
                .smartCaCertificateSerial(organization.getSmartCaCertificateSerial())
                .smartCaCertificateSubject(organization.getSmartCaCertificateSubject())
                .smartCaCertificateIssuer(organization.getSmartCaCertificateIssuer())
                .smartCaCertificateFingerprint(organization.getSmartCaCertificateFingerprint())
                .smartCaStatus(organization.getSmartCaStatus())
                .status(organization.getStatus())
                .build();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
