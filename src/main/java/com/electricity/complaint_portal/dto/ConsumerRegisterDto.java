package com.electricity.complaint_portal.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public class ConsumerRegisterDto {
    @NotBlank(message = "Name is required")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "Name must contain only letters and spaces")
    @Size(min = 3, max = 50, message = "Name must be between 3 and 50 characters")
    private String name;
    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^(?!.*(.)\\1{9})[6-9][0-9]{9}$", message = "Mobile number must start with 6, 7, 8, or 9, be exactly 10 digits, and cannot contain repeating digits")
    private String mobile;
    @NotBlank(message = "Email is required")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@gmail\\.com$", message = "Email address must end with @gmail.com")
    private String email;
    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address cannot exceed 255 characters")
    private String address;
    @NotBlank(message = "Password is required")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&^_-]).{6,}$", 
             message = "Password must be at least 6 characters long and contain at least one letter, one number, and one special character")
    private String password;
    public ConsumerRegisterDto() {}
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
        if (mobile != null) {
            // Strip out spaces, hyphens, brackets
            String clean = mobile.replaceAll("[\\s\\-\\(\\)]", "");
            
            // Trim leading zeroes if it starts with '0' and is longer than 10 digits
            while (clean.startsWith("0") && clean.length() > 10) {
                clean = clean.substring(1);
            }
            
            // Also strip any other non-digit characters
            clean = clean.replaceAll("[^0-9]", "");
            
            // Limit to 10 digits
            if (clean.length() > 10) {
                clean = clean.substring(0, 10);
            }
            
            this.mobile = clean;
        } else {
            this.mobile = null;
        }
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
}
