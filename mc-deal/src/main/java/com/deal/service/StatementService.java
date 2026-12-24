package com.deal.service;

import com.deal.dto.LoanOfferDto;
import com.deal.entity.Client;
import com.deal.entity.Credit;
import com.deal.entity.Statement;
import com.deal.enums.ChangeType;
import com.deal.enums.StatementStatus;
import com.deal.repository.StatementRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatementService {
    public final StatementRepository statementRepository;

    @Transactional
    public Statement createNewStatement(Client client) {

        Statement statement = new Statement();

        statement.setStatusAndHistory(StatementStatus.PREAPPROVAL, ChangeType.MANUAL);

        statement.setClient(client);

        this.statementRepository.save(statement);

        return statement;
    }

    @Transactional
    public Statement applyOffer(UUID statementId, LoanOfferDto loanOfferDto) {
        Statement statement = statementRepository.findById(statementId)
                .orElseThrow(() ->
                        {
                            log.error("Statement not found: {}", statementId);
                            return new EntityNotFoundException("Statement not found");
                        }
                );

        statement.setStatusAndHistory(StatementStatus.APPROVED, ChangeType.MANUAL);

        statement.setAppliedOffer(loanOfferDto);
        statementRepository.save(statement);

        log.info("Saved offer: {}", loanOfferDto);

        return statement;
    }

    @Transactional
    public void applyCredit(Statement statement, Credit credit) {
        statement.setCredit(credit);
        statement.setStatusAndHistory(StatementStatus.CC_APPROVED, ChangeType.AUTOMATIC);

        statementRepository.save(statement);
    }
}
