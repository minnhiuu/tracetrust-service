package iuh.fit.ktpm18a.service;

import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.entity.OrganizationRegistrationRequest;

public interface NotificationEmailService {
    void sendOrganizationRegistrationApproved(
            OrganizationRegistrationRequest registration,
            Organization organization,
            Account account,
            String initialPassword
    );

    void sendOrganizationRegistrationRejected(OrganizationRegistrationRequest registration);
}
