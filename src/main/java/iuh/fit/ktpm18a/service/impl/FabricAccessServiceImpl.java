package iuh.fit.ktpm18a.service.impl;

import iuh.fit.ktpm18a.constant.EntityStatus;
import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.exception.AppException;
import iuh.fit.ktpm18a.exception.ErrorCode;
import iuh.fit.ktpm18a.repository.AccountRepository;
import iuh.fit.ktpm18a.repository.OrganizationRepository;
import iuh.fit.ktpm18a.service.FabricAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class FabricAccessServiceImpl implements FabricAccessService {

    private final AccountRepository accountRepository;
    private final OrganizationRepository organizationRepository;

    @Override
    public String currentFabricMspId() {
        return currentOrganization().getFabricMspId();
    }

    @Override
    public String requireCurrentOrg(String... allowedMspIds) {
        String currentMspId = currentFabricMspId();
        boolean allowed = Arrays.stream(allowedMspIds)
                .anyMatch(allowedMspId -> allowedMspId.equalsIgnoreCase(currentMspId));

        if (!allowed) {
            throw new AccessDeniedException("Current organization cannot perform this Fabric operation");
        }

        return currentMspId;
    }

    @Override
    public Organization currentOrganization() {
        Account account = currentAccount();
        String organizationId = account.getOrganizationId();

        if (organizationId == null || organizationId.isBlank()) {
            throw new AccessDeniedException("Current account is not mapped to an organization");
        }

        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new AccessDeniedException("Current organization does not exist"));

        if (organization.getStatus() != EntityStatus.ACTIVE) {
            throw new AccessDeniedException("Current organization is inactive");
        }

        if (organization.getFabricMspId() == null || organization.getFabricMspId().isBlank()) {
            throw new AccessDeniedException("Current organization is not mapped to a Fabric MSP");
        }

        return organization;
    }

    @Override
    public Account currentAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof Account account) {
            return account;
        }

        if (principal instanceof String email && !"anonymousUser".equals(email)) {
            return accountRepository.findByEmail(email)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        }

        throw new AppException(ErrorCode.UNAUTHENTICATED);
    }
}
