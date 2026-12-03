package com.electricity.complaint_portal.service;
import com.electricity.complaint_portal.dto.ConsumerRegisterDto;
import com.electricity.complaint_portal.entity.Consumer;
import com.electricity.complaint_portal.repository.ConsumerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
@Service
public class ConsumerService {
    @Autowired
    private ConsumerRepository consumerRepository;
    public Consumer registerConsumer(ConsumerRegisterDto dto){
        if(consumerRepository.existsByEmail(dto.getEmail())){
            throw new RuntimeException("Email address is already registered!");
        }
        Consumer consumer = new Consumer();
        consumer.setName(dto.getName());
        consumer.setMobile(dto.getMobile());
        consumer.setEmail(dto.getEmail());
        consumer.setAddress(dto.getAddress());
        consumer.setPassword(dto.getPassword());
        consumer.setRegistrationDate(java.time.LocalDate.now());
        String generatedNumber = generateNextConsumerNumber();
        consumer.setConsumerNumber(generatedNumber);
        return consumerRepository.save(consumer);
    }
     public Consumer loginConsumer(String consumerNumber, String password) {
        Optional<Consumer> consumerOpt = consumerRepository.findByConsumerNumber(consumerNumber);
        if (consumerOpt.isPresent()) {
            Consumer consumer = consumerOpt.get();
            if (consumer.getPassword().equals(password)) {
                return consumer;
            }
        }
        throw new RuntimeException("Invalid Consumer Number or Password!");
    }
        private String generateNextConsumerNumber() {
        List<Consumer> allConsumers = consumerRepository.findAll();
        long maxNum = 0;
        for (Consumer c : allConsumers) {
            String numStr = c.getConsumerNumber();
            if (numStr != null && numStr.startsWith("con")) {
                try {
                    long val = Long.parseLong(numStr.substring(3));
                    if (val > maxNum) {
                        maxNum = val;
                    }
                } catch (NumberFormatException e) { }                           // Ignore malformed numbers
            }
        }
        return String.format("con%04d", maxNum + 1);
    }
    public List<Consumer> getAllConsumers() {
        return consumerRepository.findAll();
    }
    public List<Consumer> searchConsumers(String query) {
        if (query == null || query.trim().isEmpty()) {
            return consumerRepository.findAll();
        }
        return consumerRepository.findByNameContainingIgnoreCaseOrConsumerNumberContainingIgnoreCase(query, query);
    }
    public Consumer getConsumerById(Long id) {
        return consumerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consumer not found!"));
    }
}
