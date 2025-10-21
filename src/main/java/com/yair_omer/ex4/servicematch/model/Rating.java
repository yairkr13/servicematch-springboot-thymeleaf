package com.yair_omer.ex4.servicematch.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "ratings",
    uniqueConstraints = @UniqueConstraint(columnNames = {"proposal_id", "rater_id"})
)
public class Rating {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // The proposal this rating is for
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "proposal_id")
    private Proposal proposal;
    
    // Who is giving the rating (seeker or provider)
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "rater_id")
    private User rater;
    
    // Who is being rated (provider or seeker)
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "rated_user_id")
    private User ratedUser;
    
    @Min(1) @Max(5)
    @Column(nullable = false)
    private Integer score;
    
    @Size(max = 1000)
    @Column(length = 1000)
    private String comment;
    
    // Rating categories
    @Min(1) @Max(5)
    @Column
    private Integer qualityScore;
    
    @Min(1) @Max(5)
    @Column
    private Integer communicationScore;
    
    @Min(1) @Max(5)
    @Column
    private Integer timelinessScore;
    
    @Min(1) @Max(5)
    @Column
    private Integer professionalismScore;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
    
    // Getters and setters
    public Long getId() { return id; }
    
    public Proposal getProposal() { return proposal; }
    public void setProposal(Proposal proposal) { this.proposal = proposal; }
    
    public User getRater() { return rater; }
    public void setRater(User rater) { this.rater = rater; }
    
    public User getRatedUser() { return ratedUser; }
    public void setRatedUser(User ratedUser) { this.ratedUser = ratedUser; }
    
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment == null ? null : comment.trim(); }
    
    public Integer getQualityScore() { return qualityScore; }
    public void setQualityScore(Integer qualityScore) { this.qualityScore = qualityScore; }
    
    public Integer getCommunicationScore() { return communicationScore; }
    public void setCommunicationScore(Integer communicationScore) { this.communicationScore = communicationScore; }
    
    public Integer getTimelinessScore() { return timelinessScore; }
    public void setTimelinessScore(Integer timelinessScore) { this.timelinessScore = timelinessScore; }
    
    public Integer getProfessionalismScore() { return professionalismScore; }
    public void setProfessionalismScore(Integer professionalismScore) { this.professionalismScore = professionalismScore; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
}