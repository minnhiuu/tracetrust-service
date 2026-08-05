package iuh.fit.ktpm18a.config;

import iuh.fit.ktpm18a.entity.Account;
import iuh.fit.ktpm18a.entity.Group;
import iuh.fit.ktpm18a.entity.Permission;
import iuh.fit.ktpm18a.entity.Role;
import iuh.fit.ktpm18a.entity.RolePermission;
import iuh.fit.ktpm18a.repository.AccountRepository;
import iuh.fit.ktpm18a.repository.GroupRepository;
import iuh.fit.ktpm18a.repository.PermissionRepository;
import iuh.fit.ktpm18a.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final GroupRepository groupRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.email}")
    private String adminEmail;

    @Value("${admin.password}")
    private String adminPassword;



    @Override
    public void run(String... args) {
        log.info("Checking and seeding dynamic permissions...");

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

        // 4. Create default admin Account if no accounts exist
        if (accountRepository.count() == 0) {
            log.info("Creating default Admin Account: {}...", adminEmail);
            Account adminAccount = Account.builder()
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .employeeId("EMP001")
                    .groupIds(Collections.singletonList(adminGroup.getId()))
                    .build();
            accountRepository.save(adminAccount);
            log.info("Database seeded successfully: {} / ******", adminEmail);
        }
    }
}
