package uz.teznasiya.contract.model;


import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity(name = "repayment_schedules")
public class RepaymentSchedule {


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", nullable = false)
    private InstallmentContract contract;

    @Column(name = "installment_number", nullable = false)
    private Integer installmentnumber;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "principal_due", nullable = false, precision = 15, scale = 2)
    private BigDecimal principalDue;

    @Column(name = "markup_due", nullable = false, precision = 15, scale = 2)
    private BigDecimal markUpDue;

    @Column(name = "penalty_fee", nullable = false, precision = 15, scale = 2)
    private BigDecimal penaltyFee = new BigDecimal("0.00");

    @Column(name = "paid_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal paidAmount = new BigDecimal("0.00");

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ScheduleStatus scheduleStatus;


    public RepaymentSchedule() {}


    public UUID getId() {return id;}
    public void setId(UUID id) {this.id = id;}

    public InstallmentContract getContract() {return contract;}
    public void setContract(InstallmentContract contract) {this.contract = contract;}

    public Integer getInstallmentnumber() {return installmentnumber;}
    public void setInstallmentnumber(Integer installmentnumber) {this.installmentnumber = installmentnumber;}

    public LocalDate getDueDate() {return dueDate;}
    public void setDueDate(LocalDate dueDate) {this.dueDate = dueDate;}

    public BigDecimal getPrincipalDue() {return principalDue;}
    public void setPrincipalDue(BigDecimal principalDue) {this.principalDue = principalDue;}

    public BigDecimal getMarkUpDue() {return markUpDue;}
    public void setMarkUpDue(BigDecimal markUpDue) {this.markUpDue = markUpDue;}

    public BigDecimal getPenaltyFee() {return penaltyFee;}
    public void setPenaltyFee(BigDecimal penaltyFee) {this.penaltyFee = penaltyFee;}

    public BigDecimal getPaidAmount() {return paidAmount;}
    public void setPaidAmount(BigDecimal paidAmount) {this.paidAmount = paidAmount;}

    public ScheduleStatus getScheduleStatus() {return scheduleStatus;}
    public void setScheduleStatus(ScheduleStatus scheduleStatus) {this.scheduleStatus = scheduleStatus;}
}
