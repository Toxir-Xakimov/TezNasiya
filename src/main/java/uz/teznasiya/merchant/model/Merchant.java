package uz.teznasiya.merchant.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import uz.teznasiya.user.model.User;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "merchants")
public class Merchant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "shop_name", nullable = false, length = 150)
    private String shopName;

    @Column(name = "inn", nullable = false, unique = true, length = 9)
    private String inn;

    @Column(name = "commission_percent", nullable = false, precision = 15, scale = 2)
    private BigDecimal commissionPercent = new BigDecimal("3.00");

    @Column(name = "balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal balance = new BigDecimal("0.00");

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Merchant() {}


    @PrePersist
    protected void onCreate() {
        if ( this.createdAt == null ) {
            this.createdAt = Instant.now();
        }
    }


    public UUID getId() {return id;}
    public void setId(UUID id) {this.id = id;}

    public User getOwner() {return owner;}
    public void setOwner(User owner) {this.owner = owner;}

    public String getShopName() {return shopName;}
    public void setShopName(String shopName) {this.shopName = shopName;}

    public String getInn() {return inn;}

    public void setInn(String inn) {this.inn = inn;}
    public BigDecimal getCommissionPercent() {return commissionPercent;}

    public void setCommissionPercent(BigDecimal commissionPercent) {this.commissionPercent = commissionPercent;}
    public BigDecimal getBalance() {return balance;}

    public void setBalance(BigDecimal balance) {this.balance = balance;}
    public Instant getCreatedAt() {return createdAt;}

    public void setCreatedAt(Instant createdAt) {this.createdAt = createdAt;}
}
