package iuh.fit.ktpm18a.service.impl;

import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.entity.OrganizationRegistrationRequest;
import iuh.fit.ktpm18a.service.NotificationEmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationEmailServiceImpl implements NotificationEmailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${app.mail.from:noreply@tracetrust.local}")
    private String fromAddress;

    @Value("${app.mail.login-url:http://localhost:3000/login}")
    private String loginUrl;

    @Override
    public void sendOrganizationRegistrationApproved(
            OrganizationRegistrationRequest registration,
            Organization organization,
            Account account,
            String initialPassword
    ) {
        String subject = "[TraceTrust] Ho so dang ky da duoc duyet";
        String text = """
                Xin chao %s,

                Ho so dang ky cua %s da duoc phe duyet tren he thong TraceTrust.

                Thong tin dang nhap:
                - Ten dang nhap: %s
                - Mat khau tam: %s
                - Ma to chuc: %s
                - Loai to chuc: %s
                - Fabric MSP: %s

                Vui long dang nhap tai: %s

                Sau khi dang nhap, vui long doi mat khau tam va kiem tra thong tin to chuc.

                TraceTrust
                """.formatted(
                valueOrFallback(registration.getRepresentativeName(), "Quy khach"),
                valueOrFallback(registration.getBusinessName(), organization.getName()),
                account.getEmail(),
                initialPassword,
                organization.getCode(),
                organization.getType(),
                organization.getFabricMspId(),
                loginUrl
        );

        send(registration.getRepresentativeEmail(), subject, text);
    }

    @Override
    public void sendOrganizationRegistrationRejected(OrganizationRegistrationRequest registration) {
        String subject = "[TraceTrust] Ho so dang ky chua duoc phe duyet";
        String text = """
                Xin chao %s,

                Ho so dang ky cua %s chua duoc phe duyet tren he thong TraceTrust.

                Ly do/Ghi chu:
                %s

                Vui long kiem tra lai thong tin va lien he co quan quan ly neu can bo sung ho so.

                TraceTrust
                """.formatted(
                valueOrFallback(registration.getRepresentativeName(), "Quy khach"),
                valueOrFallback(registration.getBusinessName(), "doanh nghiep/trang trai"),
                valueOrFallback(registration.getReviewNote(), "Chua co ghi chu")
        );

        send(registration.getRepresentativeEmail(), subject, text);
    }

    private void send(String toAddress, String subject, String text) {
        if (!mailEnabled) {
            log.info("Email notification is disabled. Skip sending '{}' to {}", subject, toAddress);
            return;
        }

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            log.warn("Email notification is enabled but JavaMailSender is not available. Skip sending to {}", toAddress);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(toAddress);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
            log.info("Sent email notification '{}' to {}", subject, toAddress);
        } catch (Exception exception) {
            log.warn("Could not send email notification '{}' to {}: {}", subject, toAddress, exception.getMessage());
        }
    }

    private String valueOrFallback(String value, String fallback) {
        return value != null && !value.isBlank() ? value : fallback;
    }
}
