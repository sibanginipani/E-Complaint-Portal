package com.electricity.complaint_portal.repository;
import com.electricity.complaint_portal.entity.Consumer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface ConsumerRepository extends JpaRepository<Consumer, Long> {
    Optional<Consumer> findByConsumerNumber(String consumerNumber);
    boolean existsByConsumerNumber(String consumerNumber);
    boolean existsByEmail(String email);
    List<Consumer> findByNameContainingIgnoreCaseOrConsumerNumberContainingIgnoreCase(String name, String consumerNumber);
}
