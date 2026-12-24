package com.deal.controller;

import com.deal.dto.LoanOfferDto;
import com.deal.dto.LoanStatementRequestDto;
import com.deal.service.DealService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/deal")
@RequiredArgsConstructor
public class DealController {

    private final DealService dealService;

    @PostMapping("/statement")
    public ResponseEntity<List<LoanOfferDto>> createStatement(
            @Valid
            @RequestBody
            LoanStatementRequestDto statementRequestDto
    ) {

        List<LoanOfferDto> loanOffers;


        loanOffers = this.dealService.statement(statementRequestDto);

        return ResponseEntity.ok(loanOffers);
    }

    @PostMapping("/offer/select")
    public ResponseEntity<Void> selectOffer(@Valid @RequestBody LoanOfferDto loanOfferDto) {
        dealService.selectOffer(loanOfferDto);
        return ResponseEntity.ok().build();
    }
}
