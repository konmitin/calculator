package com.deal.entity;

import com.deal.dto.LoanOfferDto;
import com.deal.dto.StatementStatusHistoryDto;
import com.deal.enums.StatementStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="statement")
public class Statement {

    @Id
    @Column(name = "statement_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;

    @OneToOne
    @JoinColumn(name="client_id")
    public Client client;

    @OneToOne
    @JoinColumn(name="credit_id")
    public Credit credit;

    @Enumerated(EnumType.STRING)
    @Column(name="status")
    public StatementStatus status;

    @CreationTimestamp
    public LocalDateTime creationDate;
    public LocalDateTime signDate;

    @JdbcTypeCode(SqlTypes.JSON)
    public LoanOfferDto appliedOffer;

    @JdbcTypeCode(SqlTypes.JSON)
    public List<StatementStatusHistoryDto> statusHistory = new ArrayList<>();

    public String ses_code;
}
