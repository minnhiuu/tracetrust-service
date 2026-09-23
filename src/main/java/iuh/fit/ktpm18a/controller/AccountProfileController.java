package iuh.fit.ktpm18a.controller;

import iuh.fit.ktpm18a.dto.request.UpdateAccountProfileRequest;
import iuh.fit.ktpm18a.dto.response.AccountProfileResponse;
import iuh.fit.ktpm18a.dto.response.ApiResponse;
import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.exception.AppException;
import iuh.fit.ktpm18a.exception.ErrorCode;
import iuh.fit.ktpm18a.repository.AccountRepository;
import iuh.fit.ktpm18a.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountProfileController {

    private final AccountRepository accountRepository;
    private final OrganizationRepository organizationRepository;

    @GetMapping("/me")
    public ApiResponse<AccountProfileResponse> getCurrentAccount() {
        return ApiResponse.success(toResponse(currentAccount()));
    }

    @PutMapping("/me")
    public ApiResponse<AccountProfileResponse> updateCurrentAccount(
            @RequestBody UpdateAccountProfileRequest request
    ) {
        Account account = currentAccount();
        account.setFullName(trimToNull(request.getFullName()));
        account.setPhone(trimToNull(request.getPhone()));
        account.setEmployeeId(trimToNull(request.getEmployeeId()));
        return ApiResponse.success(toResponse(accountRepository.save(account)));
    }

    private Account currentAccount() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof String email && !email.isBlank()) {
            return accountRepository.findByEmail(email)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        }
        throw new AppException(ErrorCode.UNAUTHENTICATED);
    }

    private AccountProfileResponse toResponse(Account account) {
        String fabricMspId = null;
        if (account.getOrganizationId() != null && !account.getOrganizationId().isBlank()) {
            fabricMspId = organizationRepository.findById(account.getOrganizationId())
                    .map(organization -> organization.getFabricMspId())
                    .orElse(null);
        }

        return AccountProfileResponse.builder()
                .id(account.getId())
                .email(account.getEmail())
                .fullName(account.getFullName())
                .phone(account.getPhone())
                .employeeId(account.getEmployeeId())
                .organizationId(account.getOrganizationId())
                .organizationCode(account.getOrganizationCode())
                .roleInOrganization(account.getRoleInOrganization())
                .fabricMspId(fabricMspId)
                .smartCaUserId(account.getSmartCaUserId())
                .smartCaCertificateSerial(account.getSmartCaCertificateSerial())
                .smartCaCertificateSubject(account.getSmartCaCertificateSubject())
                .smartCaCertificateFingerprint(account.getSmartCaCertificateFingerprint())
                .smartCaStatus(account.getSmartCaStatus())
                .status(account.getStatus())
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
