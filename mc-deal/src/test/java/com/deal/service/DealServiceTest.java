package com.deal.service;

import com.deal.dto.*;
import com.deal.entity.Client;
import com.deal.entity.Credit;
import com.deal.entity.Statement;
import com.deal.enums.ChangeType;
import com.deal.enums.StatementStatus;
import com.deal.repository.ClientRepository;
import com.deal.repository.CreditRepository;
import com.deal.repository.StatementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DealServiceTest {

    @Mock private ClientRepository clientRepository;
    @Mock private StatementRepository statementRepository;
    @Mock private CreditRepository creditRepository;
    @Mock private CalculatorService calculatorService;

    @InjectMocks private DealService dealService;

    private LoanStatementRequestDto requestDto;

    @BeforeEach
    void setUp() {
        requestDto = new LoanStatementRequestDto(
                new BigDecimal("100000"),
                24,
                "Ivan",
                "Ivanov",
                "Ivanovich",
                "ivan@example.com",
                LocalDate.of(1990, 1, 1),
                "1234",
                "567890"
        );
    }

    @Test
    @DisplayName("statement(): сохраняет клиента и заявку, возвращает офферы с statementId")
    void statement_shouldSaveClientAndStatementAndReturnOffersWithStatementId() {
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));
        when(statementRepository.save(any(Statement.class))).thenAnswer(inv -> {
            return inv.getArgument(0);
        });

        LoanOfferDto offer1 = buildOffer(UUID.randomUUID(), false, false);
        LoanOfferDto offer2 = buildOffer(UUID.randomUUID(), true, false);
        when(calculatorService.getOffers(requestDto)).thenReturn(List.of(offer1, offer2));

        List<LoanOfferDto> result = dealService.statement(requestDto);

        ArgumentCaptor<Client> clientCaptor = ArgumentCaptor.forClass(Client.class);
        verify(clientRepository).save(clientCaptor.capture());
        Client savedClient = clientCaptor.getValue();
        assertEquals("Ivan", savedClient.firstName);
        assertEquals("Ivanovich", savedClient.middleName);
        assertEquals("ivan@example.com", savedClient.email);
        assertEquals(LocalDate.of(1990, 1, 1), savedClient.birthDate);
        assertEquals("1234", savedClient.getPassport().series());
        assertEquals("567890", savedClient.getPassport().number());

        ArgumentCaptor<Statement> statementCaptor = ArgumentCaptor.forClass(Statement.class);
        verify(statementRepository).save(statementCaptor.capture());
        Statement savedStmt = statementCaptor.getValue();
        assertEquals(StatementStatus.PREAPPROVAL, savedStmt.getStatus());
        assertSame(savedClient, savedStmt.getClient());
        assertEquals(1, savedStmt.getStatusHistory().size());

        StatementStatusHistoryDto history = savedStmt.getStatusHistory().getFirst();
        assertEquals(StatementStatus.PREAPPROVAL, history.status());
        assertEquals(ChangeType.MANUAL, history.changeType());
        assertNotNull(history.time(), "creationDate истории не должен быть null");
        assertTrue(
                Duration.between(history.time(), LocalDateTime.now()).abs().toSeconds() < 5,
                "creationDate истории должен быть близок к текущему времени"
        );

        assertEquals(2, result.size());
        assertEquals(savedStmt.getId(), result.get(0).statementId());
        assertEquals(savedStmt.getId(), result.get(1).statementId());
        assertEquals(offer1.requestedAmount(), result.get(0).requestedAmount());
        assertEquals(offer1.term(), result.get(0).term());
        assertEquals(offer1.isInsuranceEnabled(), result.get(0).isInsuranceEnabled());
        assertEquals(offer2.isSalaryClient(), result.get(1).isSalaryClient());

        verify(calculatorService).getOffers(requestDto);
    }

    @Test
    @DisplayName("statement(): пустой список офферов от калькулятора")
    void statement_shouldReturnEmptyListWhenCalculatorReturnsNothing() {
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));
        when(statementRepository.save(any(Statement.class))).thenAnswer(inv -> {
            return inv.getArgument(0);
        });
        when(calculatorService.getOffers(requestDto)).thenReturn(List.of());

        List<LoanOfferDto> result = dealService.statement(requestDto);

        assertTrue(result.isEmpty());
        verify(calculatorService).getOffers(requestDto);
    }

    @Test
    @DisplayName("selectOffer(): создаёт кредит и переводит заявку в CC_APPROVED")
    void selectOffer_shouldCreateCreditAndUpdateStatement() {
        // given
        Statement statement = buildStatement();
        when(statementRepository.findById(statement.getId())).thenReturn(Optional.of(statement));

        LoanOfferDto offer = buildOffer(statement.getId(), true, true);

        CreditDto creditDto = new CreditDto(
                BigDecimal.valueOf(100000),
                12,
                BigDecimal.valueOf(9000),
                BigDecimal.valueOf(15.5),
                BigDecimal.valueOf(17.0),
                true,
                true,
                new PaymentScheduleDto()
        );
        when(calculatorService.calculateCredit(any(ScoringDataDto.class))).thenReturn(creditDto);

        UUID creditId = UUID.randomUUID();
        when(creditRepository.save(any(Credit.class))).thenAnswer(inv -> {
            return inv.getArgument(0);
        });
        when(statementRepository.save(any(Statement.class))).thenAnswer(inv -> inv.getArgument(0));

        dealService.selectOffer(offer);

        ArgumentCaptor<ScoringDataDto> scoringCaptor = ArgumentCaptor.forClass(ScoringDataDto.class);
        verify(calculatorService).calculateCredit(scoringCaptor.capture());
        ScoringDataDto scoring = scoringCaptor.getValue();
        assertEquals(offer.requestedAmount(), scoring.amount());
        assertEquals(offer.term(), scoring.term());
        assertEquals("Ivan", scoring.firstName());

        assertEquals("Ivanov", scoring.lastName());
        assertEquals("Ivanovich", scoring.middleName());
        assertEquals(LocalDate.of(1990, 1, 1), scoring.birthDate());
        assertEquals("1234", scoring.passportSeries());
        assertEquals("567890", scoring.passportNumber());
        assertTrue(scoring.isInsuranceEnabled());
        assertTrue(scoring.isSalaryClient());

        ArgumentCaptor<Credit> creditCaptor = ArgumentCaptor.forClass(Credit.class);
        verify(creditRepository).save(creditCaptor.capture());
        Credit savedCredit = creditCaptor.getValue();
        assertEquals(creditDto.amount(), savedCredit.amount);
        assertEquals(creditDto.term(), savedCredit.term);
        assertEquals(creditDto.monthlyPayment(), savedCredit.monthlyPayment);
        assertEquals(creditDto.rate(), savedCredit.rate);
        assertEquals(creditDto.psk(), savedCredit.psk);
        assertEquals(creditDto.isInsuranceEnabled(), savedCredit.isInsuranceEnabled);
        assertEquals(creditDto.isSalaryClient(), savedCredit.isSalaryClient);
        assertEquals(creditDto.paymentSchedule(), savedCredit.paymentSchedule);

        verify(statementRepository, atLeast(2)).save(statement);
        assertEquals(StatementStatus.CC_APPROVED, statement.getStatus());
        assertSame(offer, statement.appliedOffer);
        assertNotNull(statement.getCredit());
        assertEquals(creditId, statement.getCredit().getId());
        assertTrue(statement.getStatusHistory().stream()
                .anyMatch(h -> h.status() == StatementStatus.APPROVED && h.changeType() == ChangeType.MANUAL));
        assertTrue(statement.getStatusHistory().stream()
                .anyMatch(h -> h.status() == StatementStatus.CC_APPROVED && h.changeType() == ChangeType.AUTOMATIC));
    }

    @Test
    @DisplayName("selectOffer(): выбрасывает RuntimeException, если заявка не найдена")
    void selectOffer_shouldThrowWhenStatementNotFound() {
        UUID statementId = UUID.randomUUID();

        when(statementRepository.findById(statementId)).thenReturn(Optional.empty());

        LoanOfferDto offer = buildOffer(statementId, false, false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> dealService.selectOffer(offer));

        assertTrue(ex.getMessage().contains(statementId.toString()));
        verifyNoInteractions(calculatorService, creditRepository);
        verify(statementRepository, never()).save(any());
    }

    @Test
    @DisplayName("selectOffer(): заявка помечается APPROVED до вызова калькулятора")
    void selectOffer_shouldMarkStatementApprovedBeforeCreditCalculation() {
        Statement statement = buildStatement();
        when(statementRepository.findById(statement.getId())).thenReturn(Optional.of(statement));

        LoanOfferDto offer = buildOffer(statement.getId(), false, false);

        when(calculatorService.calculateCredit(any(ScoringDataDto.class)))
                .thenAnswer(inv -> {
                    assertEquals(StatementStatus.APPROVED, statement.getStatus());
                    assertSame(offer, statement.appliedOffer);
                    return new CreditDto(
                            BigDecimal.TEN, 1, BigDecimal.ONE, BigDecimal.ONE,
                            BigDecimal.ONE, false, false, new PaymentScheduleDto());
                });
        when(creditRepository.save(any(Credit.class))).thenAnswer(inv -> inv.getArgument(0));
        when(statementRepository.save(any(Statement.class))).thenAnswer(inv -> inv.getArgument(0));

        dealService.selectOffer(offer);

        assertEquals(StatementStatus.CC_APPROVED, statement.getStatus());
    }

    @Test
    @DisplayName("selectOffer(): флаги offer пробрасываются в scoringData и credit")
    void selectOffer_shouldPropagateInsuranceAndSalaryFlags() {
        Statement statement = buildStatement();
        when(statementRepository.findById(statement.getId())).thenReturn(Optional.of(statement));

        LoanOfferDto offer = buildOffer(statement.getId(), false, true);

        when(calculatorService.calculateCredit(any(ScoringDataDto.class)))
                .thenAnswer(inv -> {
                    ScoringDataDto s = inv.getArgument(0);
                    assertFalse(s.isInsuranceEnabled());
                    assertTrue(s.isSalaryClient());
                    return new CreditDto(
                            BigDecimal.TEN, 1, BigDecimal.ONE, BigDecimal.ONE,
                            BigDecimal.ONE, false, true, new PaymentScheduleDto());
                });
        when(creditRepository.save(any(Credit.class))).thenAnswer(inv -> inv.getArgument(0));
        when(statementRepository.save(any(Statement.class))).thenAnswer(inv -> inv.getArgument(0));

        dealService.selectOffer(offer);

        ArgumentCaptor<Credit> creditCaptor = ArgumentCaptor.forClass(Credit.class);
        verify(creditRepository).save(creditCaptor.capture());
        Credit savedCredit = creditCaptor.getValue();
        assertFalse(savedCredit.isInsuranceEnabled);
        assertTrue(savedCredit.isSalaryClient);
    }

    private Statement buildStatement() {
        Statement statement = new Statement();
        statement.setStatus(StatementStatus.PREAPPROVAL);
        statement.creationDate = LocalDateTime.now();
        Client client = new Client();
        client.firstName = "Ivan";
        client.middleName = "Ivanovich";
        client.email = "ivan@example.com";
        client.birthDate = LocalDate.of(1990, 1, 1);
        client.setPassport(new PassportDto("1234", "567890"));
        statement.setClient(client);
        return statement;
    }

    private LoanOfferDto buildOffer(UUID stmtId, boolean insurance, boolean salary) {
        return new LoanOfferDto(
                stmtId,
                BigDecimal.valueOf(100000),
                BigDecimal.valueOf(112000),
                24,
                BigDecimal.valueOf(9333),
                BigDecimal.valueOf(15.5),
                insurance,
                salary
        );
    }
}