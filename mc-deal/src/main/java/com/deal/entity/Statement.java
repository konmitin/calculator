package com.deal.entity;

import com.deal.dto.LoanOfferDto;
import com.deal.dto.StatementStatusHistoryDto;
import com.deal.enums.ChangeType;
import com.deal.enums.StatementStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="statement")
@Getter
@Setter
public class Statement {
    @Id
    @Column(name = "statement_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter(AccessLevel.NONE)
    private UUID id;
    @OneToOne
    @JoinColumn(name="client_id")
    private Client client;
    @OneToOne
    @JoinColumn(name="credit_id")
    private Credit credit;
    @Enumerated(EnumType.STRING)
    @Column(name="status")
    private StatementStatus status;
    @CreationTimestamp
    private LocalDateTime creationDate;
    private LocalDateTime signDate;
    @JdbcTypeCode(SqlTypes.JSON)
    private LoanOfferDto appliedOffer;
    @JdbcTypeCode(SqlTypes.JSON)
    private List<StatementStatusHistoryDto> statusHistory = new ArrayList<>();
    private String ses_code;

    public void setStatusAndHistory(StatementStatus status, ChangeType changeType) {
        this.status = status;

        this.statusHistory.add(new StatementStatusHistoryDto(
                status,
                LocalDateTime.now(),
                changeType
        ));
    }
}
