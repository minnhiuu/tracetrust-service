package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.Group;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GroupRepository extends MongoRepository<Group, String> {
    Optional<Group> findByGroupName(String groupName);
    boolean existsByGroupName(String groupName);
}
