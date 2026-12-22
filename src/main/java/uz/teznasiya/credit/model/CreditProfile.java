package uz.teznasiya.credit.model;

import jakarta.persistence.*;
import uz.teznasiya.user.model.User;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;


@Entity(name = "credit_profiles")
public class CreditProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "credit_score", nullable = false)
    private Integer creditScore;

    @Column(name = "approved_limit", nullable = false, precision = 15, scale = 2)
    private BigDecimal approvedLimit;

    @Column(name = "available_limit", nullable = false, precision = 15, scale = 2)
    private BigDecimal availableLimit;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CreditStatus status;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;



    public CreditProfile() {}



    @PreUpdate
    @PrePersist
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }


    public UUID getId() {return id;}
    public void setId(UUID id) {this.id = id;}

    public User getUser() {return user;}
    public void setUser(User user) {this.user = user;}

    public Integer getCreditScore() {return creditScore;}
    public void setCreditScore(Integer creditScore) {this.creditScore = creditScore;}

    public BigDecimal getApprovedLimit() {return approvedLimit;}
    public void setApprovedLimit(BigDecimal approvedLimit) {this.approvedLimit = approvedLimit;}

    public BigDecimal getAvailableLimit() {return availableLimit;}
    public void setAvailableLimit(BigDecimal availableLimit) {this.availableLimit = availableLimit;}

    public CreditStatus getStatus() {return status;}
    public void setStatus(CreditStatus status) {this.status = status;}

    public Instant getUpdatedAt() {return updatedAt;}
    public void setUpdatedAt(Instant updatedAt) {this.updatedAt = updatedAt;}
}
