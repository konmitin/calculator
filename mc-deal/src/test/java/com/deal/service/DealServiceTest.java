package com.deal.service;

import com.deal.dto.*;
import com.deal.entity.Client;
import com.deal.entity.Credit;
import com.deal.entity.Statement;
import com.deal.enums.ChangeType;
import com.deal.enums.StatementStatus;
import com.deal.mappers.ClientMapper;
import com.deal.mappers.CreditMapper;
import com.deal.repository.ClientRepository;
import com.deal.repository.CreditRepository;
import com.deal.repository.StatementRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DealServiceTest {

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private StatementRepository statementRepository;
    @Mock
    private CreditRepository creditRepository;
    @Mock
    private CalculatorService calculatorService;
    @Mock
    private ClientService clientService;
    @Mock
    private StatementService statementService;
    @Mock
    private ClientMapper clientMapper;
    @Mock
    private CreditMapper creditMapper;

    @InjectMocks
    private DealService dealService;

    private LoanStatementRequestDto requestDto;
    private ClientDto clientDto;
    private Client client;
    private PassportDto passportDto;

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

        clientDto = new ClientDto(
                requestDto.firstName(),
                requestDto.lastName(),
                requestDto.middleName(),
                requestDto.email(),
                requestDto.birthDate()
        );

        passportDto = new PassportDto(requestDto.passportSeries(), requestDto.passportNumber());

        client = new Client();
        client.setFirstName(clientDto.firstName());
        client.setLastName(clientDto.lastName());
        client.setMiddleName(clientDto.middleName());
        client.setEmail(clientDto.email());
        client.setBirthDate(clientDto.birthDate());
        client.setPassport(passportDto);
    }

    @Test
    @DisplayName("statement(): сохраняет клиента и заявку, возвращает офферы с statementId")
    void statement_shouldSaveClientAndStatementAndReturnOffersWithStatementId() {
        UUID statementId = UUID.randomUUID();

        Statement statement = mock(Statement.class);
        when(statement.getId()).thenReturn(statementId);

        when(clientMapper.fromStatementRequest(requestDto)).thenReturn(clientDto);
        when(clientService.createNewClient(clientDto, passportDto)).thenReturn(client);
        when(statementService.createNewStatement(client)).thenReturn(statement);

        LoanOfferDto offer1 = buildOffer(UUID.randomUUID(), false, false);
        LoanOfferDto offer2 = buildOffer(UUID.randomUUID(), true, false);
        when(calculatorService.getOffers(requestDto)).thenReturn(List.of(offer1, offer2));

        List<LoanOfferDto> result = dealService.statement(requestDto);

        verify(clientMapper).fromStatementRequest(requestDto);
        verify(clientService).createNewClient(clientDto, passportDto);
        verify(statementService).createNewStatement(client);
        verify(calculatorService).getOffers(requestDto);

        assertEquals(2, result.size());
        assertEquals(statementId, result.get(0).statementId());
        assertEquals(statementId, result.get(1).statementId());
        assertEquals(offer1.requestedAmount(), result.get(0).requestedAmount());
        assertEquals(offer1.term(), result.get(0).term());
        assertEquals(offer1.isInsuranceEnabled(), result.get(0).isInsuranceEnabled());
        assertEquals(offer2.isSalaryClient(), result.get(1).isSalaryClient());
    }

    @Test
    @DisplayName("statement(): пустой список офферов от калькулятора")
    void statement_shouldReturnEmptyListWhenCalculatorReturnsNothing() {
        when(clientMapper.fromStatementRequest(requestDto)).thenReturn(clientDto);
        when(clientService.createNewClient(clientDto, passportDto)).thenReturn(client);
        when(statementService.createNewStatement(client)).thenReturn(new Statement());
        when(calculatorService.getOffers(requestDto)).thenReturn(List.of());

        List<LoanOfferDto> result = dealService.statement(requestDto);

        assertTrue(result.isEmpty());
        verify(calculatorService).getOffers(requestDto);
    }

    @Test
    @DisplayName("selectOffer(): создаёт кредит и передаёт его в statementService.applyCredit")
    void selectOffer_shouldCreateCreditAndApplyIt() {
        UUID statementId = UUID.randomUUID();
        Statement statement = buildStatement();

        LoanOfferDto offer = buildOffer(statementId, true, true);
        when(statementService.applyOffer(statementId, offer)).thenReturn(statement);

        CreditDto creditDto = new CreditDto(
                BigDecimal.valueOf(100000),
                12,
                BigDecimal.valueOf(9000),
                BigDecimal.valueOf(15.5),
                BigDecimal.valueOf(17.0),
                true,
                true,
                List.of(new PaymentScheduleDto())
        );
        when(calculatorService.calculateCredit(any(ScoringDataDto.class))).thenReturn(creditDto);

        Credit credit = buildCredit(creditDto);
        when(creditMapper.toEntity(creditDto)).thenReturn(credit);
        when(creditRepository.save(credit)).thenReturn(credit);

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
        assertEquals(creditDto.amount(), savedCredit.getAmount());
        assertEquals(creditDto.term(), savedCredit.getTerm());
        assertEquals(creditDto.monthlyPayment(), savedCredit.getMonthlyPayment());
        assertEquals(creditDto.rate(), savedCredit.getRate());
        assertEquals(creditDto.psk(), savedCredit.getPsk());
        assertEquals(creditDto.isInsuranceEnabled(), savedCredit.getIsInsuranceEnabled());
        assertEquals(creditDto.isSalaryClient(), savedCredit.getIsSalaryClient());
        assertEquals(creditDto.paymentSchedule(), savedCredit.getPaymentSchedule());

        verify(statementService).applyOffer(statementId, offer);
        verify(statementService).applyCredit(statement, credit);
    }

    @Test
    @DisplayName("selectOffer(): EntityNotFoundException из statementService.applyOffer пробрасывается наружу")
    void selectOffer_shouldPropagateEntityNotFoundExceptionWhenStatementNotFound() {
        UUID statementId = UUID.randomUUID();
        LoanOfferDto offer = buildOffer(statementId, false, false);

        when(statementService.applyOffer(statementId, offer))
                .thenThrow(new EntityNotFoundException("Statement not found: " + statementId));

        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> dealService.selectOffer(offer)
        );

        assertTrue(ex.getMessage().contains(statementId.toString()));
        verifyNoInteractions(calculatorService, creditRepository, creditMapper);
        verify(statementService, never()).applyCredit(any(), any());
    }

    @Test
    @DisplayName("selectOffer(): флаги offer пробрасываются в scoringData и credit")
    void selectOffer_shouldPropagateInsuranceAndSalaryFlags() {
        UUID statementId = UUID.randomUUID();
        Statement statement = buildStatement();

        LoanOfferDto offer = buildOffer(statementId, false, true);
        when(statementService.applyOffer(statementId, offer)).thenReturn(statement);

        CreditDto creditDto = new CreditDto(
                BigDecimal.TEN, 1, BigDecimal.ONE, BigDecimal.ONE,
                BigDecimal.ONE, false, true, List.of(new PaymentScheduleDto()));

        when(calculatorService.calculateCredit(any(ScoringDataDto.class)))
                .thenAnswer(inv -> {
                    ScoringDataDto s = inv.getArgument(0);
                    assertFalse(s.isInsuranceEnabled());
                    assertTrue(s.isSalaryClient());
                    return creditDto;
                });

        Credit credit = buildCredit(creditDto);
        when(creditMapper.toEntity(creditDto)).thenReturn(credit);
        when(creditRepository.save(credit)).thenReturn(credit);

        dealService.selectOffer(offer);

        ArgumentCaptor<Credit> creditCaptor = ArgumentCaptor.forClass(Credit.class);
        verify(creditRepository).save(creditCaptor.capture());
        Credit savedCredit = creditCaptor.getValue();
        assertFalse(savedCredit.getIsInsuranceEnabled());
        assertTrue(savedCredit.getIsSalaryClient());
        verify(statementService).applyCredit(statement, credit);
    }

    private Statement buildStatement() {
        Statement statement = new Statement();
        statement.setStatus(StatementStatus.PREAPPROVAL);
        statement.setCreationDate(LocalDateTime.now());
        statement.setStatusHistory(new ArrayList<>());

        Client client = new Client();
        client.setFirstName("Ivan");
        client.setLastName("Ivanov");
        client.setMiddleName("Ivanovich");
        client.setEmail("ivan@example.com");
        client.setBirthDate(LocalDate.of(1990, 1, 1));
        client.setPassport(new PassportDto("1234", "567890"));
        statement.setClient(client);
        return statement;
    }

    private Credit buildCredit(CreditDto dto) {
        Credit credit = new Credit();
        credit.setAmount(dto.amount());
        credit.setTerm(dto.term());
        credit.setMonthlyPayment(dto.monthlyPayment());
        credit.setRate(dto.rate());
        credit.setPsk(dto.psk());
        credit.setIsInsuranceEnabled(dto.isInsuranceEnabled());
        credit.setIsSalaryClient(dto.isSalaryClient());
        credit.setPaymentSchedule(dto.paymentSchedule());
        return credit;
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