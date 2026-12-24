package com.deal.service;

import com.deal.dto.CreditDto;
import com.deal.dto.LoanOfferDto;
import com.deal.dto.LoanStatementRequestDto;
import com.deal.dto.ScoringDataDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.ConnectException;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CalculatorService {

    private final RestClient calculatorApiClient;

    public List<LoanOfferDto> getOffers(LoanStatementRequestDto statementRequestDto) {
        return calculatorApiClient.post()
                .uri("/calculator/offers")
                .contentType(MediaType.APPLICATION_JSON)
                .body(statementRequestDto)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {

                    log.error("Ошибка внешнего сервиса {}", response);
                    throw new RuntimeException("Ошибка внешнего сервиса");
                })
                .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                    log.error("Внешний сервис временно недоступен {}", response);
                    throw new ConnectException("Внешний сервис временно недоступен");
                })
                .body(new ParameterizedTypeReference<List<LoanOfferDto>>() {
                });
    }

    public CreditDto calculateCredit(ScoringDataDto scoringDataDto) {
        return calculatorApiClient.post()
                .uri("/calculator/calc")
                .contentType(MediaType.APPLICATION_JSON)
                .body(scoringDataDto)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                    log.error("Ошибка внешнего сервиса при расчете кредита");
//                    log.error(new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8));
                    throw new RuntimeException("Ошибка внешнего сервиса при расчете кредита");
                })
                .body(CreditDto.class);
    }
}
