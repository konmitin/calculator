package com.deal.service;

import com.deal.dto.CreditDto;
import com.deal.dto.LoanOfferDto;
import com.deal.dto.LoanStatementRequestDto;
import com.deal.dto.ScoringDataDto;
import com.deal.dto.errors.CalculatorValidateErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.yaml.snakeyaml.tokens.ScalarToken;
import tools.jackson.databind.ObjectMapper;

import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class CalculatorService {

    private static final Logger log = LoggerFactory.getLogger(CalculatorService.class);
    private final RestClient restClient;

    public CalculatorService(@Value("${calculator.uri}") String baseUri) {
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)  // принудительно HTTP/1.1
                .build();

        this.restClient = RestClient.builder()
                .baseUrl(baseUri)
                .requestFactory(new JdkClientHttpRequestFactory(httpClient))
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public List<LoanOfferDto> getOffers(LoanStatementRequestDto statementRequestDto) {
        try {
            return restClient.post()
                .uri( "/calculator/offers")
                .contentType(MediaType.APPLICATION_JSON)
                .body(statementRequestDto)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {

                    log.error("Ошибка внешнего сервиса");
                    log.error(response.toString());
                    throw new RuntimeException("Ошибка внешнего сервиса");
                })
                .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                    log.error("Внешний сервис временно недоступен");
                    log.error(response.toString());
                    throw new RuntimeException("Внешний сервис временно недоступен");
                })
                .body(new ParameterizedTypeReference<List <LoanOfferDto>>() {});
        } catch(Exception e) {
            log.error("Ошибка внешнего сервиса");
            log.error(e.toString());
            throw new RuntimeException("Внешний сервис временно недоступен");
        }
    }

    public CreditDto calculateCredit(ScoringDataDto scoringDataDto) {
        return restClient.post()
                .uri( "/calculator/calc")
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
