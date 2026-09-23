package iuh.fit.ktpm18a.repository;

import iuh.fit.ktpm18a.entity.TransportOrder;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransportOrderRepository extends MongoRepository<TransportOrder, String> {
    List<TransportOrder> findAllByOrderByRequestedAtDesc();
    List<TransportOrder> findByRequestedByOrgIdOrderByRequestedAtDesc(String requestedByOrgId);
    List<TransportOrder> findByAssignedTransportOrgIdOrderByRequestedAtDesc(String assignedTransportOrgId);
    List<TransportOrder> findByDestinationOrgIdOrderByRequestedAtDesc(String destinationOrgId);
}
