package iuh.fit.ktpm18a.config;

import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.repository.AccountRepository;
import iuh.fit.ktpm18a.util.JwtTokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class RefreshTokenCleanupScheduler {

    private final AccountRepository accountRepository;
    private final JwtTokenUtil jwtTokenUtil;

    // Run periodically based on environmental config
    @Scheduled(fixedRateString = "${jwt.refresh.cleanup-ms}")
    public void cleanupExpiredRefreshTokens() {
        log.info("Starting scheduled cleanup of expired refresh tokens...");
        List<Account> accounts = accountRepository.findAll();
        int count = 0;

        for (Account account : accounts) {
            String token = account.getRefreshToken();
            if (token != null) {
                if (!jwtTokenUtil.validateTokenOnly(token)) {
                    log.info("Clearing expired refresh token for account: {}", account.getEmail());
                    account.setRefreshToken(null);
                    accountRepository.save(account);
                    count++;
                }
            }
        }
        log.info("Cleanup completed. Cleared {} expired refresh tokens.", count);
    }
}
