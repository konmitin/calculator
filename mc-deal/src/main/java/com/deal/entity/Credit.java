package com.deal.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "credit")
public class Credit {
    @Id
    @Column(name = "credit_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;

    public BigDecimal amount;
    public Integer term;
    public BigDecimal monthlyPayment;

    public BigDecimal rate;
    public BigDecimal psk;

    @JdbcTypeCode(SqlTypes.JSON)
    public List<?> paymentSchedule;

    @Column(name="insurance_enabled")
    public Boolean isInsuranceEnabled;
    @Column(name = "salary_client")
    public Boolean isSalaryClient;
}
