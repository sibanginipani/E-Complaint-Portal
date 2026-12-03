package com.electricity.complaint_portal.service;
import org.springframework.transaction.annotation.Transactional;
import com.electricity.complaint_portal.dto.ComplaintDto;
import com.electricity.complaint_portal.entity.Complaint;
import com.electricity.complaint_portal.entity.Consumer;
import com.electricity.complaint_portal.repository.ComplaintRepository;
import com.electricity.complaint_portal.repository.ConsumerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
@Service
public class ComplaintService {
    @Autowired
    private ComplaintRepository complaintRepository;
    @Autowired
    private ConsumerRepository consumerRepository;
    public Complaint raiseComplaint(ComplaintDto dto, Long consumerId) {
        Consumer consumer = consumerRepository.findById(consumerId)
                .orElseThrow(() -> new RuntimeException("Consumer not found!"));

        Complaint complaint = new Complaint();
        complaint.setComplaintType(dto.getComplaintType());
        complaint.setComplaintDescription(dto.getComplaintDescription());
        complaint.setComplaintDate(LocalDate.now());
        complaint.setStatus("Pending");
        complaint.setConsumer(consumer);
        String generatedNumber = generateNextComplaintNumber();
        complaint.setComplaintNumber(generatedNumber);

        return complaintRepository.save(complaint);
    }
    public List<Complaint> getComplaintHistory(Consumer consumer) {
        return complaintRepository.findByConsumerOrderByComplaintDateDesc(consumer);
    }
    private String generateNextComplaintNumber() {
        List<Complaint> allComplaints = complaintRepository.findAll();
        long nextNum = 101;

        for (Complaint c : allComplaints) {
            try {
                String numericPart = c.getComplaintNumber().replaceAll("[^0-9]", "");
                if (!numericPart.isEmpty()) {
                    long num = Long.parseLong(numericPart);
                    if (num >= nextNum) {
                        nextNum = num + 1;
                    }
                }
            } catch (Exception e) {}
        }
        return "CMP" + nextNum;
    }
        public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    public List<Complaint> searchAndFilterComplaints(String query, String status) {
        boolean hasQuery = (query != null && !query.trim().isEmpty());
        boolean hasStatus = (status != null && !status.trim().isEmpty() && !status.equalsIgnoreCase("ALL"));

        if (hasQuery && hasStatus) {
            return complaintRepository.findByStatusAndComplaintNumberContainingIgnoreCaseOrStatusAndComplaintDescriptionContainingIgnoreCase(
                    status, query, status, query);
        } else if (hasQuery) {
            return complaintRepository.findByComplaintNumberContainingIgnoreCaseOrComplaintDescriptionContainingIgnoreCase(query, query);
        } else if (hasStatus) {
            return complaintRepository.findByStatus(status);
        } else {
            return complaintRepository.findAll();
        }
    }
    @Transactional
    public Complaint updateComplaintStatus(Long complaintId, String newStatus) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found!"));
        
        if ("Resolved".equals(complaint.getStatus())) {
            throw new RuntimeException("Resolved complaints cannot be reopened or updated!");
        }
        
        if (newStatus.equals("Pending") || newStatus.equals("In Progress") || newStatus.equals("Resolved")) {
            complaint.setStatus(newStatus);
            return complaintRepository.save(complaint);
        } else {
            throw new RuntimeException("Invalid status update value!");
        }
    }
    public long getCountByStatus(String status) {
        return complaintRepository.countByStatus(status);
    }
}
