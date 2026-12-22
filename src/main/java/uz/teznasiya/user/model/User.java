package uz.teznasiya.user.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "fullname", nullable = false, length = 150)
    private String fullname;

    @Column(name = "phone", nullable = false, unique = true, length = 20)
    private String phone;

    @Column(name = "pinfl", nullable = false, unique = true, length = 14)
    private String pinfl;

    @Column(name = "monthly_income", nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyIncome;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private UserRole role;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;


    @PrePersist
    protected void onCreate(){
        if ( this.createdAt == null ){
            this.createdAt = Instant.now();
        }
    }


    public User() {}



    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getPhone() {return phone;}
    public void setPhone(String phone) {this.phone = phone;}


    public String getPinfl() {return pinfl;}
    public void setPinfl(String pinfl) {this.pinfl = pinfl;}


    public BigDecimal getMonthlyIncome() {return monthlyIncome;}
    public void setMonthlyIncome(BigDecimal monthlyIncome) {this.monthlyIncome = monthlyIncome;}


    public UserRole getRole() {return role;}
    public void setRole(UserRole role) {this.role = role;}


    public String getPasswordHash() {return passwordHash;}
    public void setPasswordHash(String passwordHash) {this.passwordHash = passwordHash;}


    public Instant getCreatedAt() {return createdAt;}
    public void setCreatedAt(Instant createdAt) {this.createdAt = createdAt;}
}
