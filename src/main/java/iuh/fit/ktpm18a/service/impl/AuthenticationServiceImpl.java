package iuh.fit.ktpm18a.service.impl;

import iuh.fit.ktpm18a.dto.request.AuthenticationRequest;
import iuh.fit.ktpm18a.dto.request.IntrospectRequest;
import iuh.fit.ktpm18a.dto.response.AuthenticationResponse;
import iuh.fit.ktpm18a.dto.response.IntrospectResponse;
import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.exception.AppException;
import iuh.fit.ktpm18a.exception.ErrorCode;
import iuh.fit.ktpm18a.repository.AccountRepository;
import iuh.fit.ktpm18a.repository.OrganizationRepository;
import iuh.fit.ktpm18a.service.AuthenticationService;
import iuh.fit.ktpm18a.util.JwtTokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import iuh.fit.ktpm18a.dto.request.RefreshRequest;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationServiceImpl implements AuthenticationService {

    AccountRepository accountRepository;
    OrganizationRepository organizationRepository;
    PasswordEncoder passwordEncoder;
    JwtTokenUtil jwtTokenUtil;

    @Override
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        Account account = accountRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        boolean authenticated = passwordEncoder.matches(request.getPassword(), account.getPassword());

        if (!authenticated) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        String token = jwtTokenUtil.generateToken(account);
        String refreshToken = jwtTokenUtil.generateRefreshToken(account);

        account.setRefreshToken(refreshToken);
        accountRepository.save(account);

        return buildAuthenticationResponse(account, token, refreshToken);
    }

    @Override
    public IntrospectResponse introspect(IntrospectRequest request) {
        boolean isValid = jwtTokenUtil.validateTokenOnly(request.getToken());
        return IntrospectResponse.builder()
                .valid(isValid)
                .build();
    }

    @Override
    public AuthenticationResponse refresh(RefreshRequest request) {
        String refreshToken = request.getRefreshToken();
        boolean isValid = jwtTokenUtil.validateTokenOnly(refreshToken);
        if (!isValid) {
            throw new AppException(ErrorCode.INVALID_REFRESH_TOKEN);
        }

        String email = jwtTokenUtil.extractEmail(refreshToken);
        Account account = accountRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        if (account.getRefreshToken() == null || !account.getRefreshToken().equals(refreshToken)) {
            throw new AppException(ErrorCode.INVALID_REFRESH_TOKEN);
        }

        String newToken = jwtTokenUtil.generateToken(account);
        String newRefreshToken = jwtTokenUtil.generateRefreshToken(account);

        account.setRefreshToken(newRefreshToken);
        accountRepository.save(account);

        return buildAuthenticationResponse(account, newToken, newRefreshToken);
    }

    private AuthenticationResponse buildAuthenticationResponse(Account account, String token, String refreshToken) {
        String fabricMspId = null;
        if (account.getOrganizationId() != null && !account.getOrganizationId().isBlank()) {
            fabricMspId = organizationRepository.findById(account.getOrganizationId())
                    .map(organization -> organization.getFabricMspId())
                    .orElse(null);
        }

        return AuthenticationResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .accountId(account.getId())
                .email(account.getEmail())
                .fullName(account.getFullName())
                .organizationId(account.getOrganizationId())
                .organizationCode(account.getOrganizationCode())
                .roleInOrganization(account.getRoleInOrganization())
                .fabricMspId(fabricMspId)
                .smartCaStatus(account.getSmartCaStatus() != null ? account.getSmartCaStatus().name() : null)
                .build();
    }
}
