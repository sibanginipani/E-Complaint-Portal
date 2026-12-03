package com.electricity.complaint_portal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ComplaintDto {

    @NotBlank(message = "Please select a complaint type")
    private String complaintType;

    @NotBlank(message = "Complaint description is required")
    @Size(min = 10, message = "Description must be at least 10 characters long")
    private String complaintDescription;

    public ComplaintDto() {}

    public String getComplaintType() {
        return complaintType;
    }

    public void setComplaintType(String complaintType) {
        this.complaintType = complaintType;
    }

    public String getComplaintDescription() {
        return complaintDescription;
    }

    public void setComplaintDescription(String complaintDescription) {
        this.complaintDescription = complaintDescription;
    }
}
