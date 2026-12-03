package com.electricity.complaint_portal.entity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
@Entity
@Table(name="consumer")
public class Consumer {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="consumer_id")
    private Long consumerId;
    @Column(name="consumer_number",nullable=false,unique=true)
    private String consumerNumber;
    @Column(nullable=false)
    private String name;
    @Column(nullable=false)
    private String mobile;
    @Column(nullable = false)
    private String email;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String address;
    @Column(nullable = false)
    private String password;
    @Column(name = "registration_date", nullable = true)
    private LocalDate registrationDate;
    @OneToMany(mappedBy = "consumer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Complaint> complaints = new ArrayList<>();
    public Consumer() {}
    public Long getConsumerId() {
        return consumerId;
    }
    public void setConsumerId(Long consumerId) {
        this.consumerId = consumerId;
    }
    public String getConsumerNumber() {
        return consumerNumber;
    }
    public void setConsumerNumber(String consumerNumber) {
        this.consumerNumber = consumerNumber;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getMobile() {
        return mobile;
    }
    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getAddress() {
        return address;
    }
    public void setAddress(String address) {
        this.address = address;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public List<Complaint> getComplaints() {
        return complaints;
    }
    public void setComplaints(List<Complaint> complaints) {
        this.complaints = complaints;
    }
    public LocalDate getRegistrationDate() {
        return registrationDate;
    }
    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }
}
