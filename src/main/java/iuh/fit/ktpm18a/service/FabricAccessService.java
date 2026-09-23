package iuh.fit.ktpm18a.service;

import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.entity.Organization;

public interface FabricAccessService {
    Account currentAccount();
    Organization currentOrganization();
    String currentFabricMspId();
    String requireCurrentOrg(String... allowedMspIds);
}
