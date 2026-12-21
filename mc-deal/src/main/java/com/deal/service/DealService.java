package com.deal.service;

import com.deal.dto.*;
import com.deal.entity.Client;
import com.deal.entity.Credit;
import com.deal.entity.Statement;
import com.deal.enums.StatementStatus;
import com.deal.enums.ChangeType;
import com.deal.mappers.ClientMapper;
import com.deal.mappers.CreditMapper;
import com.deal.repository.CreditRepository;
import com.deal.repository.StatementRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DealService {

    private final CreditRepository creditRepository;
    private final StatementRepository statementRepository;

    private final CalculatorService calculatorService;
    private final StatementService statementService;
    private final ClientService clientService;
    private final ClientMapper clientMapper;
    private final CreditMapper creditMapper;

    public List<LoanOfferDto> statement(LoanStatementRequestDto statementRequestDto) {

        log.info("Данные в запросе {}", statementRequestDto);

        Client client = this.clientService.createNewClient(
                this.clientMapper.fromStatementRequest(statementRequestDto),
                new PassportDto(statementRequestDto.passportSeries(), statementRequestDto.passportNumber())
        );

        log.info("Клиент успешно создан {}", client.getId());

        Statement statement = this.statementService.createNewStatement(client);

        log.info("Предложение успешно сохранено {}", statement.getId());

        List<LoanOfferDto> offers = this.calculatorService.getOffers(statementRequestDto);

        ArrayList<LoanOfferDto> newOffers = new ArrayList<>();

        offers.forEach((loanOfferDto) -> {
            newOffers.add(loanOfferDto.withStatementId(statement.getId()));
        });

        log.info("Предложения {}", newOffers);

        return newOffers;
    }

    public void selectOffer(LoanOfferDto loanOfferDto) {


        UUID statementId = loanOfferDto.statementId();

        log.info("Statement in request: {}", statementId);

        Statement statement = statementRepository.findById(statementId)
                .orElseThrow(() ->
                            {
                                log.error("Statement not found: {}", statementId);
                                return new EntityNotFoundException("Statement not found");
                            }
                        );


        statement.setStatusAndHistory(StatementStatus.APPROVED, ChangeType.MANUAL);

        statement.appliedOffer = loanOfferDto;
        statementRepository.save(statement);

        log.info("Saved offer: {}", loanOfferDto);

        ScoringDataDto scoringDataDto = buildScoringData(statement, loanOfferDto);

        CreditDto creditDto = this.calculatorService.calculateCredit(scoringDataDto);

        Credit credit = creditMapper.toEntity(creditDto);
        credit = creditRepository.save(credit);

        log.info("Create new credit {}", credit.getId());

        statement.setCredit(credit);
        statement.setStatusAndHistory(StatementStatus.CC_APPROVED, ChangeType.AUTOMATIC);

        statementRepository.save(statement);
    }

    private ScoringDataDto buildScoringData(Statement statement, LoanOfferDto offer) {
        Client client = statement.getClient();

        return new ScoringDataDto(
                offer.requestedAmount(),
                offer.term(),
                client.firstName,
                client.lastName,
                client.middleName,
                client.birthDate,
                client.getPassport().series(),
                client.getPassport().number(),
                offer.isInsuranceEnabled(),
                offer.isSalaryClient()
        );
    }
}
