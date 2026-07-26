package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.Role;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends MongoRepository<Role, String> {
    Optional<Role> findByRoleName(String roleName);
    boolean existsByRoleName(String roleName);
}
