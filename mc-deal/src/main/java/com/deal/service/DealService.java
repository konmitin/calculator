package com.deal.service;

import com.deal.dto.*;
import com.deal.entity.Client;
import com.deal.entity.Credit;
import com.deal.entity.Statement;
import com.deal.enums.StatementStatus;
import com.deal.enums.ChangeType;
import com.deal.repository.ClientRepository;
import com.deal.repository.CreditRepository;
import com.deal.repository.StatementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class DealService {

    private static final Logger log = LoggerFactory.getLogger(DealService.class);
    public final ClientRepository clientRepository;
    public final StatementRepository statementRepository;
    public final CreditRepository creditRepository;
    public final CalculatorService calculatorService;

    public DealService(
            ClientRepository clientRepository,
            StatementRepository statementRepository,
            CreditRepository creditRepository,
            CalculatorService calculatorService
    ) {

        this.clientRepository = clientRepository;
        this.statementRepository = statementRepository;
        this.creditRepository = creditRepository;
        this.calculatorService = calculatorService;
    }

    @Transactional
    public List<LoanOfferDto> statement(LoanStatementRequestDto statementRequestDto) {

        log.info("Данные в запросе " + statementRequestDto.toString());

        Client client = new Client();

        client.firstName = statementRequestDto.firstName();
        client.middleName = statementRequestDto.middleName();
        client.email = statementRequestDto.email();
        client.birthDate = statementRequestDto.birthDate();
        client.passport = new PassportDto(statementRequestDto.passportSeries(), statementRequestDto.passportNumber());

        this.clientRepository.save(client);

        log.info("Клиент успешно создан");

        Statement statement = new Statement();

        statement.status = StatementStatus.PREAPPROVAL;
        statement.statusHistory.add(new StatementStatusHistoryDto(
                StatementStatus.PREAPPROVAL,
                LocalDateTime.now(),
                ChangeType.MANUAL
        ));

        statement.client = client;

        this.statementRepository.save(statement);

        log.info("Предложение успешно сохранено " + statement.id.toString());

        List<LoanOfferDto> offers = this.calculatorService.getOffers(statementRequestDto);

        ArrayList<LoanOfferDto> newOffers = new ArrayList<>();

        offers.forEach((loanOfferDto) -> {
            newOffers.add(loanOfferDto.withStatementId(statement.id));
        });

        log.info("Предложения " + newOffers.toString());

        return newOffers;
    }

    @Transactional
    public void selectOffer(LoanOfferDto loanOfferDto) {


        UUID statementId = loanOfferDto.statementId();

        log.info("Запрошенные statement: " + statementId.toString());

        Statement statement = statementRepository.findById(statementId)
                .orElseThrow(() ->
                            {
                                log.error("Запрошенного statement не существует: " + statementId.toString());
                                return new RuntimeException("Statement not found: " + statementId);
                            }
                        );

        statement.status = StatementStatus.APPROVED;

        statement.statusHistory.add(new StatementStatusHistoryDto(
                StatementStatus.APPROVED,
                LocalDateTime.now(),
                ChangeType.MANUAL
        ));

        statement.appliedOffer = loanOfferDto;
        statementRepository.save(statement);

        log.info("Сохраненный offer: " + loanOfferDto.toString());

        ScoringDataDto scoringDataDto = buildScoringData(statement, loanOfferDto);

        CreditDto creditDto = this.calculatorService.calculateCredit(scoringDataDto);

        Credit credit = new Credit();
        credit.amount = creditDto.amount();
        credit.term = creditDto.term();
        credit.monthlyPayment = creditDto.monthlyPayment();
        credit.rate = creditDto.rate();
        credit.psk = creditDto.psk();
        credit.isInsuranceEnabled = creditDto.isInsuranceEnabled();
        credit.isSalaryClient = creditDto.isSalaryClient();
        credit.paymentSchedule = creditDto.paymentSchedule();

        credit = creditRepository.save(credit);

        log.info("Create new credit");

        statement.credit = credit;
        statement.status = StatementStatus.CC_APPROVED;

        statement.statusHistory.add(new StatementStatusHistoryDto(
            StatementStatus.CC_APPROVED,
            LocalDateTime.now(),
            ChangeType.AUTOMATIC
        ));

        statementRepository.save(statement);
    }

    private ScoringDataDto buildScoringData(Statement statement, LoanOfferDto offer) {
        Client client = statement.client;

        return new ScoringDataDto(
                offer.requestedAmount(),
                offer.term(),
                client.firstName,
                Objects.requireNonNullElse(client.lastName, ""),
                client.middleName,
                client.birthDate,
                client.passport.series(),
                client.passport.number(),
                offer.isInsuranceEnabled(),
                offer.isSalaryClient()
        );
    }
}
