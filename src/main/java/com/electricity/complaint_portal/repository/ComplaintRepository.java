package com.electricity.complaint_portal.repository;

import com.electricity.complaint_portal.entity.Complaint;
import com.electricity.complaint_portal.entity.Consumer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    Optional<Complaint> findByComplaintNumber(String complaintNumber);                        // Find a complaint by its unique complaint number

    List<Complaint> findByConsumerOrderByComplaintDateDesc(Consumer consumer);               // Retrieve all complaints raised by a specific consumer

    List<Complaint> findByStatus(String status);                                            // Filter complaints by status

    List<Complaint> findByComplaintNumberContainingIgnoreCaseOrComplaintDescriptionContainingIgnoreCase(                         // Search complaints by description or complaint number
            String complaintNumber, String complaintDescription);

    List<Complaint> findByStatusAndComplaintNumberContainingIgnoreCaseOrStatusAndComplaintDescriptionContainingIgnoreCase(      // Search complaints by description/number AND filter by status
            String status1, String complaintNumber, String status2, String complaintDescription);
            
    long countByStatus(String status);                                                     // Count complaints by status
}
