package iuh.fit.ktpm18a.config;

import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.entity.Group;
import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.entity.OrganizationType;
import iuh.fit.ktpm18a.entity.Permission;
import iuh.fit.ktpm18a.entity.Role;
import iuh.fit.ktpm18a.entity.RolePermission;
import iuh.fit.ktpm18a.entity.SmartCaStatus;
import iuh.fit.ktpm18a.repository.AccountRepository;
import iuh.fit.ktpm18a.repository.GroupRepository;
import iuh.fit.ktpm18a.repository.OrganizationRepository;
import iuh.fit.ktpm18a.repository.PermissionRepository;
import iuh.fit.ktpm18a.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final GroupRepository groupRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final MongoTemplate mongoTemplate;

    @Value("${admin.email}")
    private String adminEmail;

    @Value("${admin.password}")
    private String adminPassword;

    @Value("${seed.organization-user.password:Org@123456}")
    private String organizationUserPassword;

    @Override
    public void run(String... args) {
        log.info("Checking and seeding dynamic permissions...");
        ensureOrganizationIndexes();

        // 1. Define dynamic system permissions
        List<Permission> defaultPermissions = Arrays.asList(
                Permission.builder().permissionName("MANAGE_SYSTEM").description("Allows all operations on system").category("SYSTEM").build(),
                Permission.builder().permissionName("VIEW_DASHBOARD").description("Allows viewing dashboard info").category("DASHBOARD").build(),
                Permission.builder().permissionName("TRACE_MEAT").description("Allows tracing meat origins").category("TRACEABILITY").build(),
                Permission.builder().permissionName("MANAGE_BATCHES").description("Allows managing livestock and meat batches").category("TRACEABILITY").build()
        );

        List<Permission> seededPermissions = new ArrayList<>();
        for (Permission perm : defaultPermissions) {
            Permission existing = permissionRepository.findByPermissionName(perm.getPermissionName()).orElse(null);
            if (existing == null) {
                log.info("Seeding permission: {}", perm.getPermissionName());
                seededPermissions.add(permissionRepository.save(perm));
            } else {
                seededPermissions.add(existing);
            }
        }

        // 2. Create default ADMIN_ROLE if not exists
        Role adminRole = roleRepository.findByRoleName("ADMIN_ROLE").orElse(null);
        if (adminRole == null) {
            log.info("Creating default ADMIN_ROLE...");
            List<RolePermission> rolePermissions = new ArrayList<>();
            for (Permission p : seededPermissions) {
                rolePermissions.add(RolePermission.builder().permissionId(p.getId()).action("ALL").build());
            }
            adminRole = Role.builder()
                    .roleName("ADMIN_ROLE")
                    .description("Administrator Role")
                    .permissions(rolePermissions)
                    .build();
            adminRole = roleRepository.save(adminRole);
        }

        // 3. Create default ADMIN_GROUP if not exists
        Group adminGroup = groupRepository.findByGroupName("ADMIN_GROUP").orElse(null);
        if (adminGroup == null) {
            log.info("Creating default ADMIN_GROUP...");
            adminGroup = Group.builder()
                    .groupName("ADMIN_GROUP")
                    .description("Administrator Group")
                    .roleIds(Collections.singletonList(adminRole.getId()))
                    .build();
            adminGroup = groupRepository.save(adminGroup);
        }

        // 4. Seed Fabric organizations
        List<OrganizationSeed> organizationSeeds = List.of(
                new OrganizationSeed("FARM", "Farm Organization", OrganizationType.FARM, "FarmOrgMSP", "farm01@tracetrust.com", "FARM001"),
                new OrganizationSeed("VETERINARY", "Veterinary Organization", OrganizationType.VETERINARY, "VeterinaryOrgMSP", "veterinary01@tracetrust.com", "VET001"),
                new OrganizationSeed("TRANSPORT", "Transport Organization", OrganizationType.TRANSPORT, "TransportOrgMSP", "transport01@tracetrust.com", "TRANS001"),
                new OrganizationSeed("SLAUGHTER", "Slaughter Organization", OrganizationType.SLAUGHTER, "SlaughterOrgMSP", "slaughter01@tracetrust.com", "SLA001"),
                new OrganizationSeed("WHOLESALE", "Wholesale Organization", OrganizationType.WHOLESALE, "WholesaleOrgMSP", "wholesale01@tracetrust.com", "WHO001"),
                new OrganizationSeed("RETAIL", "Retail Organization", OrganizationType.RETAIL, "RetailOrgMSP", "retail01@tracetrust.com", "RET001"),
                new OrganizationSeed("REGULATOR", "Regulator Organization", OrganizationType.REGULATOR, "RegulatorOrgMSP", "regulator01@tracetrust.com", "REG001")
        );
        Map<String, Organization> organizationsByCode = seedOrganizations(organizationSeeds);

        // 5. Create/update default admin Account
        Organization regulatorOrganization = organizationsByCode.get("REGULATOR");
        Account adminAccount = accountRepository.findByEmail(adminEmail).orElse(null);
        if (adminAccount == null) {
            log.info("Creating default Admin Account: {}...", adminEmail);
            adminAccount = Account.builder()
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .employeeId("EMP001")
                    .groupIds(Collections.singletonList(adminGroup.getId()))
                    .organizationId(regulatorOrganization.getId())
                    .organizationCode(regulatorOrganization.getCode())
                    .fullName("TraceTrust Admin")
                    .roleInOrganization("ADMIN")
                    .smartCaStatus(SmartCaStatus.NOT_LINKED)
                    .build();
            accountRepository.save(adminAccount);
            log.info("Database seeded successfully: {} / ******", adminEmail);
        } else {
            boolean changed = false;
            if (adminAccount.getOrganizationId() == null || adminAccount.getOrganizationId().isBlank()) {
                adminAccount.setOrganizationId(regulatorOrganization.getId());
                adminAccount.setOrganizationCode(regulatorOrganization.getCode());
                changed = true;
            }
            if (adminAccount.getRoleInOrganization() == null || adminAccount.getRoleInOrganization().isBlank()) {
                adminAccount.setRoleInOrganization("ADMIN");
                changed = true;
            }
            if (adminAccount.getSmartCaStatus() == null) {
                adminAccount.setSmartCaStatus(SmartCaStatus.NOT_LINKED);
                changed = true;
            }
            if (changed) {
                accountRepository.save(adminAccount);
                log.info("Updated default Admin Account identity metadata: {}", regulatorOrganization.getCode());
            }
        }

        // 6. Create/update one test account per Fabric organization
        for (OrganizationSeed seed : organizationSeeds) {
            seedOrganizationAccount(seed, organizationsByCode.get(seed.code()), adminGroup);
        }
    }

    private Map<String, Organization> seedOrganizations(List<OrganizationSeed> seeds) {
        Map<String, Organization> organizationsByCode = new LinkedHashMap<>();

        for (OrganizationSeed seed : seeds) {
            Organization organization = organizationRepository.findByCode(seed.code()).orElse(null);
            if (organization == null) {
                log.info("Seeding organization: {} / {}", seed.code(), seed.fabricMspId());
                organization = Organization.builder()
                        .code(seed.code())
                        .name(seed.name())
                        .type(seed.type())
                        .fabricMspId(seed.fabricMspId())
                        .smartCaStatus(SmartCaStatus.NOT_LINKED)
                        .build();
                organization = organizationRepository.save(organization);
            } else {
                boolean changed = false;
                if (!seed.name().equals(organization.getName())) {
                    organization.setName(seed.name());
                    changed = true;
                }
                if (!seed.fabricMspId().equals(organization.getFabricMspId())) {
                    organization.setFabricMspId(seed.fabricMspId());
                    changed = true;
                }
                if (organization.getType() != seed.type()) {
                    organization.setType(seed.type());
                    changed = true;
                }
                if (organization.getSmartCaStatus() == null) {
                    organization.setSmartCaStatus(SmartCaStatus.NOT_LINKED);
                    changed = true;
                }
                if (changed) {
                    organization = organizationRepository.save(organization);
                }
            }

            organizationsByCode.put(seed.code(), organization);
        }

        return organizationsByCode;
    }

    private void seedOrganizationAccount(OrganizationSeed seed, Organization organization, Group adminGroup) {
        Account account = accountRepository.findByEmail(seed.email()).orElse(null);
        if (account == null) {
            log.info("Seeding organization account: {} ({})", seed.email(), seed.code());
            account = Account.builder()
                    .email(seed.email())
                    .password(passwordEncoder.encode(organizationUserPassword))
                    .employeeId(seed.employeeId())
                    .groupIds(Collections.singletonList(adminGroup.getId()))
                    .organizationId(organization.getId())
                    .organizationCode(organization.getCode())
                    .fullName(seed.name() + " Representative")
                    .roleInOrganization("OWNER")
                    .smartCaStatus(SmartCaStatus.NOT_LINKED)
                    .build();
            accountRepository.save(account);
            return;
        }

        boolean changed = false;
        if (account.getOrganizationId() == null || !account.getOrganizationId().equals(organization.getId())) {
            account.setOrganizationId(organization.getId());
            changed = true;
        }
        if (account.getOrganizationCode() == null || !account.getOrganizationCode().equals(organization.getCode())) {
            account.setOrganizationCode(organization.getCode());
            changed = true;
        }
        if (account.getFullName() == null || account.getFullName().isBlank()) {
            account.setFullName(seed.name() + " Representative");
            changed = true;
        }
        if (account.getRoleInOrganization() == null || account.getRoleInOrganization().isBlank()) {
            account.setRoleInOrganization("OWNER");
            changed = true;
        }
        if (account.getSmartCaStatus() == null) {
            account.setSmartCaStatus(SmartCaStatus.NOT_LINKED);
            changed = true;
        }
        if (changed) {
            accountRepository.save(account);
        }
    }

    private void ensureOrganizationIndexes() {
        mongoTemplate.indexOps(Organization.class).getIndexInfo().stream()
                .filter(this::isLegacyUniqueFabricMspIndex)
                .forEach(indexInfo -> {
                    log.info("Dropping legacy unique Fabric MSP index on organizations: {}", indexInfo.getName());
                    mongoTemplate.indexOps(Organization.class).dropIndex(indexInfo.getName());
                });

        mongoTemplate.indexOps(Organization.class)
                .ensureIndex(new Index().on("fabricMspId", Sort.Direction.ASC));
    }

    private boolean isLegacyUniqueFabricMspIndex(IndexInfo indexInfo) {
        return indexInfo.isUnique()
                && indexInfo.getIndexFields().size() == 1
                && indexInfo.getIndexFields().stream()
                .anyMatch(indexField -> "fabricMspId".equals(indexField.getKey()));
    }

    private record OrganizationSeed(
            String code,
            String name,
            OrganizationType type,
            String fabricMspId,
            String email,
            String employeeId
    ) {
    }
}
