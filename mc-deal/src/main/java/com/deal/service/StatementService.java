package com.deal.service;

import com.deal.entity.Client;
import com.deal.entity.Statement;
import com.deal.enums.ChangeType;
import com.deal.enums.StatementStatus;
import com.deal.repository.StatementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatementService
{
    public final StatementRepository statementRepository;

    @Transactional
    public Statement createNewStatement(Client client) {

        Statement statement = new Statement();

        statement.setStatusAndHistory(StatementStatus.PREAPPROVAL, ChangeType.MANUAL);

        statement.setClient(client);

        this.statementRepository.save(statement);

        return statement;
    }
}
