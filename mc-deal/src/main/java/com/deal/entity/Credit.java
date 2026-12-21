package com.deal.entity;

import com.deal.dto.PaymentScheduleDto;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "credit")
@Getter
@Setter
public class Credit {
    @Id
    @Column(name = "credit_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter(AccessLevel.NONE)
    private UUID id;
    public BigDecimal amount;
    public Integer term;
    public BigDecimal monthlyPayment;
    public BigDecimal rate;
    public BigDecimal psk;
    @JdbcTypeCode(SqlTypes.JSON)
    public PaymentScheduleDto paymentSchedule;
    @Column(name="insurance_enabled")
    public Boolean isInsuranceEnabled;
    @Column(name = "salary_client")
    public Boolean isSalaryClient;
}
