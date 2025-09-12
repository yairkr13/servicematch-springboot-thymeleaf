package com.yair_omer.ex4.servicematch.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterDTO {

    @NotBlank @Size(min=2, max=60)
    private String firstName;

    @NotBlank @Size(min=2, max=60)
    private String lastName;

    @NotBlank @Email
    private String email;

    @NotBlank @Size(min=4, max=64)
    private String password;

    @NotBlank
    private String role; // "SEEKER" or "PROVIDER"

    // getters/setters...
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
