package iuh.fit.ktpm18a.service.impl;

import iuh.fit.ktpm18a.dto.request.ApproveOrganizationRegistrationRequest;
import iuh.fit.ktpm18a.dto.request.CreateOrganizationRegistrationRequest;
import iuh.fit.ktpm18a.dto.request.RejectOrganizationRegistrationRequest;
import iuh.fit.ktpm18a.dto.response.OrganizationRegistrationResponse;
import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.entity.Group;
import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.entity.OrganizationRegistrationRequest;
import iuh.fit.ktpm18a.entity.OrganizationRegistrationStatus;
import iuh.fit.ktpm18a.entity.OrganizationType;
import iuh.fit.ktpm18a.entity.SmartCaStatus;
import iuh.fit.ktpm18a.exception.AppException;
import iuh.fit.ktpm18a.exception.ErrorCode;
import iuh.fit.ktpm18a.repository.AccountRepository;
import iuh.fit.ktpm18a.repository.GroupRepository;
import iuh.fit.ktpm18a.repository.OrganizationRegistrationRepository;
import iuh.fit.ktpm18a.repository.OrganizationRepository;
import iuh.fit.ktpm18a.service.FabricAccessService;
import iuh.fit.ktpm18a.service.NotificationEmailService;
import iuh.fit.ktpm18a.service.OrganizationRegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganizationRegistrationServiceImpl implements OrganizationRegistrationService {

    private static final String REGULATOR_MSP_ID = "RegulatorOrgMSP";
    private static final String ADMIN_GROUP_NAME = "ADMIN_GROUP";

    private final OrganizationRegistrationRepository registrationRepository;
    private final OrganizationRepository organizationRepository;
    private final AccountRepository accountRepository;
    private final GroupRepository groupRepository;
    private final FabricAccessService fabricAccessService;
    private final NotificationEmailService notificationEmailService;
    private final PasswordEncoder passwordEncoder;

    @Value("${seed.organization-user.password:Org@123456}")
    private String defaultOrganizationUserPassword;

    @Override
    public OrganizationRegistrationResponse create(CreateOrganizationRegistrationRequest request) {
        String representativeEmail = normalizeEmail(request.getRepresentativeEmail());
        String taxCode = normalize(request.getTaxCode());

        if (accountRepository.existsByEmail(representativeEmail)
                || registrationRepository.existsByRepresentativeEmailAndRegistrationStatus(
                representativeEmail,
                OrganizationRegistrationStatus.PENDING
        )) {
            throw new AppException(ErrorCode.ORGANIZATION_REGISTRATION_DUPLICATED);
        }

        if (hasText(taxCode)
                && (organizationRepository.existsByTaxCode(taxCode)
                || registrationRepository.existsByTaxCodeAndRegistrationStatus(
                taxCode,
                OrganizationRegistrationStatus.PENDING
        ))) {
            throw new AppException(ErrorCode.ORGANIZATION_REGISTRATION_DUPLICATED);
        }

        OrganizationRegistrationRequest registration = OrganizationRegistrationRequest.builder()
                .organizationType(request.getOrganizationType())
                .registrationStatus(OrganizationRegistrationStatus.PENDING)
                .businessName(normalize(request.getBusinessName()))
                .taxCode(taxCode)
                .address(normalize(request.getAddress()))
                .representativeName(normalize(request.getRepresentativeName()))
                .representativeEmail(representativeEmail)
                .representativePhone(normalize(request.getRepresentativePhone()))
                .businessLicenseUrl(normalize(request.getBusinessLicenseUrl()))
                .smartCaUserId(normalize(request.getSmartCaUserId()))
                .smartCaCertificateSerial(normalize(request.getSmartCaCertificateSerial()))
                .smartCaCertificateSubject(normalize(request.getSmartCaCertificateSubject()))
                .smartCaStatus(resolveSmartCaStatus(null, request.getSmartCaUserId(), request.getSmartCaCertificateSerial()))
                .note(normalize(request.getNote()))
                .submittedAt(Instant.now())
                .build();

        return toResponse(registrationRepository.save(registration), null, null);
    }

    @Override
    public List<OrganizationRegistrationResponse> getRegistrations(OrganizationRegistrationStatus status) {
        requireRegulator();
        List<OrganizationRegistrationRequest> registrations = status == null
                ? registrationRepository.findAllByOrderBySubmittedAtDesc()
                : registrationRepository.findByRegistrationStatusOrderBySubmittedAtDesc(status);

        return registrations.stream()
                .map(registration -> toResponse(registration, null, null))
                .toList();
    }

    @Override
    public OrganizationRegistrationResponse getById(String id) {
        requireRegulator();
        return toResponse(findRegistration(id), null, null);
    }

    @Override
    public OrganizationRegistrationResponse approve(String id, ApproveOrganizationRegistrationRequest request) {
        Account reviewer = fabricAccessService.currentAccount();
        fabricAccessService.requireCurrentOrg(REGULATOR_MSP_ID);

        OrganizationRegistrationRequest registration = findRegistration(id);
        if (registration.getRegistrationStatus() != OrganizationRegistrationStatus.PENDING) {
            throw new AppException(ErrorCode.ORGANIZATION_REGISTRATION_ALREADY_REVIEWED);
        }

        String organizationCode = normalize(request != null ? request.getOrganizationCode() : null);
        if (!hasText(organizationCode)) {
            organizationCode = nextOrganizationCode(registration.getOrganizationType());
        }
        organizationCode = organizationCode.toUpperCase();

        if (organizationRepository.existsByCode(organizationCode)) {
            throw new AppException(ErrorCode.ORGANIZATION_CODE_EXISTED);
        }
        if (accountRepository.existsByEmail(registration.getRepresentativeEmail())) {
            throw new AppException(ErrorCode.USER_EXISTED);
        }

        Organization organization = Organization.builder()
                .code(organizationCode)
                .name(registration.getBusinessName())
                .type(registration.getOrganizationType())
                .taxCode(registration.getTaxCode())
                .address(registration.getAddress())
                .representativeName(registration.getRepresentativeName())
                .representativeEmail(registration.getRepresentativeEmail())
                .representativePhone(registration.getRepresentativePhone())
                .businessLicenseUrl(registration.getBusinessLicenseUrl())
                .fabricMspId(registration.getOrganizationType().getFabricMspId())
                .smartCaUserId(resolveValue(request != null ? request.getSmartCaUserId() : null, registration.getSmartCaUserId()))
                .smartCaCertificateSerial(resolveValue(request != null ? request.getSmartCaCertificateSerial() : null, registration.getSmartCaCertificateSerial()))
                .smartCaCertificateSubject(resolveValue(request != null ? request.getSmartCaCertificateSubject() : null, registration.getSmartCaCertificateSubject()))
                .smartCaCertificateIssuer(normalize(request != null ? request.getSmartCaCertificateIssuer() : null))
                .smartCaCertificateFingerprint(normalize(request != null ? request.getSmartCaCertificateFingerprint() : null))
                .smartCaStatus(resolveSmartCaStatus(
                        request != null ? request.getSmartCaStatus() : null,
                        resolveValue(request != null ? request.getSmartCaUserId() : null, registration.getSmartCaUserId()),
                        resolveValue(request != null ? request.getSmartCaCertificateSerial() : null, registration.getSmartCaCertificateSerial())
                ))
                .build();
        organization = organizationRepository.save(organization);

        String initialPassword = resolveInitialPassword(request);
        Account representativeAccount = Account.builder()
                .email(registration.getRepresentativeEmail())
                .password(passwordEncoder.encode(initialPassword))
                .employeeId(organization.getCode() + "-OWNER")
                .groupIds(defaultGroupIds())
                .organizationId(organization.getId())
                .organizationCode(organization.getCode())
                .fullName(registration.getRepresentativeName())
                .phone(registration.getRepresentativePhone())
                .roleInOrganization("OWNER")
                .smartCaUserId(organization.getSmartCaUserId())
                .smartCaCertificateSerial(organization.getSmartCaCertificateSerial())
                .smartCaCertificateSubject(organization.getSmartCaCertificateSubject())
                .smartCaCertificateFingerprint(organization.getSmartCaCertificateFingerprint())
                .smartCaStatus(organization.getSmartCaStatus())
                .build();
        representativeAccount = accountRepository.save(representativeAccount);

        registration.setRegistrationStatus(OrganizationRegistrationStatus.APPROVED);
        registration.setReviewedByAccountId(reviewer.getId());
        registration.setReviewedByEmail(reviewer.getEmail());
        registration.setReviewedAt(Instant.now());
        registration.setReviewNote(normalize(request != null ? request.getReviewNote() : null));
        registration.setSmartCaUserId(organization.getSmartCaUserId());
        registration.setSmartCaCertificateSerial(organization.getSmartCaCertificateSerial());
        registration.setSmartCaCertificateSubject(organization.getSmartCaCertificateSubject());
        registration.setSmartCaCertificateIssuer(organization.getSmartCaCertificateIssuer());
        registration.setSmartCaCertificateFingerprint(organization.getSmartCaCertificateFingerprint());
        registration.setSmartCaStatus(organization.getSmartCaStatus());
        registration.setApprovedOrganizationId(organization.getId());
        registration.setApprovedAccountId(representativeAccount.getId());
        registration = registrationRepository.save(registration);

        notificationEmailService.sendOrganizationRegistrationApproved(
                registration,
                organization,
                representativeAccount,
                initialPassword
        );

        return toResponse(registration, organization, initialPassword);
    }

    @Override
    public OrganizationRegistrationResponse reject(String id, RejectOrganizationRegistrationRequest request) {
        Account reviewer = fabricAccessService.currentAccount();
        fabricAccessService.requireCurrentOrg(REGULATOR_MSP_ID);

        OrganizationRegistrationRequest registration = findRegistration(id);
        if (registration.getRegistrationStatus() != OrganizationRegistrationStatus.PENDING) {
            throw new AppException(ErrorCode.ORGANIZATION_REGISTRATION_ALREADY_REVIEWED);
        }

        registration.setRegistrationStatus(OrganizationRegistrationStatus.REJECTED);
        registration.setReviewedByAccountId(reviewer.getId());
        registration.setReviewedByEmail(reviewer.getEmail());
        registration.setReviewedAt(Instant.now());
        registration.setReviewNote(normalize(request != null ? request.getReviewNote() : null));

        registration = registrationRepository.save(registration);
        notificationEmailService.sendOrganizationRegistrationRejected(registration);

        return toResponse(registration, null, null);
    }

    private OrganizationRegistrationRequest findRegistration(String id) {
        return registrationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ORGANIZATION_REGISTRATION_NOT_FOUND));
    }

    private void requireRegulator() {
        fabricAccessService.requireCurrentOrg(REGULATOR_MSP_ID);
    }

    private String nextOrganizationCode(OrganizationType organizationType) {
        String prefix = organizationType.getCodePrefix();
        long sequence = organizationRepository.countByType(organizationType) + 1;
        String code = prefix + String.format("%03d", sequence);

        while (organizationRepository.existsByCode(code)) {
            sequence++;
            code = prefix + String.format("%03d", sequence);
        }

        return code;
    }

    private String resolveInitialPassword(ApproveOrganizationRegistrationRequest request) {
        String requestedPassword = normalize(request != null ? request.getAccountPassword() : null);
        return hasText(requestedPassword) ? requestedPassword : defaultOrganizationUserPassword;
    }

    private List<String> defaultGroupIds() {
        return groupRepository.findByGroupName(ADMIN_GROUP_NAME)
                .map(Group::getId)
                .map(Collections::singletonList)
                .orElseGet(Collections::emptyList);
    }

    private OrganizationRegistrationResponse toResponse(
            OrganizationRegistrationRequest registration,
            Organization approvedOrganization,
            String representativeInitialPassword
    ) {
        return OrganizationRegistrationResponse.builder()
                .id(registration.getId())
                .organizationType(registration.getOrganizationType())
                .registrationStatus(registration.getRegistrationStatus())
                .businessName(registration.getBusinessName())
                .taxCode(registration.getTaxCode())
                .address(registration.getAddress())
                .representativeName(registration.getRepresentativeName())
                .representativeEmail(registration.getRepresentativeEmail())
                .representativePhone(registration.getRepresentativePhone())
                .businessLicenseUrl(registration.getBusinessLicenseUrl())
                .smartCaUserId(registration.getSmartCaUserId())
                .smartCaCertificateSerial(registration.getSmartCaCertificateSerial())
                .smartCaCertificateSubject(registration.getSmartCaCertificateSubject())
                .smartCaCertificateIssuer(registration.getSmartCaCertificateIssuer())
                .smartCaCertificateFingerprint(registration.getSmartCaCertificateFingerprint())
                .smartCaStatus(registration.getSmartCaStatus())
                .note(registration.getNote())
                .submittedAt(registration.getSubmittedAt())
                .reviewedByEmail(registration.getReviewedByEmail())
                .reviewedAt(registration.getReviewedAt())
                .reviewNote(registration.getReviewNote())
                .approvedOrganizationId(registration.getApprovedOrganizationId())
                .approvedAccountId(registration.getApprovedAccountId())
                .approvedOrganizationCode(approvedOrganization != null ? approvedOrganization.getCode() : null)
                .approvedFabricMspId(approvedOrganization != null ? approvedOrganization.getFabricMspId() : null)
                .representativeInitialPassword(representativeInitialPassword)
                .build();
    }

    private String normalizeEmail(String value) {
        String normalized = normalize(value);
        return normalized != null ? normalized.toLowerCase() : null;
    }

    private String resolveValue(String preferredValue, String fallbackValue) {
        String preferred = normalize(preferredValue);
        return hasText(preferred) ? preferred : normalize(fallbackValue);
    }

    private SmartCaStatus resolveSmartCaStatus(
            SmartCaStatus requestedStatus,
            String smartCaUserId,
            String certificateSerial
    ) {
        if (requestedStatus != null) {
            return requestedStatus;
        }
        return hasText(smartCaUserId) || hasText(certificateSerial)
                ? SmartCaStatus.PENDING_LINK
                : SmartCaStatus.NOT_LINKED;
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
