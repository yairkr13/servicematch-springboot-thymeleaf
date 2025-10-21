package com.yair_omer.ex4.servicematch.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "users",
        indexes = {
                @Index(name = "idx_users_email", columnList = "email", unique = true)
        }
)
public class User {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Email
    @Column(nullable = false, unique = true, length = 180)
    private String email;

    @Column(nullable = false)
    private String password;

    // SEEKER / PROVIDER / ADMIN (נשמר ללא ROLE_)
    @Column(nullable = false, length = 20)
    private String role;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String firstName;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String lastName;

    @Column(nullable = false)
    private Boolean isPro = false;

    @Column(nullable = false)
    private Boolean banned = false;

    @Column
    private LocalDateTime bannedAt;

    public Long getId() { return id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email == null ? null : email.trim().toLowerCase(); }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public Boolean getIsPro() { return isPro; }
    public void setIsPro(Boolean isPro) { this.isPro = isPro != null ? isPro : false; }

    public Boolean getBanned() { return banned != null ? banned : false; }
    public void setBanned(Boolean banned) { 
        this.banned = banned != null ? banned : false;
        if (this.banned) {
            this.bannedAt = LocalDateTime.now();
        } else {
            this.bannedAt = null;
        }
    }

    public LocalDateTime getBannedAt() { return bannedAt; }
    public void setBannedAt(LocalDateTime bannedAt) { this.bannedAt = bannedAt; }
}
