package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.OrganizationRegistrationRequest;
import iuh.fit.ktpm18a.entity.OrganizationRegistrationStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrganizationRegistrationRepository extends MongoRepository<OrganizationRegistrationRequest, String> {
    List<OrganizationRegistrationRequest> findAllByOrderBySubmittedAtDesc();
    List<OrganizationRegistrationRequest> findByRegistrationStatusOrderBySubmittedAtDesc(OrganizationRegistrationStatus registrationStatus);
    boolean existsByTaxCodeAndRegistrationStatus(String taxCode, OrganizationRegistrationStatus registrationStatus);
    boolean existsByRepresentativeEmailAndRegistrationStatus(String representativeEmail, OrganizationRegistrationStatus registrationStatus);
}
