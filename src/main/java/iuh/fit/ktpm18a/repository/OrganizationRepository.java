package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.Organization;
import iuh.fit.ktpm18a.entity.OrganizationType;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationRepository extends MongoRepository<Organization, String> {
    Optional<Organization> findByCode(String code);
    Optional<Organization> findFirstByFabricMspId(String fabricMspId);
    List<Organization> findByTypeOrderByNameAsc(OrganizationType type);
    List<Organization> findAllByOrderByNameAsc();
    boolean existsByCode(String code);
    boolean existsByTaxCode(String taxCode);
    long countByType(OrganizationType type);
}
